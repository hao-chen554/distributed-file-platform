<template>
  <div class="page">
    <div class="metric-grid">
      <div class="metric">文件数量<strong>{{ data.fileCount }}</strong></div>
      <div class="metric">任务数量<strong>{{ data.taskCount }}</strong></div>
      <div class="metric">成功率<strong>{{ data.successRate.toFixed(1) }}%</strong></div>
      <div class="metric">平均耗时<strong>{{ data.avgDurationSeconds.toFixed(1) }}s</strong></div>
    </div>
    <div class="panel"><div ref="chartEl" style="height: 360px"></div></div>
  </div>
</template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { dashboard } from '../api/modules'
const chartEl = ref<HTMLDivElement>()
const data = reactive({ fileCount: 0, taskCount: 0, successRate: 0, avgDurationSeconds: 0, taskTrend: [] as any[] })
onMounted(async () => {
  Object.assign(data, await dashboard())
  const chart = echarts.init(chartEl.value!)
  chart.setOption({
    title: { text: '最近任务趋势' },
    tooltip: {},
    xAxis: { type: 'category', data: data.taskTrend.map((i) => i.date) },
    yAxis: { type: 'value' },
    series: [{ type: 'line', smooth: true, data: data.taskTrend.map((i) => i.count) }]
  })
})
</script>
