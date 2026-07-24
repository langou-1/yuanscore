<template>
  <div class="admin-scores">
    <h3>乐谱管理</h3>
    <el-input v-model="keyword" placeholder="搜索乐谱标题" style="width:300px;margin-bottom:16px" @keyup.enter="fetch" clearable @clear="fetch" />
    <el-table :data="records" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="source" label="来源" width="150" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'info' : 'danger'" size="small">
            {{ row.status === 1 ? '已发布' : row.status === 0 ? '草稿' : '已删除' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page" :total="total" :page-size="size" layout="prev,pager,next" @current-change="fetch" style="margin-top:16px" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/index'
import { ElMessage } from 'element-plus'

const records = ref([])
const page = ref(1)
const size = 20
const total = ref(0)
const keyword = ref('')

async function fetch() {
  const data = await api.get('/admin/scores', { params: { page: page.value, size, keyword: keyword.value || undefined } })
  records.value = data.records || []
  total.value = data.total || 0
}

async function handleDelete(id) {
  try {
    await api.delete(`/admin/scores/${id}`)
    ElMessage.success('已删除')
    fetch()
  } catch {
    ElMessage.error('删除失败')
  }
}

onMounted(fetch)
</script>
