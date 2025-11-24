import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const username = ref(localStorage.getItem('username') || '')
  const isAuthenticated = ref(!!token.value)
  const loading = ref(false)
  const error = ref(null)

  // 操作
  function setCredentials(newToken, newRefreshToken, newUsername) {
    token.value = newToken
    refreshToken.value = newRefreshToken
    username.value = newUsername
    isAuthenticated.value = true
    
    // 存储到本地存储
    localStorage.setItem('token', newToken)
    localStorage.setItem('refreshToken', newRefreshToken)
    localStorage.setItem('username', newUsername)
  }

  function clearCredentials() {
    token.value = ''
    refreshToken.value = ''
    username.value = ''
    isAuthenticated.value = false
    
    // 从本地存储移除
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('username')
  }

  function setLoading(status) {
    loading.value = status
  }

  function setError(err) {
    error.value = err
  }

  function updateToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  // 返回状态和操作
  return {
    token,
    refreshToken,
    username,
    isAuthenticated,
    loading,
    error,
    setCredentials,
    clearCredentials,
    setLoading,
    setError,
    updateToken
  }
})