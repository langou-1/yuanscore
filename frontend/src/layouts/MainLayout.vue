<template>
  <div class="main-layout">
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="logo">原琴谱</router-link>
        <div class="header-search">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索乐谱..."
            clearable
            @keyup.enter="doSearch"
            @clear="doSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <div class="header-actions">
          <template v-if="auth.isLoggedIn">
            <el-button @click="$router.push('/upload')">上传乐谱</el-button>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="auth.user?.avatarUrl" />
                <span class="nickname">{{ auth.user?.nickname || '用户' }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="center">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="auth.isAdmin" command="admin" divided>管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="$router.push('/login')">登录</el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="main-content">
      <slot />
    </main>
    <footer class="footer">
      <p>原琴谱 &copy; 2026 — 原神自动弹琴乐谱分享社区</p>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const searchKeyword = ref('')

function doSearch() {
  router.push({ path: '/', query: { keyword: searchKeyword.value || undefined } })
}

function handleCommand(cmd) {
  switch (cmd) {
    case 'center': router.push('/user/me'); break
    case 'admin': router.push('/admin'); break
    case 'logout': auth.logout(); router.push('/'); break
  }
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 56px;
  display: flex;
  align-items: center;
  gap: 24px;
}
.logo {
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
  text-decoration: none;
  white-space: nowrap;
}
.header-search {
  flex: 1;
  max-width: 400px;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 24px auto;
  padding: 0 20px;
}
.footer {
  text-align: center;
  padding: 24px;
  color: #999;
  font-size: 13px;
  border-top: 1px solid #f0f0f0;
}
</style>
