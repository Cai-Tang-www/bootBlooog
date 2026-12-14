<script setup>
import {ref,computed} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {ElMessageBox} from 'element-plus'
import {useBlog,stamp} from '@/js/useBlog'
const {get,post,page}=useBlog()
const id=Number(useRoute().params.id), router=useRouter()
const rows=ref([]), current=ref({}), compare=ref([]), num=ref(1)
async function load(){
  current.value=(await page('article/selectById',{id})).article
  const history=await get('admin/versions',{id})
  rows.value=[{snapshot:current.value,revision:current.value.revision,id:0,note:'当前版本'},...history.map(r=>({...r,snapshot:JSON.parse(r.snapshot)}))]
  const changed=rows.value.find(r=>r.id && asText(r.id)!==asText(0))
  compare.value=[changed?.id ?? rows.value[1]?.id,0]
}
async function note(row){
  const v=await ElMessageBox.prompt('备注限 120 字','版本备注',{inputValue:row.note,inputPattern:/^.{1,120}$/}).catch(()=>null)
  if(v){await post('admin/note',{id:row.id,note:v.value});row.note=v.value}
}
async function restore(row){
  await post('admin/restore',{id,version:row.id,revision:current.value.revision})
  router.push({name:'publicArticle',query:{id}})
}
function asText(key){
  const a=rows.value.find(r=>r.id===key)?.snapshot
  if(!a)return ''
  const body=new DOMParser().parseFromString(a.content||'','text/html').body
  return [a.title,a.categories,a.tags,body.textContent].join('\n')
}
const diff=computed(()=>{
  const [a,b]=compare.value.map(asText)
  if(!a||!b)return []
  let p=0,s=0,len=Math.min(a.length,b.length)
  while(p<len&&a[p]===b[p])p++
  while(s<len-p&&a[a.length-1-s]===b[b.length-1-s])s++
  return [a,b].map(t=>[t.slice(0,p),t.slice(p,t.length-s),t.slice(t.length-s)])
})
load()
</script>
<template>
  <el-page-header @back="$router.push({name:'manageArticle'})" :content="'历史版本 · '+(current.title||'')"/>
  <el-table :data="rows.slice((num-1)*5,num*5)" stripe border style="margin-top:18px">
    <el-table-column prop="revision" label="版本" width="85"/>
    <el-table-column prop="editor" label="操作人" width="110"/>
    <el-table-column label="快照时间" width="190"><template #default="{row}">{{stamp(row.saved)}}</template></el-table-column>
    <el-table-column prop="note" label="备注"/>
    <el-table-column label="操作" width="230"><template #default="{row}">
      <template v-if="row.id">
        <el-button size="small" @click="note(row)">备注</el-button>
        <el-popconfirm title="当前内容会备份并转为草稿，公开文章将暂时不可见。确定恢复？" width="270" @confirm="restore(row)">
          <template #reference><el-button type="primary" size="small">恢复为草稿</el-button></template>
        </el-popconfirm>
      </template>
    </template></el-table-column>
  </el-table>
  <el-pagination v-model:current-page="num" :total="rows.length" :page-size="5" layout="total,prev,pager,next"/>
  <h4>对比标题、分类、标签与正文文本</h4>
  <el-row :gutter="18" v-if="rows.length>1"><el-col v-for="i in [0,1]" :key="i" :span="12">
    <el-select v-model="compare[i]"><el-option v-for="r in rows" :key="r.id" :label="'版本 '+r.revision+' · '+r.note" :value="r.id"/></el-select>
    <el-card shadow="never" v-if="diff.length"><div style="white-space:pre-wrap;overflow-wrap:anywhere;max-height:360px;overflow:auto">{{diff[i][0]}}<mark :style="{background:i?'#c8f4d2':'#ffd6d6'}">{{diff[i][1]}}</mark>{{diff[i][2]}}</div></el-card>
  </el-col></el-row>
  <el-empty v-else description="下次保存时将保留当前版本"/>
</template>
