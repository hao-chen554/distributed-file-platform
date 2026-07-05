<template>
  <div class="page">
    <el-form class="panel" label-width="110px" :model="form">
      <el-form-item label="文件 ID"><el-input-number v-model="form.fileId" :min="1" /></el-form-item>
      <el-form-item label="任务名称"><el-input v-model="form.taskName" /></el-form-item>
      <el-form-item label="任务类型">
        <el-select v-model="form.taskType">
          <el-option label="文本行数统计" value="LINE_COUNT" />
          <el-option label="关键字过滤" value="KEYWORD_FILTER" />
          <el-option label="CSV列数校验" value="CSV_VALIDATE" />
        </el-select>
      </el-form-item>
      <el-form-item label="参数"><el-input v-model="form.taskParam" placeholder="关键字或 CSV 列数" /></el-form-item>
      <el-form-item label="优先级"><el-input-number v-model="form.priority" /></el-form-item>
      <el-form-item label="路由策略">
        <el-radio-group v-model="form.routingStrategy">
          <el-radio-button label="LEAST_LOAD">最少负载</el-radio-button>
          <el-radio-button label="ROUND_ROBIN">轮询</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="submit">创建任务</el-button></el-form-item>
    </el-form>
  </div>
</template>
<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { createTask } from '../api/modules'
const form = reactive({ fileId: 1, taskName: '关键字过滤任务', taskType: 'KEYWORD_FILTER', taskParam: 'keyword', priority: 5, routingStrategy: 'LEAST_LOAD' })
const submit = async () => { const id = await createTask(form); ElMessage.success(`任务已创建：${id}`) }
</script>
