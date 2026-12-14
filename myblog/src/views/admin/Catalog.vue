<script setup>
import {ref,computed} from 'vue'
import {useBlog} from '@/js/useBlog'
const {get,post}=useBlog()
const list=ref({categories:[],tags:[]}), tab=ref('categories'), filter=ref(''), page=ref(1)
const visible=ref(false), item=ref({}), form=ref()
const tag=computed(()=>tab.value==='tags')
const filtered=computed(()=>list.value[tab.value].filter(c=>c.name.toLowerCase().includes(filter.value.toLowerCase())))
async function load(){list.value=await get('article/catalog')}
function edit(row={}){
  item.value={id:0,name:'',color:'#409eff',...row}
  visible.value=true
}
async function change(row,remove=false){
  if(!remove&&!await form.value.validate().catch(()=>false))return
  await post('admin/catalog',{id:row.id,name:row.name,color:row.color||'#409eff',tag:tag.value,remove})
  visible.value=false
  await load()
  page.value=1
}
load()
</script>
<template>
  <h4>分类与标签</h4>
  <el-tabs v-model="tab" @tab-change="filter='';page=1"><el-tab-pane label="文章分类" name="categories"/><el-tab-pane label="文章标签" name="tags"/></el-tabs>
  <el-space style="margin-bottom:16px">
    <el-input clearable v-model="filter" @input="page=1" placeholder="按名称筛选"/>
    <el-button type="primary" @click="edit()">新增{{tag?'标签':'分类'}}</el-button>
  </el-space>
  <el-table :data="filtered.slice((page-1)*8,page*8)" border stripe>
    <el-table-column label="名称"><template #default="{row}">
      <el-tag v-if="tag" :color="row.color" effect="dark" style="border:none">{{row.name}}</el-tag><span v-else>{{row.name}}</span>
    </template></el-table-column>
    <el-table-column prop="amount" label="已发布文章数" sortable/>
    <el-table-column label="操作"><template #default="{row}">
      <template v-if="tag||row.name!=='默认分类'">
        <el-button size="small" @click="edit(row)">编辑</el-button>
        <el-popconfirm :title="tag?'从所有文章移除该标签？':'删除后文章将转入默认分类，确定？'" @confirm="change(row,true)" width="250">
          <template #reference><el-button type="danger" size="small">删除</el-button></template>
        </el-popconfirm>
      </template>
      <el-tag v-else type="info">系统保留</el-tag>
    </template></el-table-column>
  </el-table>
  <el-pagination style="margin-top:16px" v-model:current-page="page" :total="filtered.length" :page-size="8" layout="total,prev,pager,next"/>
  <el-dialog v-model="visible" width="420px" :title="(item.id?'编辑':'新增')+(tag?'标签':'分类')" destroy-on-close>
    <el-form :model="item" ref="form" label-width="60px">
      <el-form-item label="名称" prop="name" :rules="[{required:true,whitespace:true,message:'请输入名称'}]"><el-input v-model="item.name" maxlength="40" show-word-limit/></el-form-item>
      <el-form-item v-if="tag" label="颜色"><el-color-picker v-model="item.color" color-format="hex"/></el-form-item>
    </el-form>
    <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="change(item)">保存</el-button></template>
  </el-dialog>
</template>
