<script setup>
import { inject, reactive, ref } from 'vue'
import Editor from '@tinymce/tinymce-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
// 引入状态管理
import { useStore } from '@/stores/my'
// 引入裁剪组件
import Cropper from '@/components/Cropper.vue'

const store = useStore()
const axios = inject('axios')
// AdminMain.vue 中通过 provide 提供的跳转函数
const gotoArticleManage = inject('gotoArticleManage')

let type = 'add' // 默认为添加文章
const header = ref('发布文章') // 用于切换编辑和添加标题
const submitting = ref(false)
const cropperVisible = ref(false)

const article = reactive({ title: '', tags: '', content: '', thumbnail: '' })

// TinyMCE 自定义图片上传：前端 /api 请求由 Vite 转发到 Spring Boot。
const image_upload_handler = (blobInfo, progress) => new Promise((resolve, reject) => {
  const xhr = new XMLHttpRequest()
  xhr.withCredentials = false
  xhr.open('POST', '/api/article/upload')

  xhr.upload.onprogress = (event) => {
    if (event.total > 0) progress(event.loaded / event.total * 100)
  }

  xhr.onload = () => {
    if (xhr.status === 403) {
      reject({ message: 'HTTP Error: ' + xhr.status, remove: true })
      return
    }
    if (xhr.status < 200 || xhr.status >= 300) {
      reject('HTTP Error: ' + xhr.status)
      return
    }
    let json
    try {
      json = JSON.parse(xhr.responseText)
    } catch {
      reject('Invalid JSON: ' + xhr.responseText)
      return
    }
    if (!json.success) {
      reject(json.msg || '上传失败')
      return
    }
    if (!json.map || typeof json.map.url !== 'string') {
      reject('Invalid JSON: ' + xhr.responseText)
      return
    }
    resolve(json.map.url)
  }

  xhr.onerror = () => reject('Image upload failed due to a XHR Transport error. Code: ' + xhr.status)
  const formData = new FormData()
  formData.append('file', blobInfo.blob(), blobInfo.filename())
  xhr.send(formData)
})

const init = {
  language: 'zh_CN',
  language_url: '/tinymce/langs/zh_CN.js',
  placeholder: '在这里输入文字',
  height: 360,
  plugins: ['image', 'code', 'link', 'lists', 'table'],
  toolbar: 'undo redo | blocks | bold italic | alignleft aligncenter alignright alignjustify | bullist numlist | image code',
  images_file_types: 'jpg,jpeg,png,gif,bmp',
  images_upload_handler: image_upload_handler,
  convert_urls: false,
  promotion: false,
  skin_url: '/tinymce/skins/ui/oxide',
  content_css: '/tinymce/skins/content/default/content.css'
}

// 如果状态中的 articleId 大于 0，表示当前处于编辑（修改文章）状态，先查询文章
if (store.articleId > 0) {
  type = 'edit'
  header.value = '编辑文章'
  axios({
    // 根据文章 id 查询文章
    method: 'post',
    url: '/api/article/selectById?id=' + store.articleId
  }).then((response) => {
    if (response.data.success) {
      let nowArticle = response.data.map.article
      if (nowArticle) {
        article.title = nowArticle.title
        article.tags = nowArticle.tags
        article.content = nowArticle.content
        article.thumbnail = nowArticle.thumbnail
      } else {
        ElMessageBox.alert('没有查到该文章！', '结果')
      }
    } else {
      ElMessageBox.alert(response.data.msg, '结果')
    }
    // 将状态设置为非编辑状态，避免再次进入发布文章时仍是编辑
    store.articleId = 0
  }).catch(() => {
    // 请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
    store.articleId = 0
  })
}

function onCropped(url) {
  // 裁剪组件上传成功后回传图片地址，作为文章标题图片
  article.thumbnail = url
}

function clearThumbnail() {
  article.thumbnail = ''
}

async function publishArticle() {
  if (!article.title.trim()) {
    ElMessage.warning('请输入文章标题')
    return
  }
  if (!article.content.trim()) {
    ElMessage.warning('请输入文章内容')
    return
  }
  submitting.value = true
  try {
    const response = await axios({
      method: 'post',
      url: '/api/article/publishArticle?type=' + type,
      data: article,
      timeout: 30000
    })
    await ElMessageBox.alert(response.data, '结果')
    if (response.data === '添加成功！') {
      article.title = ''
      article.tags = ''
      article.content = ''
      article.thumbnail = ''
    }
  } catch (error) {
    ElMessageBox.alert(error.response?.data || error.message, '请求失败')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-row>
    <el-col :span="24"><h4>{{ header }}</h4></el-col>
  </el-row>
  <el-row>
    <el-col :span="12">
      <el-input v-model="article.title" placeholder="请输入文章标题（必须）" clearable />
    </el-col>
    <el-col :span="12">
      <el-input v-model="article.tags" :rows="1" type="textarea" placeholder="请输入文章标签,可以多行" />
    </el-col>
  </el-row>
  <el-row>
    <el-col :span="24">
      <div class="thumb-box">
        <img v-if="article.thumbnail" :src="article.thumbnail" class="thumb" alt="文章标题图片" />
        <span v-else class="thumb-empty">未选择标题图片，将使用默认图片</span>
        <el-button type="primary" @click="cropperVisible = true">选择文章标题图片（可以不选，使用默认图）</el-button>
        <el-button v-if="article.thumbnail" @click="clearThumbnail">清空图片</el-button>
      </div>
    </el-col>
  </el-row>
  <el-row>
    <el-col :span="24">
      <div id="editor">
        <Editor v-model="article.content" :init="init" />
      </div>
    </el-col>
  </el-row>
  <el-row>
    <el-col :span="24">
      <div align="right">
        <el-button @click="gotoArticleManage">返回列表</el-button>
        <el-button type="primary" :loading="submitting" @click="publishArticle">保存文章</el-button>
      </div>
    </el-col>
  </el-row>
  <Cropper v-model="cropperVisible" @cropped="onCropped" />
</template>

<style scoped>
.el-row {
  margin-bottom: 10px;
}

h4 {
  margin: 0 0 12px;
}

#editor {
  width: 100%;
}

.thumb-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  background: #f5f7fa;
}

.thumb {
  width: 160px;
  height: 90px;
  object-fit: cover;
  border: 1px solid #e4e7ed;
}

.thumb-empty {
  color: #909399;
  font-size: 13px;
  width: 160px;
}
</style>
