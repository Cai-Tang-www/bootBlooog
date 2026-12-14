<script setup>
import { onUnmounted, watch } from 'vue'
import { useBlog } from '@/js/useBlog'
const {get} = useBlog()
const unread = ref(0)
const tabs = {profile:'个人资料',favorites:'我的收藏',history:'阅读历史',inbox:'消息中心'}

import { ref, inject, computed } from 'vue'
import { useStore } from '@/stores/my'
import { ElMessageBox } from 'element-plus'

const toLogin = inject('toLogin')
const toHome = inject('toHome')
const store = useStore()
const size = ref(30)
const axios = inject('axios')

// 根据状态管理中是否保存了用户判断是否已登录
const isLogined = computed(() => store.user.user != null)
// 已登录时显示用户名
const userName = computed(() => isLogined.value ? store.user.user.username : '')

// 退出登录
async function refresh() {
  if (isLogined.value) unread.value = await get('user/unread')
}
watch(isLogined, refresh, { immediate: true })
const timer = setInterval(refresh, 30000)
window.addEventListener('mail', refresh)
onUnmounted(() => {clearInterval(timer); window.removeEventListener('mail', refresh)})
function toExit() {
  axios({
    method: 'post',
    url: '/api/logout' // 与 Security 设置的退出网址一致
  }).then((response) => {
    ElMessageBox.alert(response.data.msg, '结果')
    store.user.user = null // 清除状态中的用户信息
    toHome()
  }).catch((error) => { // 请求失败返回的数据
    ElMessageBox.alert('系统错误！', '结果')
  })
}
</script>

<template>
  <el-row class="top" align="middle">
    <el-col :span="3"></el-col>
    <el-col :span="12">
      <a href="/">CrazyStone个人博客小站</a>
    </el-col>
    <el-col :span="6">
      <el-space :size="size">
        <a @click="toLogin" v-if="!isLogined">登录</a>
        <a @click="toExit" v-if="isLogined">退出</a>
        <el-dropdown v-if="isLogined" trigger="click" @command="path=>$router.push(path)">
          <el-badge :value="unread" :hidden="!unread">
            <span style="font-size:18px;cursor:pointer">{{userName}} ▾</span>
          </el-badge>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="(name,key) in tabs" :key="key" :command="'/personal/'+key">{{name}}</el-dropdown-item>
              <el-dropdown-item v-if="store.user.user.authorities.includes('ROLE_admin')" command="/admin_Main">管理后台</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <router-link title="查询" :to="{ path: '/search' }" style="text-decoration: none;">
          <el-icon>
            <Search class="searchIcon" />
          </el-icon>
        </router-link>
      </el-space>
    </el-col>
    <el-col :span="3"></el-col>
  </el-row>
</template>

<style scoped>
* {
  background: #5f9ea0;
  color: #fff;
  font-size: 22px;
}

.top {
  height: 80px;
}

a {
  text-decoration: none;
  cursor: pointer;
}

a:hover {
  color: #10d07a;
}

.searchIcon {
  color: black;
}

.searchIcon:hover {
  color: #10d07a;
}
</style>
