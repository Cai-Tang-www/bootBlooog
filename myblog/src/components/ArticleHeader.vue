<script setup>
import { dateFormat } from '@/js/tool.js'
import { ref } from 'vue'

const props = defineProps(['article'])
const size = ref(40) // el-space 组件中使用的间距
</script>

<template>
  <el-row>
    <!-- 响应式设计：浏览器窗口变小时（sm），占用一行（24），md 或更大窗口时，占一行的 11/24 -->
    <el-col :sm="24" :md="11">
      <el-image :src="props.article.thumbnail" />
    </el-col>
    <!-- 窗口为 sm 或更小时，会隐藏（0） -->
    <el-col :sm="0" :md="1"></el-col>
    <el-col :sm="24" :md="12">
      <el-row align="middle">
        <el-col>
          <el-space :size="size">
            <span id="categories" class="categorie-height" v-html="props.article.categories"></span>
            <span class="categorie-height"
              v-html="'发布于' + dateFormat(props.article.created, 'yyyy-MM-dd')"></span>
          </el-space>
        </el-col>
      </el-row>
      <el-row align="middle">
        <el-col>
          <router-link :to="'/article_comment/' + props.article.id" style="text-decoration: none;">
            <span class="title" v-html="props.article.title"></span>
          </router-link>
        </el-col>
      </el-row>
      <el-row align="middle">
        <el-col>
          <span v-html="props.article.content.substring(0, 90)"></span>
        </el-col>
      </el-row>
    </el-col>
    <el-col :span="1"></el-col>
  </el-row>
  <el-divider />
</template>

<style scoped>
/* # 表示元素选择器，hover 表示鼠标在其上时 */
#categories:hover {
  color: #10d07a;
}

.categorie-height {
  line-height: 40px;
}

.title {
  color: #0f9ae0;
  font-size: 20px;
  line-height: 40px;
}
</style>
