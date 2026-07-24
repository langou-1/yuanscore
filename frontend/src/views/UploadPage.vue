<template>
  <div class="upload-page">
    <h2>上传乐谱</h2>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" style="max-width:600px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="乐曲名称" maxlength="256" />
      </el-form-item>
      <el-form-item label="来源">
        <el-input v-model="form.source" placeholder="如：原神、铃芽之旅" />
      </el-form-item>
      <el-form-item label="标签">
        <el-select
          v-model="form.tags"
          multiple
          filterable
          allow-create
          default-first-option
          placeholder="输入标签后回车添加"
          style="width:100%"
        >
          <el-option v-for="t in hotTags" :key="t.name" :label="t.name" :value="t.name" />
        </el-select>
      </el-form-item>
      <el-form-item label="B站链接">
        <el-input v-model="form.bilibiliUrl" placeholder="选填" />
      </el-form-item>
      <el-form-item label="YouTube">
        <el-input v-model="form.youtubeUrl" placeholder="选填" />
      </el-form-item>
      <el-form-item label="文本谱" prop="txtFile">
        <el-upload
          ref="txtUploadRef"
          :auto-upload="false"
          :limit="1"
          accept=".txt"
          :on-change="onTxtChange"
          :on-remove="() => txtFile = null"
        >
          <el-button type="primary" size="small">选择.txt文件</el-button>
          <template #tip><div class="el-upload__tip">仅支持 .txt，最大1MB</div></template>
        </el-upload>
      </el-form-item>
      <el-form-item label="MIDI文件">
        <el-upload
          ref="midiUploadRef"
          :auto-upload="false"
          :limit="1"
          accept=".mid"
          :on-change="onMidiChange"
          :on-remove="() => midiFile = null"
        >
          <el-button size="small">选择.mid文件（可选）</el-button>
          <template #tip><div class="el-upload__tip">仅支持 .mid，最大5MB</div></template>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submit" :loading="uploading">上传</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { createScore } from '../api/score'
import { getHotTags } from '../api/tag'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = ref({ title: '', source: '', tags: [], bilibiliUrl: '', youtubeUrl: '' })
const txtFile = ref(null)
const midiFile = ref(null)
const uploading = ref(false)
const hotTags = ref([])

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  txtFile: [{ required: true, message: '请选择文本谱文件', trigger: 'change' }]
}

function onTxtChange(file) { txtFile.value = file.raw }
function onMidiChange(file) { midiFile.value = file.raw }

async function submit() {
  if (!form.value.title || !txtFile.value) {
    ElMessage.warning('请填写标题并选择文本谱文件')
    return
  }

  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('metadata', JSON.stringify({
      title: form.value.title,
      source: form.value.source,
      tags: form.value.tags,
      bilibiliUrl: form.value.bilibiliUrl,
      youtubeUrl: form.value.youtubeUrl
    }))
    fd.append('txtFile', txtFile.value)
    if (midiFile.value) fd.append('midiFile', midiFile.value)

    const score = await createScore(fd)
    ElMessage.success('上传成功')
    router.push(`/score/${score.id}`)
  } catch (e) {
    ElMessage.error(e.message || '上传失败')
  } finally {
    uploading.value = false
  }
}

onMounted(async () => {
  try { hotTags.value = await getHotTags() } catch {}
})
</script>

<style scoped>
.upload-page { max-width: 700px; margin: 0 auto; }
.upload-page h2 { margin-bottom: 24px; }
</style>
