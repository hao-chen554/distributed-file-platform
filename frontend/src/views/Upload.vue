<template>
  <div class="page">
    <div class="panel">
      <div class="toolbar">
        <input type="file" @change="pick" />
        <el-button type="primary" :disabled="!file || uploading" @click="start">开始上传</el-button>
      </div>
      <el-progress :percentage="percent" />
      <p v-if="fileId">文件 ID：{{ fileId }}</p>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import md5Lib from 'js-md5'
import { fileProgress, initUpload, mergeFile, uploadChunk } from '../api/modules'
const file = ref<File>()
const percent = ref(0)
const fileId = ref<number>()
const uploading = ref(false)
const pick = (e: Event) => { file.value = (e.target as HTMLInputElement).files?.[0] }
const md5 = async (f: File) => {
  return md5Lib(await f.arrayBuffer())
}
const start = async () => {
  if (!file.value) return
  uploading.value = true
  try {
    const digest = await md5(file.value)
    const init = await initUpload({ originalName: file.value.name, md5: digest, size: file.value.size, contentType: file.value.type }) as any
    fileId.value = init.fileId
    if (init.instantUploaded) { percent.value = 100; ElMessage.success('秒传成功'); return }
    const uploaded = new Set<number>(init.uploadedChunks)
    for (let i = 0; i < init.totalChunks; i++) {
      if (!uploaded.has(i)) {
        const startAt = i * init.chunkSize
        await uploadChunk(init.fileId, i, file.value.slice(startAt, Math.min(file.value.size, startAt + init.chunkSize)))
      }
      percent.value = Math.round(((i + 1) / init.totalChunks) * 100)
    }
    await mergeFile(init.fileId)
    const timer = setInterval(async () => {
      const p = await fileProgress(init.fileId) as any
      if (p.status === 'COMPLETED') { clearInterval(timer); ElMessage.success('合并完成') }
    }, 1500)
  } finally {
    uploading.value = false
  }
}
</script>
