<script setup>
import {computed,ref,reactive,watch,onUnmounted} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {ElMessage,ElMessageBox} from 'element-plus'
import {useStore} from '@/stores/my'
import {useBlog,stamp} from '@/js/useBlog'
import Top from '@/components/Top.vue'
import Cropper from '@/components/Cropper.vue'
import avatar from '@/assets/avatars.jpg'
const store=useStore(),route=useRoute(),router=useRouter()
const {get,post}=useBlog()
const tabs={profile:'个人资料',favorites:'我的收藏',history:'阅读历史',inbox:'消息中心'}
const tab=computed(()=>route.params.tab)
const form=ref(),profile=reactive({...store.user.user}),crop=ref(false),passOpen=ref(false)
const pwd=reactive({old:'',value:'',repeat:''})
const rules={
  nickname:[{required:true,whitespace:true,message:'请输入昵称'}],
  email:[{required:true,type:'email',message:'请填写有效邮箱'}]
}
async function save(){
  if(!await form.value.validate().catch(()=>false))return
  store.user.user=await post('user/profile',{},profile)
  ElMessage.success('个人资料已保存')
}
async function password(){
  if(!pwd.old||pwd.repeat!==pwd.value||!/^\w{4,10}$/.test(pwd.value))return ElMessage.warning('请输入原密码，确认新密码一致且为 4 至 10 位字母、数字或下划线')
  await post('user/password',{},pwd)
  Object.assign(pwd,{old:'',value:'',repeat:''})
  passOpen.value=false
  ElMessage.success('密码已更新')
}
const rows=ref([]), folders=ref([]),selected=ref([]),word=ref(''),folder=ref(),category=ref(),onlyNew=ref(false),num=ref(1)
const dest=ref(),message=ref(),opened=ref(false)
const filtered=computed(()=>rows.value.filter(r=>
  (!folder.value||r.folder===folder.value)&&(!category.value||r.categories===category.value)&&
  (!onlyNew.value||!r.seen)&&[r.title,r.body,r.categories].join(' ').toLowerCase().includes(word.value.trim().toLowerCase())))
const paged=computed(()=>filtered.value.slice((num.value-1)*8,num.value*8))
const groups=computed(()=>Object.groupBy(paged.value,r=>stamp(r.seen).slice(0,10)))
watch([word,category,onlyNew,folder],()=>num.value=1)
async function load(){
  const key=tab.value
  if(!store.user.user)return
  if(key==='favorites')folders.value=await get('user/folders')
  if(key!=='profile'){
    const data=await get('user/'+key)
    if(tab.value===key){
      rows.value=data
      num.value=Math.min(num.value,Math.ceil(filtered.value.length/8)||1)
    }
  }
}
watch(tab,()=>{
  word.value=''
  dest.value=folder.value=category.value=null
  onlyNew.value=false
  num.value=1
  rows.value=[]
  selected.value=[]
  load()
},{immediate:true})
const timer=setInterval(()=>{if(tab.value==='inbox'&&!selected.value.length)load()},30000)
onUnmounted(()=>clearInterval(timer))
async function editFolder(id=0,remove=false){
  let name=folders.value.find(f=>f.id===id)?.name||''
  if(!remove){
    const result=await ElMessageBox.prompt('请输入收藏夹名称',id?'重命名':'新建收藏夹',{inputValue:name,inputPattern:/^.{1,40}$/}).catch(()=>null)
    if(!result)return
    name=result.value
  }
  await post('user/folder',{id,name,remove})
  if(remove)folder.value=dest.value=null
  await load()
}
async function collect(to,ids){
  await post('user/collect',{folder:to},ids)
  await load()
}
async function clear(id){
  await post('user/clear',{id})
  await load()
}
async function mark(ids,remove=false){
  await post('user/mark',{remove},ids)
  window.dispatchEvent(new Event('mail'))
  await load()
}
function read(row){
  message.value=row
  opened.value=true
  if(!row.seen)mark([row.id])
}
</script>
<template>
  <Top/>
  <el-row justify="center" style="margin-top:25px">
    <el-col :span="18" v-if="store.user.user">
      <el-tabs :model-value="tab" @tab-change="k=>router.push('/personal/'+k)">
        <el-tab-pane v-for="(label,k) in tabs" :key="k" :label="label" :name="k"/>
      </el-tabs>
      <template v-if="tab==='profile'">
        <el-form :model="profile" :rules="rules" ref="form" label-width="100px" style="max-width:600px;margin-top:25px">
          <el-form-item label="头像"><el-avatar :size="76" :src="store.user.user.avatar||avatar"/><el-button style="margin-left:18px" @click="crop=true">选择与裁剪</el-button></el-form-item>
          <el-form-item label="登录名">{{profile.username}}</el-form-item>
          <el-form-item label="昵称" prop="nickname"><el-input v-model="profile.nickname" maxlength="40" show-word-limit/></el-form-item>
          <el-form-item label="邮箱" prop="email"><el-input v-model="profile.email" maxlength="200"/></el-form-item>
          <el-form-item label="个人简介"><el-input v-model="profile.bio" type="textarea" :rows="4" maxlength="300" show-word-limit/></el-form-item>
          <el-form-item><el-button type="primary" @click="save">保存资料</el-button><el-button @click="passOpen=true">修改密码</el-button></el-form-item>
        </el-form>
        <Cropper avatar v-model="crop" @cropped="url=>store.user.user.avatar=url"/>
        <el-dialog v-model="passOpen" width="440px" title="修改密码">
          <el-form label-width="85px"><el-form-item v-for="(label,k) in {old:'原密码',value:'新密码',repeat:'确认密码'}" :label="label" :key="k">
            <el-input v-model="pwd[k]" type="password" show-password maxlength="10"/>
          </el-form-item></el-form>
          <template #footer><el-button type="primary" @click="password">确认修改</el-button></template>
        </el-dialog>
      </template>
      <template v-else>
        <el-space wrap style="margin:10px 0 20px">
          <el-input clearable v-model="word" placeholder="输入关键词筛选" style="width:185px"/>
          <template v-if="tab==='favorites'">
            <el-select v-model="folder" style="width:155px" clearable placeholder="全部收藏夹"><el-option v-for="f in folders" :key="f.id" :value="f.id" :label="f.name"/></el-select>
            <el-button @click="editFolder()">新建收藏夹</el-button>
            <el-button :disabled="!folder" @click="editFolder(folder)">重命名</el-button>
            <el-popconfirm title="删除这个空收藏夹？" @confirm="editFolder(folder,true)"><template #reference><el-button :disabled="!folder" type="danger" plain>删除夹</el-button></template></el-popconfirm>
          </template>
          <template v-if="tab==='history'">
            <el-select v-model="category" clearable placeholder="全部分类" style="width:175px"><el-option v-for="c in new Set(rows.map(r=>r.categories))" :key="c" :value="c"/></el-select>
            <el-popconfirm title="清空全部阅读历史？" @confirm="clear()"><template #reference><el-button type="danger" plain>清空历史</el-button></template></el-popconfirm>
          </template>
          <template v-if="tab==='inbox'">
            <el-checkbox v-model="onlyNew">只看未读</el-checkbox>
            <el-button @click="mark([])">全部已读</el-button>
            <el-button :disabled="!selected.length" @click="mark(selected)">标为已读</el-button>
            <el-popconfirm title="删除所选消息？" @confirm="mark(selected,true)"><template #reference><el-button :disabled="!selected.length" type="danger">删除</el-button></template></el-popconfirm>
          </template>
        </el-space>
        <template v-if="tab==='history'">
          <el-empty v-if="!filtered.length" description="没有阅读记录"/>
          <el-timeline><el-timeline-item v-for="(items,day) in groups" :key="day" :timestamp="day+' · '+filtered.filter(r=>stamp(r.seen).startsWith(day)).length+' 篇'" placement="top">
            <el-row v-for="r in items" :key="r.id" style="margin-bottom:14px" align="middle" :gutter="14">
              <el-col :span="4"><el-tag>{{r.categories}}</el-tag></el-col>
              <el-col :span="10"><el-link @click="router.push('/article_comment/'+r.id+'?resume=1')">{{r.title}}</el-link></el-col>
              <el-col :span="7"><el-progress :percentage="r.progress"/></el-col>
              <el-col :span="3"><el-button link @click="clear(r.id)">移除</el-button></el-col>
            </el-row>
          </el-timeline-item></el-timeline>
        </template>
        <el-table v-else :data="paged" stripe border @selection-change="list=>selected=list.map(r=>r.id)">
          <el-table-column type="selection"/>
          <template v-if="tab==='favorites'">
            <el-table-column label="文章"><template #default="{row}"><el-link @click="router.push('/article_comment/'+row.id)">{{row.title}}</el-link></template></el-table-column>
            <el-table-column label="收藏夹" width="150"><template #default="{row}">{{folders.find(f=>f.id===row.folder)?.name}}</template></el-table-column>
            <el-table-column label="浏览量" prop="hits" width="105" sortable/>
            <el-table-column label="收藏时间" prop="added" width="185" sortable><template #default="{row}">{{stamp(row.added)}}</template></el-table-column>
            <el-table-column label="操作" width="115"><template #default="{row}"><el-button link type="danger" @click="collect(0,[row.id])">取消收藏</el-button></template></el-table-column>
          </template>
          <template v-else>
            <el-table-column label="类型" prop="kind" width="85"/>
            <el-table-column label="标题"><template #default="{row}"><el-badge :is-dot="!row.seen"><el-link @click="read(row)">{{row.title}}</el-link></el-badge></template></el-table-column>
            <el-table-column label="时间" width="185"><template #default="{row}">{{stamp(row.created)}}</template></el-table-column>
            <el-table-column label="状态" width="85"><template #default="{row}">{{row.seen?'已读':'未读'}}</template></el-table-column>
          </template>
        </el-table>
        <el-space v-if="tab==='favorites'" style="margin-top:16px">
          <el-select v-model="dest" placeholder="目标收藏夹" style="width:165px"><el-option v-for="f in folders" :key="f.id" :value="f.id" :label="f.name"/></el-select>
          <el-button type="primary" :disabled="!dest||!selected.length" @click="collect(dest,selected)">移动所选</el-button>
          <el-popconfirm title="取消收藏所选文章？" @confirm="collect(0,selected)"><template #reference><el-button :disabled="!selected.length">批量取消</el-button></template></el-popconfirm>
        </el-space>
        <el-pagination style="margin:18px 0" v-model:current-page="num" :page-size="8" :total="filtered.length" layout="total,prev,pager,next"/>
        <el-dialog v-model="opened" :title="message?.title"><p style="white-space:pre-wrap">{{message?.body}}</p><el-link v-if="message?.article_id" type="primary" @click="router.push('/article_comment/'+message.article_id)">查看原文</el-link></el-dialog>
      </template>
    </el-col>
    <el-result v-else title="请先登录"><template #extra><el-button @click="router.push('/login')">前往登录</el-button></template></el-result>
  </el-row>
</template>
