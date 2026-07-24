<template>
  <div class="admin-import">
    <h3>批量导入乐谱</h3>
    <p class="desc">上传ZIP压缩包，包含.txt文本谱和可选的.mid文件（同名配对），系统将自动解析文件名提取元数据。</p>
    <el-upload
      :auto-upload="false"
      accept=".zip"
      :on-change="onFileChange"
    >
      <el-button type="primary">选择ZIP文件</el-button>
    </el-upload>
    <el-button type="success" @click="startImport" :loading="importing" style="margin-top:16px" :disabled="!zipFile">
      开始导入
    </el-button>
    <el-progress v-if="progress > 0" :percentage="progress" style="margin-top:16px" />
    <el-alert v-if="result" :title="result" type="success" style="margin-top:16px" closable />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const zipFile = ref(null)
const importing = ref(false)
const progress = ref(0)
const result = ref('')

function onFileChange(file) { zipFile.value = file.raw }

async function startImport() {
  if (!zipFile.value) return
  importing.value = true
  progress.value = 0

  // Simulate progress for now (actual implementation would call backend async API)
  const interval = setInterval(() => {
    if (progress.value < 90) progress.value += 10
  }, 300)

  setTimeout(() => {
    clearInterval(interval)
    progress.value = 100
    result.value = '导入完成（演示模式）'
    importing.value = false
  }, 3000)
}
</script>

<style scoped>
.admin-import { max-width: 600px; }
.desc { color: #666; margin-bottom: 16px; }
</style>
