import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/HomePage.vue'),
    meta: { layout: 'MainLayout' }
  },
  {
    path: '/score/:id',
    name: 'ScoreDetail',
    component: () => import('../views/ScoreDetailPage.vue'),
    meta: { layout: 'MainLayout' }
  },
  {
    path: '/score/:id/play',
    name: 'ScorePlay',
    component: () => import('../views/ScorePlayPage.vue'),
    meta: { layout: 'BlankLayout' }
  },
  {
    path: '/upload',
    name: 'Upload',
    component: () => import('../views/UploadPage.vue'),
    meta: { layout: 'MainLayout', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginPage.vue'),
    meta: { layout: 'BlankLayout' }
  },
  {
    path: '/auth/callback',
    name: 'AuthCallback',
    component: () => import('../views/AuthCallbackPage.vue'),
    meta: { layout: 'BlankLayout' }
  },
  {
    path: '/user/me',
    name: 'UserCenter',
    component: () => import('../views/UserCenterPage.vue'),
    meta: { layout: 'MainLayout', requiresAuth: true }
  },
  {
    path: '/user/:id',
    name: 'UserProfile',
    component: () => import('../views/UserProfilePage.vue'),
    meta: { layout: 'MainLayout' }
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: () => import('../views/admin/AdminDashboard.vue'),
    meta: { layout: 'BlankLayout', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/scores',
    name: 'AdminScores',
    component: () => import('../views/admin/AdminScoreList.vue'),
    meta: { layout: 'BlankLayout', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/comments',
    name: 'AdminComments',
    component: () => import('../views/admin/AdminCommentList.vue'),
    meta: { layout: 'BlankLayout', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/import',
    name: 'AdminImport',
    component: () => import('../views/admin/AdminBatchImport.vue'),
    meta: { layout: 'BlankLayout', requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
