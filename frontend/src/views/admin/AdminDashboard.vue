<template>
  <div class="admin-page">
    <el-menu mode="horizontal" :default-active="$route.path" @select="handleMenu" background-color="#304156" text-color="#fff" active-text-color="#409eff">
      <el-menu-item index="/admin">概览</el-menu-item>
      <el-menu-item index="/admin/scores">乐谱管理</el-menu-item>
      <el-menu-item index="/admin/comments">评论管理</el-menu-item>
      <el-menu-item index="/admin/import">批量导入</el-menu-item>
      <el-menu-item style="margin-left:auto" @click="$router.push('/')">← 返回首页</el-menu-item>
    </el-menu>
    <div class="admin-content">
      <router-view />
      <div v-if="$route.path === '/admin'">
        <h2>管理后台</h2>
        <el-row :gutter="20">
          <el-col :span="8"><el-statistic title="乐谱总数" :value="stats.totalScores" /></el-col>
          <el-col :span="8"><el-statistic title="用户总数" :value="stats.totalUsers" /></el-col>
          <el-col :span="8"><el-statistic title="标签总数" :value="stats.totalTags" /></el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../api/index'

const router = useRouter()
const stats = ref({ totalScores: 0, totalUsers: 0, totalTags: 0 })

function handleMenu(path) { router.push(path) }

onMounted(async () => {
  try { stats.value = await api.get('/stats') } catch {}
})
</script>

<style scoped>
.admin-page { min-height: 100vh; background: #f0f2f5; }
.admin-content { padding: 24px; max-width: 1200px; margin: 0 auto; }
</style>
