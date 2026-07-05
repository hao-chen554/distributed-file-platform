<template>
  <div class="page">
    <div class="toolbar"><el-button @click="load">刷新</el-button></div>
    <el-table :data="rows" class="panel">
      <el-table-column prop="executorId" label="执行器ID" />
      <el-table-column prop="host" label="Host" />
      <el-table-column prop="port" label="端口" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="currentLoad" label="当前负载" />
      <el-table-column prop="lastHeartbeatTime" label="心跳时间" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { executors } from '../api/modules'
const rows = ref<any[]>([])
const load = async () => { rows.value = await executors() as unknown as any[] }
onMounted(load)
</script>
