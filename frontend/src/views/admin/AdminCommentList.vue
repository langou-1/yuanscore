<template>
  <div class="admin-comments">
    <h3>评论管理</h3>
    <el-table :data="records" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="content" label="内容" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="scoreId" label="乐谱ID" width="80" />
      <el-table-column label="操作" width="80">
        <template #default="{ row }">
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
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

async function fetch() {
  const data = await api.get('/admin/comments', { params: { page: page.value, size } })
  records.value = data.records || []
  total.value = data.total || 0
}

async function handleDelete(id) {
  await api.delete(`/admin/comments/${id}`)
  ElMessage.success('已删除')
  fetch()
}

onMounted(fetch)
</script>
