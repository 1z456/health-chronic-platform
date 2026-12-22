import { defineStore } from 'pinia'
import { login as loginApi, getProfile, getMenus, logout as logoutApi } from '@/api/auth'

const TOKEN_KEY = 'ch_token'
const USER_KEY = 'ch_user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null'),
    menus: [],
    loaded: false
  }),

  getters: {
    roleCode: (state) => state.user?.roleCode || '',
    roleName: (state) => state.user?.roleName || '',
    displayName: (state) => state.user?.realName || state.user?.username || '',
    // 菜单中配置的路由集合，用于前端访问控制
    allowedPaths: (state) => {
      const paths = []
      const walk = (list) => {
        (list || []).forEach((menu) => {
          if (menu.path) paths.push(menu.path)
          if (menu.children && menu.children.length) walk(menu.children)
        })
      }
      walk(state.menus)
      return paths
    }
  },

  actions: {
    async login(form) {
      const res = await loginApi(form)
      const data = res.data
      this.token = data.token
      this.user = data.user
      this.menus = data.menus || []
      this.loaded = true
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(data.user))
      return data
    },

    async loadProfile() {
      const [profile, menus] = await Promise.all([getProfile(), getMenus()])
      this.user = profile.data
      this.menus = menus.data || []
      this.loaded = true
      localStorage.setItem(USER_KEY, JSON.stringify(this.user))
    },

    hasAccess(path) {
      if (!path || path === '/') return true
      if (path === '/403' || path === '/404') return true
      return this.allowedPaths.some((allowed) => path === allowed || path.startsWith(`${allowed}/`))
    },

    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 令牌已失效时忽略登出接口异常
      }
      this.reset()
    },

    reset() {
      this.token = ''
      this.user = null
      this.menus = []
      this.loaded = false
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
