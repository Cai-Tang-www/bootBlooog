<script setup>
import Statistics from './Statistics.vue'
import defaultAvatar from '@/assets/me.jpg'
import { reactive, provide, inject } from 'vue'
import { useRouter, RouterView } from 'vue-router'
import { View, DArrowRight } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useStore } from '@/stores/my'

const router = useRouter()
const store = useStore()
const axios = inject('axios')
const aside_state = reactive({ collapse: false, width: '200px' })

// 退出登录：与页面顶部“退出”的实现方式相同
function toExit() {
  axios({
    method: 'post',
    url: '/api/logout' // 与 Security 设置的退出网址一致
  }).then((response) => {
    ElMessageBox.alert(response.data.msg, '结果')
    store.user.user = null // 清除状态中的用户信息
    router.push({ name: 'home' })
  }).catch((error) => { // 请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
  })
}

function toggleCollapse() {
  aside_state.collapse = !aside_state.collapse
  aside_state.width = aside_state.collapse ? '64px' : '200px'
}

// 跳转至编辑文章
function editArticle() {
  router.push({ name: 'publicArticle' })
}

provide('editArticle', editArticle)

// 跳转至管理文章（文章列表）
function gotoArticleManage() {
  router.push({ name: 'manageArticle' })
}

provide('gotoArticleManage', gotoArticleManage)
</script>

<template>
  <el-container class="admin-container">
    <el-aside :width="aside_state.width">
      <el-row>
        <el-col class="left-top">
          <img src="@/assets/bloglogo.jpg" width="50" height="50" alt="MyBlog" />
          <span v-if="!aside_state.collapse" class="big-text">MyBlog</span>
        </el-col>
      </el-row>
      <el-row>
        <el-col>
          <el-menu
            :default-active="$route.path"
            router
            active-text-color="white"
            background-color="#545c64"
            text-color="#a7b1c2"
            :collapse="aside_state.collapse"
            :collapse-transition="false"
          >
            <el-menu-item index="/admin_Main">
              <el-icon><Odometer /></el-icon>
              <span>仪表盘</span>
            </el-menu-item>
            <el-menu-item index="/admin_Main/publish_article">
              <el-icon><Edit /></el-icon>
              <span>发布文章</span>
            </el-menu-item>
            <el-menu-item index="/admin_Main/manage_article">
              <el-icon><Memo /></el-icon>
              <span>文章管理</span>
            </el-menu-item>
            <el-menu-item index="/admin_Main/comments">
              <el-icon><Comment /></el-icon>
              <span>评论管理</span>
            </el-menu-item>
            <el-menu-item index="/admin_Main/categories">
              <el-icon><Filter /></el-icon>
              <span>分类/标签</span>
            </el-menu-item>
            <el-menu-item index="/admin_Main/users">
              <el-icon><Setting /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/personal/inbox"><el-icon><Message /></el-icon><span>消息中心</span></el-menu-item>
          </el-menu>
        </el-col>
      </el-row>
    </el-aside>
    <el-main style="padding: 0">
      <el-row align="middle" justify="space-between" class="admin-top" style="height: 70px">
        <el-col :span="4">
          <span class="toggle-menu" @click="toggleCollapse">
            <el-icon :size="30">
              <Fold v-if="!aside_state.collapse" />
              <Expand v-if="aside_state.collapse" />
            </el-icon>
          </span>
        </el-col>
        <el-col :span="1" class="avatar-col">
          <el-dropdown trigger="click" style="cursor: pointer">
            <span class="el-dropdown-link">
              <img :src="store.user.user?.avatar || defaultAvatar" class="img-circle" alt="管理员头像" />
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :icon="View" style="color: black" @click="router.push('/')">查看网站</el-dropdown-item>
                <el-dropdown-item :icon="DArrowRight" style="color: black" @click="toExit">用户注销</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-col>
      </el-row>
      <el-row class="content-row">
        <el-col class="content-main">
          <Statistics v-if="$route.name === 'adminMain'" />
          <RouterView v-else :key="$route.fullPath" />
        </el-col>
      </el-row>
    </el-main>
  </el-container>
</template>

<style scoped>
.admin-container {
  min-height: calc(100vh - 16px);
}

.el-aside {
  background: #545c64;
  overflow: hidden;
}

.big-text {
  margin-left: 10px;
  font-size: 28px;
  color: #2f353f;
}

.left-top {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 70px;
  background-color: #eee;
}

.el-menu {
  border-right: none;
}

.admin-top {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.toggle-menu {
  margin-left: 5px;
  color: darkgray;
}

.toggle-menu:hover {
  color: black;
  cursor: pointer;
}

.avatar-col {
  display: flex;
  justify-content: flex-end;
  padding-right: 15px;
}

.img-circle {
  border-radius: 50%;
  height: 36px;
  width: 36px;
}

.content-row {
  min-height: calc(100vh - 86px);
  background: #f5f7fa;
}

.content-main {
  padding: 20px;
}
</style>
