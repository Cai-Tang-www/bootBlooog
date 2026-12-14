import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/personal/:tab', component: () => import('../views/Personal.vue') },
    {
      path: '/',
      name: 'home',
      component: () => import('../views/index.vue')
    },
    {
      // articleId 是路由参数，访问 /article_comment/13 时进入文章与评论页
      path: '/article_comment/:articleId',
      name: 'articleAndComment',
      component: () => import('../views/ArticleAndComment.vue')
    },
    {
      // 文章查询页
      path: '/search',
      name: 'search',
      component: () => import('../views/Search.vue')
    },
    {
      // 登录页
      path: '/login',
      name: 'login',
      component: () => import('../views/common/Login.vue')
    },
    {
      path: '/admin_Main',      name: 'adminMain',
      component: () => import('../views/admin/AdminMain.vue'),
      children: [
        { path: 'comments', component: () => import('../views/admin/Comments.vue') },
        { path: 'categories', component: () => import('../views/admin/Catalog.vue') },
        { path: 'users', component: () => import('../views/admin/Users.vue') },
        { path: 'versions/:id', component: () => import('../views/admin/Versions.vue') },
        {
          // /admin_Main/publish_article 渲染到 AdminMain.vue 的 RouterView 内。
          path: 'publish_article',
          name: 'publicArticle',
          component: () => import('../views/admin/PublishArticle.vue')
        },
        {
          // /admin_Main/manage_article 渲染到 AdminMain.vue 的 RouterView 内，显示文章列表。
          path: 'manage_article',
          name: 'manageArticle',
          component: () => import('../views/admin/ManageArticle.vue')
        }
      ]
    }
  ]
})

export default router
