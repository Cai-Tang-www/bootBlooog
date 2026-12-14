<script setup>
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
        <span v-html="userName"></span>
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
