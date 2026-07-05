<template>
  <div class="page">
    <div class="toolbar"><el-button @click="load">刷新</el-button></div>
    <el-table :data="rows" class="panel">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="originalName" label="文件名" />
      <el-table-column prop="size" label="大小" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }"><el-link :href="`/api/files/${row.id}/download`" target="_blank">下载</el-link></template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { files } from '../api/modules'
const rows = ref<any[]>([])
const load = async () => { rows.value = ((await files()) as any).records }
onMounted(load)
</script>
