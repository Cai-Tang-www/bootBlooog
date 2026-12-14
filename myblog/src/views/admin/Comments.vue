<script setup>
import { ref, reactive } from 'vue'
import { useBlog } from '@/js/useBlog'
const {page,post} = useBlog()
const filters = reactive({title:'',author:'',content:''})
const dates = ref([])
const selected = ref([]), rows = ref([]), detail = ref(), visible = ref(false)
const params = reactive({page:1,rows:8,total:0})
async function load(n=1) {
  params.page=n
  const result=await page('admin/comments',{...filters,start:dates.value?.[0],end:dates.value?.[1]},params)
  rows.value=result.data
  Object.assign(params,result.pageParams)
}
async function remove(ids) {
  await post('admin/comments/delete',{},ids)
  load()
}
load()
</script>
<template>
  <h4>评论管理</h4>
  <el-form inline @submit.prevent="load()">
    <el-form-item v-for="(label,key) in {title:'文章',author:'作者',content:'评论内容'}" :key="key">
      <el-input clearable v-model="filters[key]" :placeholder="label" style="width:145px"/>
    </el-form-item>
    <el-form-item><el-date-picker v-model="dates" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始日期" end-placeholder="结束日期" style="width:245px"/></el-form-item>
    <el-button type="primary" native-type="submit">查询</el-button>
    <el-popconfirm title="同时删除所选主评论下的回复？" @confirm="remove(selected)">
      <template #reference><el-button type="danger" :disabled="!selected.length">批量删除</el-button></template>
    </el-popconfirm>
  </el-form>
  <el-table :data="rows" stripe border @selection-change="r=>selected=r.map(c=>c.id)">
    <el-table-column type="selection"/>
    <el-table-column prop="title" label="文章" show-overflow-tooltip/>
    <el-table-column prop="author" label="作者" width="110"/>
    <el-table-column label="评论内容" show-overflow-tooltip>
      <template #default="{row}"><el-tag v-if="row.parentId" size="small">回复</el-tag> {{row.content}}</template>
    </el-table-column>
    <el-table-column prop="created" label="日期" width="126"/>
    <el-table-column label="操作" width="145">
      <template #default="{row}">
        <el-button size="small" @click="detail=row;visible=true">详情</el-button>
        <el-popconfirm title="删除此评论和下属回复？" @confirm="remove([row.id])">
          <template #reference><el-button type="danger" size="small">删除</el-button></template>
        </el-popconfirm>
      </template>
    </el-table-column>
  </el-table>
  <el-pagination style="margin-top:18px" :current-page="params.page" :page-size="params.rows" :total="params.total" layout="total, prev,pager,next,jumper" @current-change="load"/>
  <el-dialog v-model="visible" title="评论详情"><el-descriptions v-if="detail" border :column="1">
    <el-descriptions-item label="文章">{{detail.title}}</el-descriptions-item>
    <el-descriptions-item label="作者">{{detail.author}} · {{detail.created}}</el-descriptions-item>
    <el-descriptions-item label="评论">{{detail.content}}</el-descriptions-item>
  </el-descriptions></el-dialog>
</template>
