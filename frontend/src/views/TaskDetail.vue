<template>
  <div class="page">
    <div class="toolbar">
      <el-button @click="load">刷新</el-button>
      <el-button type="warning" @click="retry">重试失败分片</el-button>
      <el-link v-if="task?.status === 'SUCCESS' || task?.status === 'PARTIAL_SUCCESS'" :href="`/api/tasks/${id}/result`" target="_blank">下载结果</el-link>
    </div>
    <div class="panel" style="margin-bottom: 14px">
      <h3>{{ task?.taskName }}</h3>
      <el-progress :percentage="progress" />
      <p>状态：{{ task?.status }}，处理数量：{{ task?.processedCount }}，失败原因：{{ task?.failReason || '-' }}</p>
    </div>
    <el-table :data="subs" class="panel">
      <el-table-column prop="shardIndex" label="分片" width="80" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="retryCount" label="重试" />
      <el-table-column prop="executorId" label="执行器" />
      <el-table-column prop="failReason" label="失败原因" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { retryTask, subTasks, taskDetail } from '../api/modules'
const id = Number(useRoute().params.id)
const task = ref<any>()
const subs = ref<any[]>([])
const progress = computed(() => task.value?.totalShards ? Math.round(task.value.successShards * 100 / task.value.totalShards) : 0)
const load = async () => { task.value = await taskDetail(id); subs.value = ((await subTasks(id)) as any).records }
const retry = async () => { await retryTask(id); await load() }
onMounted(load)
</script>
