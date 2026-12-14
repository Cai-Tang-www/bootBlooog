<script setup>
import {useBlog} from '@/js/useBlog'
import {onBeforeUnmount,nextTick} from 'vue'
const {get,post}=useBlog()
const reading=ref({}),folders=ref([]),order=ref(false),body=ref()
let pending,progress
function distance(){return Math.max(0,body.value?.getBoundingClientRect().bottom+window.scrollY-window.innerHeight)}
function resume(){window.scrollTo(0,distance()*reading.value.progress/100)}
function save(){
  clearTimeout(pending)
  if(progress!=null&&store.user.user&&articleAndComment.article.id){
    post('user/progress',{id:articleAndComment.article.id,value:progress})
    progress=null
  }
}
function scroll(){
  if(!store.user.user||!body.value)return
  progress=distance()>0?Math.min(100,Math.round(window.scrollY/distance()*100)):100
  pending&&clearTimeout(pending)
  pending=setTimeout(save,500)
}
onBeforeUnmount(()=>{window.removeEventListener('scroll',scroll);save()})
async function favorite(folder){
  await post('user/collect',{folder},[articleAndComment.article.id])
  reading.value.folder=folder
}
function reload(){
  pageParams.page=0
  pageParams.ascending=order.value
  noMore.value=false
  articleAndComment.comments=[]
  load()
}

import Top from "@/components/Top.vue";
import Comment from "@/components/Comment.vue";
import { inject, reactive, ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessageBox } from 'element-plus';
import { useStore } from '@/stores/my';

const route = useRoute()
const router = useRouter()
const axios = inject('axios')
const store = useStore()

// 是否显示评论：只有普通用户（ROLE_common）才可以发表评论
const canComment = ref(false)
if (store.user.user != null && store.user.user.authorities[0] == "ROLE_common") {
  canComment.value = true
}

let articleAndComment = reactive({
  "article": { "content": '' },
  "comments": []
})

let pageParams = { "page": 1, "rows": 2 }

// 打开新闻时，获取新闻和第一页评论
axios({
  method: 'post',
  url: '/api/article/getArticleAndFirstPageCommentByArticleId?articleId=' + route.params.articleId,
  data: pageParams,
  timeout: 3000000
}).then((response) => {
  if (response.data.success) {
    if (response.data.map.article != null) {
      articleAndComment.article = response.data.map.article
      articleAndComment.comments = response.data.map.comments
      reading.value=response.data.map.reading||{}
      if(store.user.user){
        get('user/folders').then(data=>folders.value=data)
        nextTick(()=>{
          window.addEventListener('scroll',scroll)
          if(route.query.resume&&reading.value.progress)resume()
          if(distance()===0)scroll()
        })
      }
    } else {
      ElMessageBox.alert("无文章！", '结果')
    }
  } else {
    ElMessageBox.alert(response.data.msg, '结果')
  }
})

// 分页展示评论
const noMore = ref(false)//是否还有评论
const loading = ref(false)//是否正在加载评论
const disabled = computed(() => loading.value || noMore.value)//计算属性disabled：是否阻止加载新的评论

const load = () => {//滚动到底部时，会调用load方法
  loading.value = true//代表正在加载数据，从而disabled为真（无限滚动组件会禁止无限滚动功能，不会再调用新的load方法，直至disabled为真）
  pageParams.page++
  axios({//从后端获取下一页评论
    method: 'post',
    url: '/api/comment/getPageCommentByArticleId?articleId='
      + route.params.articleId,
    data: pageParams,
    timeout: 3000000
  }).then((response) => {
    if (response.data.success) {
      let comments = response.data.map.comments
      if (comments != null && comments.length > 0) {
        for (let index = 0; index < comments.length; index++) {
          articleAndComment.comments.push(comments[index]);//追加评论到已有评论末尾
        }
      } else if (comments == null || comments.length == 0) {
        noMore.value = true//设置全部评论已加载完毕，从而disabled为真，无限滚动组件会禁止无限滚动功能
      }
    } else {
      ElMessageBox.alert(response.data.msg, '结果')
    }
    loading.value = false//本次加载完毕，从而disabled为假，恢复无限滚动功能
  }).catch((error) => {//请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
    loading.value = false//本次加载完毕，从而disabled为假，恢复无限滚动功能
  })
}

// 添加评论
const commentContent = ref('')
function submit() {
  axios({
    method: 'post',
    url: '/api/comment/insert',
    data: { "articleId": route.params.articleId, "content": commentContent.value },
    timeout: 3000000
  }).then((response) => {
    if (response.data.success) {//javascript数组的方法，添加一个元素到数组首部
      reload()
      //element-plus的MessageBox消息弹框
      ElMessageBox.alert(response.data.msg, '结果', {
        confirmButtonText: '确定',
        callback: (action) => {//回调函数，用户点击确定后会被调用
          commentContent.value = ''//清除评论
        },
      })
    } else {
      ElMessageBox.alert(response.data.msg, '结果')
    }
  }).catch((error) => {//请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
  })
}
</script>

<template>
  <el-affix>
    <Top />
  </el-affix>

  <el-row>
    <el-col :span="14" :offset="5">
      <el-space wrap style="margin:15px 0" v-if="store.user.user&&articleAndComment.article.id">
        <el-dropdown trigger="click" @command="favorite">
          <el-button type="primary" plain>{{reading.folder?'已收藏 · '+(folders.find(f=>f.id===reading.folder)?.name||''):'收藏文章'}} ▾</el-button>
          <template #dropdown><el-dropdown-menu>
            <el-dropdown-item v-for="f in folders" :key="f.id" :command="f.id">{{f.name}}</el-dropdown-item>
            <el-dropdown-item divided v-if="reading.folder" :command="0">取消收藏</el-dropdown-item>
          </el-dropdown-menu></template>
        </el-dropdown>
        <el-button v-if="reading.progress" @click="resume">继续阅读 {{reading.progress}}%</el-button>
      </el-space>
      <div ref="body" v-html="articleAndComment.article.content"></div>
    </el-col>
  </el-row>
  <!-- 文章数据到达后再渲染评论区：避免组件挂载时列表高度不足，无限滚动会立刻把后续页全部加载完 -->
  <el-row v-if="articleAndComment.article.id" style="background-color: #f7f7f7;">
    <el-col :span="14" :offset="5">
      <el-radio-group v-model="order" @change="reload" :disabled="loading" style="margin:12px 0">
        <el-radio-button :value="false">最新优先</el-radio-button><el-radio-button :value="true">最早优先</el-radio-button>
      </el-radio-group>
      <ul v-infinite-scroll="load" :infinite-scroll-disabled="disabled" class="infinite-list">
        <li class="infinite-list-item" v-if="canComment && articleAndComment.article.allowComment">
          <el-row>
            <el-col>
              <el-input v-model="commentContent" :autosize="{ minRows: 4 }"
                        type="textarea" placeholder="评论不能为空！" minlength="2" />
            </el-col>
          </el-row>
          <el-row justify="end">
            <el-col :xs="8" :sm="6" :md="4">
              <el-button @click="submit" type="primary" round style="margin-top: 5px;">提交评论</el-button>
            </el-col>
          </el-row>
        </li>
        <li v-for="comment in articleAndComment.comments" :key="comment.id" class="infinite-list-item">
          <Comment :comment="comment" :can-reply="canComment && articleAndComment.article.allowComment" @removed="reload"/>
        </li>
      </ul>
      <p v-if="loading">加载中...</p>
      <p v-if="noMore" class="end-comment">已显示全部评论。</p>
    </el-col>
  </el-row>
</template>

<style scoped>
.infinite-list {
  padding: 0;
  margin: 0;
  list-style: none; /* 消除列表默认的样式 */
}

.infinite-list-item {
  background: #fff;
  margin-bottom: 10px;
  margin-top: 10px;
  padding: 20px;
}

.end-comment {
  text-align: center;
  color: #909399;
  font-size: 14px;
  padding-bottom: 10px;
}
</style>
