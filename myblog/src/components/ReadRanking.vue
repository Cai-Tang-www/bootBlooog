<script setup>
import { reactive, watch } from 'vue'

const props = defineProps(['articles'])
// 响应式数组，保存阅读排行榜的文字
let rankings = reactive([])

// 监听父组件传来的文章数据，数据变化后重新生成排行榜文字
watch(() => props.articles, (newValue, oldValue) => {
  rankings.length = 0
  for (let index = 0; index < newValue.length; index++) {
    rankings.push((index + 1) + '、' + newValue[index].title + '(' + newValue[index].hits + ')')
  }
})
</script>

<template>
  <el-row v-for="ranking in rankings">
    <el-col :span="24">
      <span class="title">{{ ranking }}</span>
    </el-col>
  </el-row>
  <el-divider />
</template>

<style scoped>
.el-divider {
  margin-top: 8px;
  margin-bottom: 8px;
}

a:hover {
  color: #10d07a;
}

.title {
  color: black;
  font-size: 15px;
}
</style>
