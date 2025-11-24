import axios from 'axios'
import { useAuthStore } from '../stores/auth'
import { encryptData } from '../utils/crypto'

// 创建axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api', // 后端API基础路径
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const authStore = useAuthStore()
    // 如果有token，添加到请求头
    if (authStore.token) {
      config.headers['Authorization'] = `Bearer ${authStore.token}`
    }
    
    // 加密请求数据
    if (config.method !== 'get' && config.data) {
      config.data = encryptData(config.data)
    }
    
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    // 尝试解密响应数据
    try {
      if (response.data && typeof response.data === 'string') {
        // 检查是否是加密数据
        if (response.data.length > 20 && !response.data.includes(' ') && /^[A-Za-z0-9+/=]+$/.test(response.data)) {
          const decryptedData = decryptData(response.data)
          response.data = {
            data: decryptedData
          }
        }
      }
    } catch (e) {
      console.error('解密响应数据失败:', e)
    }
    return response
  },
  async error => {
    const originalRequest = error.config
    const authStore = useAuthStore()
    
    // 如果是401错误且不是刷新token的请求
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true
      
      try {
        // 使用refreshToken获取新的token
        const response = await axios.post(
          'http://localhost:8080/api/auth/refresh',
          {},
          {
            headers: {
              'Authorization': `Bearer ${authStore.refreshToken}`
            }
          }
        )
        
        const { token, refreshToken } = response.data
        
        // 更新token
        authStore.setCredentials(token, refreshToken, authStore.username)
        
        // 更新原请求的token并重新发送
        originalRequest.headers['Authorization'] = `Bearer ${token}`
        return api(originalRequest)
      } catch (refreshError) {
        // 刷新token失败，清除凭证并重定向到登录页
        authStore.clearCredentials()
        window.location.href = '/login'
        return Promise.reject(refreshError)
      }
    }
    
    return Promise.reject(error)
  }
)

// 登录接口
export const login = async (username, password) => {
  return await api.post('/auth/login', { username, password })
}

// 注册接口
export const register = async (userData) => {
  return await api.post('/auth/register', userData)
}

// 退出登录接口
export const logout = async () => {
  return await api.post('/auth/logout')
}

// 获取当前用户信息接口
export const getCurrentUser = async () => {
  return await api.get('/auth/me')
}

export default api