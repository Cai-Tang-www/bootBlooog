<script setup>
import {ref} from 'vue'
import {useBlog} from '@/js/useBlog'
const {get}=useBlog()
const catalog=ref({categories:[],tags:[]})
get('article/catalog').then(c=>catalog.value=c)
function highlight(title){
  const keyword=data.articleCondition.title?.trim()
  if(!keyword)return [title]
  const i=title.toLowerCase().indexOf(keyword.toLowerCase())
  return i<0?[title]:[title.slice(0,i),title.slice(i,i+keyword.length),title.slice(i+keyword.length)]
}
function reset(){
  data.articleCondition={title:'',tags:[],order:'new'}
  data.pageParams.page=1
  search()
}

import Top from '@/components/Top.vue'
import { reactive, inject } from 'vue'
import { ElMessageBox } from 'element-plus'
import { onBeforeRouteLeave } from 'vue-router'
import { useStore } from '@/stores/my'

const store = useStore()

// 分页查询文章的参数，初始值从状态管理中读取（恢复上次的查询条件）
const data = reactive({
  articleCondition: store.search.articleCondition,
  pageParams: store.search.pageParams
})

let myData = reactive({
  articleVOs: store.search.articleVOs
})

const axios = inject('axios')

function search() {
  const c=data.articleCondition
  if((c.endDate&&c.startDate>c.endDate)||['Hits','Comments'].some(k=>c['max'+k]!=null&&c['min'+k]>c['max'+k]))return ElMessageBox.alert('范围起点不能超过终点')
  axios({
    method: 'post',
    url: '/api/article/articleSearch',
    data: data
  }).then((response) => {
    if (response.data.success) {
      myData.articleVOs = response.data.map.articleVOs
      data.pageParams = response.data.map.pageParams
      // 把查询条件、分页参数和查询结果保存到状态管理中，供后退回本页时恢复
      store.search.articleCondition = data.articleCondition
      store.search.pageParams = data.pageParams
      store.search.articleVOs = myData.articleVOs
    } else {
      ElMessageBox.alert(response.data.msg, '结果')
    }
  }).catch((error) => { // 请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
  })
}

// 点击分页组件时，按新的页码重新查询
function handleCurrentChange(newPage) {
  data.pageParams.page = newPage
  search()
}

// 导航守卫：离开查询页时保存当前的查询条件与查询结果
onBeforeRouteLeave((to, from) => {
  store.search.articleCondition = data.articleCondition
  store.search.pageParams = data.pageParams
  store.search.articleVOs = myData.articleVOs
  return true
})
</script>

<template>
  <el-affix><Top /></el-affix>
  <el-row justify="center" style="margin-top:30px">
    <el-col :span="12">
      <el-input v-model="data.articleCondition.title" placeholder="文章标题" clearable />
    </el-col>
  </el-row>
  <el-row justify="center" style="margin-top:15px">
    <el-col :span="12">
      <el-space :size="40">
        <!-- element-plus的日期组件，指定格式 -->
        <el-date-picker v-model="data.articleCondition.startDate" type="date" placeholder="开始日期"
          value-format="YYYY-MM-DD" />
        <el-date-picker v-model="data.articleCondition.endDate" type="date" placeholder="结束日期"
          value-format="YYYY-MM-DD" />
        <el-button type="primary" @click="data.pageParams.page=1;search()">查询</el-button>
      </el-space>
    </el-col>
  </el-row>
  <el-row justify="center" style="margin-top:15px">
    <el-col :offset="1" :span="22">
      <el-form inline label-width="68px">
        <el-form-item label="分类"><el-select v-model="data.articleCondition.categories" clearable placeholder="全部分类" style="width:150px">
          <el-option v-for="c in catalog.categories" :key="c.id" :label="c.name" :value="c.name"/>
        </el-select></el-form-item>
        <el-form-item label="标签"><el-select v-model="data.articleCondition.tags" multiple collapse-tags clearable placeholder="同时包含" style="width:200px">
          <el-option v-for="t in catalog.tags" :key="t.id" :label="t.name" :value="t.name"/>
        </el-select></el-form-item>
        <el-form-item label="排序"><el-select v-model="data.articleCondition.order" placeholder="最新" style="width:140px">
          <el-option label="最新" value="new"/><el-option label="浏览量" value="hits"/><el-option label="评论数" value="comments"/>
        </el-select></el-form-item>
        <el-form-item><el-checkbox v-model="data.articleCondition.body">包含正文</el-checkbox></el-form-item>
        <el-button @click="reset">重置</el-button><br/>
        <el-form-item v-for="(label,key) in {Hits:'浏览量',Comments:'评论数'}" :key="key" :label="label">
          <el-input-number v-model="data.articleCondition['min'+key]" :min="0" :precision="0" placeholder="最低" controls-position="right"/> 至
          <el-input-number v-model="data.articleCondition['max'+key]" :min="0" :precision="0" placeholder="最高" controls-position="right"/>
        </el-form-item>
      </el-form>
      <h4 style="margin-left:10px;">查询结果</h4>
    </el-col>
  </el-row>
  <el-row justify="center">
    <el-col :span="22">
      <el-table :data="myData.articleVOs" stripe border style="width: 100%">
        <el-table-column prop="categories" label="所属分类" width="150" />
        <el-table-column label="文章标题" min-width="280">
          <template #default="scope">
            <router-link :to="'/article_comment/' + scope.row.id" style="text-decoration: none;">
              <span v-for="(part,i) in highlight(scope.row.title)" :key="i"><mark v-if="i===1">{{part}}</mark><template v-else>{{part}}</template></span>
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" show-overflow-tooltip/>
        <el-table-column prop="hits" label="浏览" width="78"/>
        <el-table-column prop="commentsNum" label="评论" width="78"/>
        <el-table-column prop="createDate"  label="发布时间" width="170" />
      </el-table>
    </el-col>
  </el-row>
  <el-row justify="center" style="margin-top:15px">
    <el-col :span="22">
      <!-- element-plus的分页组件 -->
      <el-pagination v-model:current-page="data.pageParams.page" v-model:page-size="data.pageParams.rows"
        layout="prev, pager, next" :total="data.pageParams.total" @current-change="handleCurrentChange" />
    </el-col>
  </el-row>
</template>

<style scoped>
</style>
