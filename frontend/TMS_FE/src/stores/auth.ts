import { defineStore } from 'pinia'

/**
 * Store xác thực tối giản: giữ JWT để gắn vào header.
 * (Dev hiện whitelist endpoint nên token không bắt buộc; store sẵn sàng cho khi bật OAuth2.)
 */
export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('tms_token') || '',
    username: localStorage.getItem('tms_username') || '',
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
  },
  actions: {
    setToken(token: string, username = '') {
      this.token = token
      this.username = username
      localStorage.setItem('tms_token', token)
      localStorage.setItem('tms_username', username)
    },
    logout() {
      this.token = ''
      this.username = ''
      localStorage.removeItem('tms_token')
      localStorage.removeItem('tms_username')
    },
  },
})
