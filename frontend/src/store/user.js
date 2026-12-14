// Pinia 全局状态（预留）
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    info: JSON.parse(localStorage.getItem('user') || '{}')
  }),
  actions: {
    logout() {
      this.token = ''
      this.info = {}
      localStorage.clear()
    }
  }
})
