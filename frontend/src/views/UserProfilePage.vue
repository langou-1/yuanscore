<template>
  <div class="user-profile" v-if="user">
    <div class="profile-header">
      <el-avatar :size="80" :src="user.avatarUrl" />
      <h2>{{ user.nickname }}</h2>
      <p>{{ user.platform }} 登录 · {{ formatTime(user.createdAt) }} 加入</p>
    </div>
  </div>
  <el-empty v-else description="用户不存在" />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getUserProfile } from '../api/user'

const route = useRoute()
const user = ref(null)

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN')
}

onMounted(async () => {
  try { user.value = await getUserProfile(route.params.id) } catch {}
})
</script>

<style scoped>
.user-profile { max-width: 600px; margin: 0 auto; }
.profile-header { text-align: center; padding: 40px 0; }
.profile-header h2 { margin: 12px 0 4px; }
.profile-header p { color: #999; font-size: 13px; }
</style>
