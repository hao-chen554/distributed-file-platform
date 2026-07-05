<template>
  <div class="page">
    <div class="toolbar"><el-button @click="load">刷新</el-button></div>
    <el-table :data="rows" class="panel">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="taskName" label="任务名" />
      <el-table-column prop="taskType" label="类型" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="进度">
        <template #default="{ row }">{{ row.successShards }}/{{ row.totalShards }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }"><el-button link type="primary" @click="$router.push(`/tasks/${row.id}`)">详情</el-button></template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { tasks } from '../api/modules'
const rows = ref<any[]>([])
const load = async () => { rows.value = ((await tasks()) as any).records }
onMounted(load)
</script>
