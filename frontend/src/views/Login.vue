<template>
  <div class="login">
    <el-form class="box" :model="form" @submit.prevent>
      <h1>分布式大文件处理平台</h1>
      <el-form-item><el-input v-model="form.username" placeholder="用户名" /></el-form-item>
      <el-form-item><el-input v-model="form.password" placeholder="密码" type="password" show-password /></el-form-item>
      <el-button type="primary" style="width: 100%" @click="submit">登录</el-button>
      <el-button text style="width: 100%; margin: 8px 0 0" @click="doRegister">注册普通用户</el-button>
      <p>测试账号：admin / admin123，demo / user123</p>
    </el-form>
  </div>
</template>
<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login, register } from '../api/modules'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const form = reactive({ username: 'demo', password: 'user123' })
const submit = async () => {
  const res = await login(form) as any
  auth.setAuth(res.token, res.username)
  router.push('/dashboard')
}
const doRegister = async () => {
  await register(form)
  await submit()
}
</script>
<style scoped>
.login { min-height: 100vh; display: grid; place-items: center; background: linear-gradient(135deg, #f5f7fb, #edf2f7); }
.box { width: min(380px, calc(100vw - 32px)); background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 26px; }
h1 { font-size: 22px; margin: 0 0 22px; }
p { margin: 12px 0 0; color: #6b7280; font-size: 13px; }
</style>
