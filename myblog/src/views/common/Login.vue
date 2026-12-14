<script setup>
import { reactive, ref, inject } from 'vue'
import { ElMessageBox } from 'element-plus'
import qs from 'qs'
import { useStore } from '@/stores/my'

const store = useStore()
const axios = inject('axios')
const toAdminMain = inject('toAdminMain')
const toHome = inject('toHome')

const formSize = ref('default')
const ruleFormRef = ref(null)
const user = reactive({
  "username": "",
  "password": ""
})

// 设置表单验证规则
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名！', trigger: 'blur' },
    { min: 2, max: 10, message: '长度3-10', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码！', trigger: 'blur' },
    { min: 4, max: 10, message: '长度3-10', trigger: 'blur' },
    {
      pattern: /^[A-Za-z0-9_]+$/,
      message: '请输入正确的密码',
      trigger: ['blur', 'change']
    }
  ]
})

// 表单验证
const submitForm = async (formEl) => {
  if (!formEl) return
  await formEl.validate((valid, fields) => {
    if (valid) { // 如果验证通过，则可以提交表单数据
      axios({
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded'
        },
        method: 'post',
        url: '/api/login', // 要和服务器端 Security 设置的登录网址一致
        data: qs.stringify(user)
      }).then((response) => {
        if (response.data.success) {
          store.user.user = response.data.map.user
          if (response.data.map.user.authorities[0] == "ROLE_common") {
            toHome() // 普通用户跳转到主页
          } else if (response.data.map.user.authorities[0] == "ROLE_admin") {
            toAdminMain() // 管理员用户跳转到管理页面
          }
        } else {
          ElMessageBox.alert(response.data.msg, '结果')
        }
      }).catch((error) => { // 请求失败返回的数据
        ElMessageBox.alert('系统错误！', '结果')
      })
    } else {
      ElMessageBox.alert("验证失败！", '结果')
    }
  })
}
</script>

<template>
  <div class="log">
    <el-row justify="center">
      <el-col :span="10">
        <h1 class="log-title">~欢迎登录博客~</h1>
      </el-col>
    </el-row>
    <el-row justify="center">
      <el-col :span="8">
        <el-form ref="ruleFormRef" :model="user" :rules="rules" :size="formSize" label-width="120px">
          <el-form-item label="用户名：" prop="username">
            <el-input v-model="user.username" />
          </el-form-item>
          <el-form-item label="密码：" prop="password">
            <el-input v-model="user.password" type="password" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="submitForm(ruleFormRef)">登陆</el-button>
          </el-form-item>
        </el-form>
      </el-col>
    </el-row>
    <el-row justify="center">
      <el-col :span="8">
        <p style="margin: 80px; color: #2E203C">
          2022 © Powered By <a style="color: #0e90d2">CrazyStone</a>
        </p>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.log-title {
  font-size: 4rem;
  color: black;
  margin-top: 180px;
}

.log {
  width: 100%;
  height: 100%;
  background: url('@/assets/back.jpg') #000 no-repeat;
  background-size: 100% 100%;
  height: 624px;
}
</style>
