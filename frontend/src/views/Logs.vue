<template>
  <div class="page">
    <div class="toolbar"><el-input-number v-model="taskId" :min="1" /><el-button @click="load">查询任务日志</el-button></div>
    <el-table :data="rows" class="panel">
      <el-table-column prop="createTime" label="时间" width="190" />
      <el-table-column prop="level" label="级别" width="100" />
      <el-table-column prop="subTaskId" label="子任务" width="100" />
      <el-table-column prop="message" label="内容" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { ref } from 'vue'
import { taskLogs } from '../api/modules'
const taskId = ref(1)
const rows = ref<any[]>([])
const load = async () => { rows.value = ((await taskLogs(taskId.value)) as any).records }
</script>
