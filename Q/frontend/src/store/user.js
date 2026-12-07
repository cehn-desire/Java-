import { defineStore } from 'pinia'

/**
 * 用户状态：保存登录信息
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: localStorage.getItem('userId') || '',
    username: localStorage.getItem('username') || '',
    realName: localStorage.getItem('realName') || '',
    roleCode: localStorage.getItem('roleCode') || ''
  }),
  actions: {
    setLogin(data) {
      this.token = data.token
      this.userId = data.userId
      this.username = data.username
      this.realName = data.realName
      this.roleCode = data.roleCode
      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId)
      localStorage.setItem('username', data.username)
      localStorage.setItem('realName', data.realName || '')
      localStorage.setItem('roleCode', data.roleCode)
    },
    logout() {
      this.token = ''
      this.userId = ''
      this.username = ''
      this.realName = ''
      this.roleCode = ''
      localStorage.clear()
    }
  }
})
