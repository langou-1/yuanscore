<template>
  <div class="login-page">
    <div class="login-card">
      <h2>登录原琴谱</h2>
      <p class="desc">选择以下方式登录</p>
      <el-button size="large" style="width:100%;margin-bottom:12px" @click="login('qq')">
        QQ 登录
      </el-button>
      <el-button size="large" style="width:100%" @click="login('wechat')">
        微信登录
      </el-button>
    </div>
  </div>
</template>

<script setup>
function login(platform) {
  // Dev mode: skip real OAuth, simulate callback with a test code
  // Production: use getAuthorizeUrl(platform) to get real OAuth URL
  const fakeCode = 'dev_' + platform + '_' + Date.now()
  window.location.href = `http://localhost:8080/api/v1/auth/${platform}/callback?code=${fakeCode}&state=yuanscore`
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}
.login-card {
  background: #fff;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  width: 320px;
  text-align: center;
}
.login-card h2 { margin-bottom: 8px; }
.desc { color: #999; margin-bottom: 24px; font-size: 14px; }
</style>
