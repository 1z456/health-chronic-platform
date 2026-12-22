import { createRouter, createWebHistory } from 'vue-router'
import { routes } from './routes'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to) => {
  document.title = to.meta?.title
    ? `${to.meta.title} - 居民健康管理与慢病干预平台`
    : '居民健康管理与慢病干预平台'

  const userStore = useUserStore()

  if (to.meta?.public) {
    if (userStore.token && to.path === '/login') {
      return '/dashboard'
    }
    return true
  }

  if (!userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (!userStore.loaded) {
    try {
      await userStore.loadProfile()
    } catch (e) {
      userStore.reset()
      return { path: '/login' }
    }
  }

  if (!userStore.hasAccess(to.path)) {
    return '/403'
  }
  return true
})

export default router
