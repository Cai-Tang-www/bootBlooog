<script setup>
import {useBlog,states,stamp} from '@/js/useBlog'
const {post,page,get}=useBlog()
const state=ref('id'), logs=ref([]), showing=ref(false)
async function showLogs(){
  logs.value=await get('admin/logs')
  showing.value=true
}
async function changeState(row){
  const article=(await page('article/selectById',{id:row.id})).article
  const next={published:'offline',offline:'published',scheduled:'draft'}
  await post('article/publishArticle',{type:'edit',detail:true},{...article,state:next[row.state],revision:row.revision})
  handleCurrentChange(1)
}

import { reactive, inject, ref } from 'vue'
import { ElMessageBox } from 'element-plus'
// 按钮、菜单内部使用的图标，必须引入后使用的图标
import { Edit, Delete } from '@element-plus/icons-vue'
// 引入状态管理，使用 store.page 存取列表页码信息
import { useStore } from '@/stores/my'
// 引入 tool.js 中的函数，判断分页信息是否为空
import { nullOrBlank } from '@/js/tool'

const store = useStore()
const axios = inject('axios')
// AdminMain.vue 中通过 provide 提供的跳转函数
const editArticlePage = inject('editArticle')

const dialogVisible = ref(false)
const selectedArticleId = ref(0)

let myData = reactive({
  articleVOs: [], // 空数组
  pageParams: { page: 1, rows: 4, total: 0 }
})

function getAPage() {
  // 如果是“返回列表”，则从状态中获取之前的文章列表页码，并显示该页
  if (!nullOrBlank(store.page.pageParams)) {
    myData.pageParams = store.page.pageParams
  }
  axios({
    method: 'post',
    url: '/api/article/getAPageOfArticleVO', params:{type:state.value},
    data: myData.pageParams
  }).then((response) => {
    if (response.data.success) {
      if (response.data.map.articleVOs != null) {
        myData.articleVOs = response.data.map.articleVOs
        myData.pageParams = response.data.map.pageParams
      } else {
        ElMessageBox.alert('无文章！', '结果')
      }
    } else {
      ElMessageBox.alert(response.data.msg, '结果')
    }
    // 分页状态设置为 null，表示不是从“返回列表”而来
    store.page.pageParams = null
  }).catch(() => {
    // 请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
    store.page.pageParams = null
  })
}

getAPage() // 调用函数，获取第一页数据

function handleSizeChange(newRows) {
  // 修改每页记录数时，该方法会被调用，newRows 由 Pagination 组件提供
  myData.pageParams.rows = newRows
  myData.pageParams.page = 1
  getAPage() // 改变每页记录数后，获取并显示第一页内容
}

function handleCurrentChange(newPage) {
  // 切换页码时，该方法会被调用，newPage 由 Pagination 组件提供
  myData.pageParams.page = newPage
  getAPage()
}

function editArticle(articleId) {
  // 跳转至编辑文章前，将文章 id 和页码信息保存到状态，以便今后读取
  store.articleId = articleId
  store.page.pageParams = myData.pageParams
  editArticlePage()
}

function showDialog(articleId) {
  // 显示对话框
  selectedArticleId.value = articleId
  dialogVisible.value = true
}

function deleteArticle() {
  // 删除文章
  axios({
    method: 'post',
    url: '/api/article/deleteById?id=' + selectedArticleId.value
  }).then((response) => {
    if (response.data.success) {
      dialogVisible.value=false
      getAPage() // 删除成功后，刷新列表
    } else {
      ElMessageBox.alert(response.data.msg, '结果')
    }
  }).catch(() => {
    // 请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
  })
}
</script>

<template>
  <el-row>
    <el-col :span="24"><h4 style="margin-left: 10px">文章管理</h4></el-col>
  </el-row>
  <el-row>
    <el-col :span="24">
      <!-- 去的数据集 斑马纹效果 带边框 -->
      <el-space style="margin:0 0 15px">
        <el-radio-group v-model="state" @change="handleCurrentChange(1)">
          <el-radio-button value="id">全部</el-radio-button><el-radio-button v-for="(label,key) in states" :key="key" :value="key">{{label}}</el-radio-button>
        </el-radio-group>
        <el-button @click="showLogs">发布日志</el-button>
      </el-space>
      <el-dialog title="发布日志" v-model="showing">
        <el-table :data="logs" max-height="400" border>
          <el-table-column prop="title" label="文章"/>
          <el-table-column label="操作"><template #default="{row}">{{states[row.event]||row.event}}</template></el-table-column>
          <el-table-column label="时间" width="185"><template #default="{row}">{{stamp(row.created)}}</template></el-table-column>
        </el-table>
      </el-dialog>
      <el-table :data="myData.articleVOs"  stripe border style="width: 100%">
        <el-table-column label="文章标题" min-width="185">
          <!-- 自定义列 -->
          <template #default="scope">
            <!-- 跳转目标  scope.row 表示当前行数据 -->
            <span v-if="scope.row.state!=='published'">{{scope.row.title}}</span>
            <router-link v-else :to="`/article_comment/${scope.row.id}`" style="text-decoration: none">
              {{ scope.row.title }}
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="createDate" label="发布时间" width="170" />
        <el-table-column prop="hits" label="浏览量" width="70" />
        <el-table-column prop="categories" label="所属分类" width="100" />
        <el-table-column label="状态" width="160">
          <template #default="{row}"><el-tag :type="row.state==='published'?'success':'info'">{{states[row.state]}}</el-tag><div v-if="row.due">{{row.due}}</div></template>
        </el-table-column>
        <el-table-column label="操作" min-width="310">
          <!-- 带图标的按钮 -->
          <template #default="scope">
            <el-button type="primary" :icon="Edit" size="small" @click="editArticle(scope.row.id)">编辑</el-button>
            <el-button type="danger" :icon="Delete" size="small" @click="showDialog(scope.row.id)">删除</el-button>
            <el-button size="small" @click="$router.push('/admin_Main/versions/'+scope.row.id)">历史</el-button>
            <el-popconfirm v-if="scope.row.state!=='draft'" title="确认更改发布状态？" @confirm="changeState(scope.row)">
              <template #reference><el-button size="small">{{({published:'下架',offline:'上架',scheduled:'取消定时'})[scope.row.state]}}</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-col>
  </el-row>
  <el-row justify="center" align="middle" style="height: 60px">
    <el-col :span="16">
      <el-pagination
        v-model:current-page="myData.pageParams.page"
        v-model:page-size="myData.pageParams.rows"
        page-sizes="[2, 4, 10, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="myData.pageParams.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :pager-count="7"
      />
    </el-col>
  </el-row>
  <el-dialog v-model="dialogVisible" title="注意" width="30%" center>
    <span>确定要删除吗？</span>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="deleteArticle">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<style scoped>
h4 {
  margin: 0 0 12px;
}

.dialog-footer {
  display: inline-flex;
  gap: 10px;
}
</style>
