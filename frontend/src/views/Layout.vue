<template>
  <el-container class="layout">
    <el-aside width="220px">
      <div class="brand">File Platform</div>
      <el-menu router default-active="/dashboard">
        <el-menu-item index="/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/upload">分片上传</el-menu-item>
        <el-menu-item index="/files">文件列表</el-menu-item>
        <el-menu-item index="/tasks/create">创建任务</el-menu-item>
        <el-menu-item index="/tasks">任务列表</el-menu-item>
        <el-menu-item index="/logs">执行日志</el-menu-item>
        <el-menu-item index="/executors">执行器监控</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <span>{{ auth.username }}</span>
        <el-button text @click="logout">退出</el-button>
      </el-header>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>
<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
const auth = useAuthStore()
const router = useRouter()
const logout = () => { auth.logout(); router.push('/login') }
</script>
<style scoped>
.layout { min-height: 100vh; }
.brand { height: 56px; display: flex; align-items: center; padding-left: 20px; font-weight: 700; border-bottom: 1px solid #e5e7eb; }
.el-aside { background: #fff; border-right: 1px solid #e5e7eb; }
.el-header { background: #fff; border-bottom: 1px solid #e5e7eb; display: flex; align-items: center; justify-content: flex-end; gap: 10px; }
.el-main { padding: 0; }
</style>
