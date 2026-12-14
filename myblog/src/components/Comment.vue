<script setup>
defineOptions({name:'ThreadComment'})
import {ref} from 'vue'
import {useBlog} from '@/js/useBlog'
import {useStore} from '@/stores/my'
import avatar from '@/assets/avatars.jpg'
const props=defineProps(['comment','canReply'])
const emit=defineEmits(['removed','respond'])
const store=useStore()
const {post,get,page}=useBlog()
const replies=ref([]), open=ref(false), target=ref(), content=ref(''), visible=ref(false)
const count=ref(props.comment.replyCount||0)
async function show(reset=true){
  if(reset)replies.value=[]
  const data=await get('comment/replies',{id:props.comment.id,page:Math.floor(replies.value.length/5)+1})
  replies.value.push(...data)
  open.value=true
}
function respond(row){
  if(props.comment.parentId)return emit('respond',row)
  target.value=row
  visible.value=true
}
async function submit(){
  await page('comment/insert',{},{articleId:props.comment.articleId,parentId:target.value.id,content:content.value})
  count.value++
  content.value=''
  visible.value=false
  await show()
  while(replies.value.length<count.value){
    const n=replies.value.length
    await show(false)
    if(n===replies.value.length)break
  }
}
async function remove(){
  await post('comment/remove',{id:props.comment.id})
  emit('removed')
}
</script>

<template>
  <el-row style="margin-bottom:10px">
    <el-col>
      <div class="comment-header">
        <img class="avatar" :src="props.comment.avatar||avatar">
        <span class="comment-author" >{{props.comment.author}} <template v-if="props.comment.replyTo">回复 {{props.comment.replyTo}}</template></span>
      </div>
    </el-col>
  </el-row>
  <el-row style="margin-bottom:10px">
    <el-col>
      <div class="comment-content" >{{props.comment.content}}</div>
    </el-col>
  </el-row>
  <el-row style="margin-bottom:10px" justify="end">
    <el-col :span="19">
      <el-button v-if="count" link type="primary" @click="open?open=false:show()">{{open?'收起':'展开'}} {{count}} 条回复</el-button>
      <el-button v-if="canReply" link type="primary" @click="respond(props.comment)">回复</el-button>
      <el-popconfirm v-if="store.user.user?.username===props.comment.author" title="删除此评论及下属回复？" @confirm="remove">
        <template #reference><el-button link type="danger">删除</el-button></template>
      </el-popconfirm>
    </el-col>
    <el-col :span="5">
      <div class="comment-time" v-html="props.comment.created"></div>
    </el-col>
  </el-row>
  <div v-if="open" style="border-left:3px solid #eee;padding-left:22px">
    <ThreadComment v-for="r in replies" :key="r.id" :comment="r" :can-reply="canReply" @respond="respond" @removed="count--;show()"/>
    <el-button v-if="replies.length<count" link @click="show(false)">更多回复</el-button>
  </div>
  <el-dialog v-model="visible" :title="'回复 '+target?.author" width="480px" append-to-body>
    <el-input v-model="content" type="textarea" :rows="4" maxlength="2000" show-word-limit/>
    <template #footer><el-button type="primary" :disabled="!content.trim()" @click="submit">发送回复</el-button></template>
  </el-dialog>
</template>

<style scoped>
.comment-header {
  height: 40px;
  display: flex;
  align-items: center;
}

.avatar {
  width: 40px;
  height: 40px;
  border: 1px solid #eaeaea;
  border-radius: 50%;
}

.comment-author {
  font-size: 11px;
  line-height: 40px;
  margin-left: 20px;
  height: 40px;
  color: #5f5f5f;
}

.comment-content {
  font-size: 18px;
}

.comment-time {
  color: #5f5f5f;
  font-size: 12px;
}
</style>
