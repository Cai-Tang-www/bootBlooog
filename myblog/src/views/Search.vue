<script setup>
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
        <el-button type="primary" @click="search">查询</el-button>
      </el-space>
    </el-col>
  </el-row>
  <el-row justify="center" style="margin-top:15px">
    <el-col :offset="1" :span="22">
      <h4 style="margin-left:10px;">查询结果</h4>
    </el-col>
  </el-row>
  <el-row justify="center">
    <el-col :span="22">
      <el-table :data="myData.articleVOs" stripe border style="width: 100%">
        <el-table-column prop="categories" label="所属分类" width="150" />
        <el-table-column label="文章标题" width="800">
          <template #default="scope">
            <router-link :to="'/article_comment/' + scope.row.id" style="text-decoration: none;">
              {{ scope.row.title }}
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="createDate" label="发布时间" width="170" />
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
