<template>
  <div class="user-center" v-if="auth.user">
    <div class="profile-card">
      <el-avatar :size="64" :src="auth.user.avatarUrl" />
      <div class="profile-info">
        <h2>{{ auth.user.nickname || '未设置昵称' }}</h2>
        <p>{{ auth.user.platform }} 登录</p>
      </div>
      <el-button size="small" @click="showEdit = true">编辑资料</el-button>
    </div>

    <el-dialog v-model="showEdit" title="编辑资料" width="400px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" maxlength="64" />
        </el-form-item>
        <el-form-item label="头像URL">
          <el-input v-model="editForm.avatarUrl" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
  <el-empty v-else description="请先登录" />
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useAuthStore } from '../stores/auth'
import { updateProfile } from '../api/user'
import { ElMessage } from 'element-plus'

const auth = useAuthStore()
const showEdit = ref(false)
const editForm = reactive({ nickname: auth.user?.nickname || '', avatarUrl: auth.user?.avatarUrl || '' })

async function saveProfile() {
  await updateProfile({ nickname: editForm.nickname, avatarUrl: editForm.avatarUrl })
  await auth.fetchUser()
  showEdit.value = false
  ElMessage.success('保存成功')
}
</script>

<style scoped>
.user-center { max-width: 600px; margin: 0 auto; }
.profile-card { display: flex; align-items: center; gap: 16px; padding: 24px; background: #fff; border-radius: 8px; }
.profile-info { flex: 1; }
.profile-info h2 { font-size: 18px; margin-bottom: 4px; }
.profile-info p { color: #999; font-size: 13px; }
</style>
