<script setup>
import {ref,reactive} from 'vue'
import {useBlog} from '@/js/useBlog'
import {useStore} from '@/stores/my'
import {ElMessage} from 'element-plus'
const store=useStore()
const {page,post}=useBlog()
const filters=reactive({q:''}), params=reactive({page:1,rows:8,total:0})
const rows=ref([]), visible=ref(false), item=ref({}), sending=ref(false)
const mail=reactive({title:'',body:''}), form=ref()
async function load(n=1){
  params.page=n
  const result=await page('admin/users',filters,params)
  rows.value=result.data
  Object.assign(params,result.pageParams)
}
function open(row,send){
  sending.value=send
  item.value={...row,valid:!!row.valid}
  mail.title=mail.body=''
  visible.value=true
}
async function save(){
  const {id,valid,roleId}=item.value
  if(sending.value){
    if(!await form.value.validate().catch(()=>false))return
    const count=await post('admin/announce',{uid:id},mail)
    ElMessage.success('已送达 '+count+' 人')
  }else{
    await post('admin/account',{id,valid,role:roleId})
    await load(params.page)
  }
  visible.value=false
}
load()
</script>
<template>
  <h4>用户管理</h4>
  <el-space wrap style="margin-bottom:16px">
    <el-input v-model="filters.q" clearable placeholder="用户名、昵称或邮箱" @keyup.enter="load()"/>
    <el-select clearable v-model="filters.role" placeholder="全部角色" style="width:135px"><el-option label="管理员" :value="1"/><el-option label="普通用户" :value="2"/></el-select>
    <el-select clearable v-model="filters.valid" placeholder="全部状态" style="width:135px"><el-option label="启用" :value="1"/><el-option label="禁用" :value="0"/></el-select>
    <el-button type="primary" @click="load()">查询</el-button>
    <el-button @click="open({},true)">全站公告</el-button>
  </el-space>
  <el-table :data="rows" stripe border>
    <el-table-column prop="username" label="用户名"/>
    <el-table-column prop="nickname" label="昵称"/>
    <el-table-column prop="email" label="邮箱" min-width="160"/>
    <el-table-column label="角色"><template #default="{row}">{{row.roleId===1?'管理员':'普通用户'}}</template></el-table-column>
    <el-table-column label="状态"><template #default="{row}"><el-tag :type="row.valid?'success':'danger'">{{row.valid?'启用':'禁用'}}</el-tag></template></el-table-column>
    <el-table-column label="操作" width="215"><template #default="{row}">
      <el-button size="small" type="primary" :disabled="row.id===store.user.user?.id" @click="open(row,false)">权限设置</el-button>
      <el-button size="small" :disabled="!row.valid" @click="open(row,true)">发消息</el-button>
    </template></el-table-column>
  </el-table>
  <el-pagination style="margin-top:18px" layout="total,prev,pager,next" :current-page="params.page" :total="params.total" :page-size="params.rows" @current-change="load"/>
  <el-dialog v-model="visible" width="490px" :title="(sending?'发送公告 · ':'权限设置 · ')+(item.username||'所有启用用户')" destroy-on-close>
    <el-form v-if="sending" ref="form" :model="mail" label-width="64px">
      <el-form-item v-for="(label,k) in {title:'标题',body:'内容'}" :key="k" :label="label" :prop="k" :rules="[{required:true,whitespace:true,message:'请填写'+label}]">
        <el-input v-model="mail[k]" :maxlength="k==='body'?2000:100" :type="k==='body'?'textarea':'text'" :rows="5"/>
      </el-form-item>
    </el-form>
    <el-form v-else label-width="90px">
      <el-form-item label="角色"><el-radio-group v-model="item.roleId"><el-radio :value="1">管理员</el-radio><el-radio :value="2">普通用户</el-radio></el-radio-group></el-form-item>
      <el-form-item label="启用账号"><el-switch v-model="item.valid"/></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></template>
  </el-dialog>
</template>
