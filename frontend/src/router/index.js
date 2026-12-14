import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/login/Login.vue') },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/Index.vue'), meta: { title: '数据看板' } },
      { path: 'residents', name: 'Residents', component: () => import('@/views/residents/List.vue'), meta: { title: '居民档案' } },
      { path: 'chronic', name: 'Chronic', component: () => import('@/views/chronic/List.vue'), meta: { title: '慢病管理' } },
      { path: 'followup', name: 'Followup', component: () => import('@/views/followup/List.vue'), meta: { title: '随访计划' } },
      { path: 'examination', name: 'Examination', component: () => import('@/views/examination/List.vue'), meta: { title: '体检数据' } },
      { path: 'system', name: 'System', component: () => import('@/views/system/Index.vue'), meta: { title: '系统管理' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 简单路由守卫：无 token 跳登录
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
