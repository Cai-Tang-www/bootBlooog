<script setup>
import { RouterView, useRouter } from 'vue-router'
import { useStore } from '@/stores/my'
import { provide, inject, ref } from 'vue'

const router = useRouter()

// 等待会话恢复，避免刷新详情时丢失会员状态。
const ready = ref(false)
const store = useStore()
inject('axios').get('/api/user/current').then(({data}) => {
  store.user.user = data.map.data
}).catch(() => { store.user.user = null }).finally(() => { ready.value = true })

function toHome() {
  router.push({ name: 'home' })
}

const toAdminMain = () => {
  router.push({ name: 'adminMain' })
}

// 跳转到文章与评论页，articleId 通过路由参数传递
function toArticle(articleId) {
  router.push({ name: 'articleAndComment', params: { articleId: articleId } })
}

// 跳转到登录页
function toLogin() {
  router.push({ name: 'login' })
}

// provide 可以将父组件的数据和函数传给孩子组件
// 第一个参数为提供的函数名称，第二个为自己定义的别名（在后代组件中使用）
provide('toAdminMain', toAdminMain)
provide('toArticle', toArticle)
provide('toLogin', toLogin)
provide('toHome', toHome)
</script>

<template>
  <RouterView v-if="ready" />
</template>

<style scoped></style>
