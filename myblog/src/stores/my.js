import { defineStore } from 'pinia'
import { reactive, ref } from 'vue'

// 全局状态：articleId 保存当前要编辑的文章 id，page 保存文章列表的分页信息，
// 任意 vue 文件均可访问（访问、修改）这些状态。
export const useStore = defineStore('my', () => {
  const articleId = ref(0)
  const page = reactive({ pageParams: null })

  // 用于记录主页的状态（主页当前显示的页码）
  const home = reactive({ page: 1 })

  // 用于记录文章查询页的状态：查询条件、分页参数、查询结果
  // 这样从文章详情页后退回查询页时，页面能恢复到之前的查询结果
  const search = reactive({
    articleCondition: { title: '', startDate: '', endDate: '' },
    pageParams: { page: 1, rows: 5, total: 0 },
    articleVOs: []
  })

  // 表示登陆用户，用于控制路由跳转（如管理员可以访问管理页面）
  const user = reactive({ user: null })

  return { articleId, page, home, search, user }
})
