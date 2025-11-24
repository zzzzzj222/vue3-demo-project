<template>
  <div class="home-container">
    <header class="header">
      <div class="logo">系统名称</div>
      <nav class="nav">
        <span class="user-info">欢迎, {{ authStore.username }}</span>
        <button @click="handleLogout" class="logout-btn">退出登录</button>
      </nav>
    </header>
    <main class="main-content">
      <div class="welcome-section">
        <h1>欢迎回来，{{ authStore.username }}！</h1>
        <p>这是您的首页内容区域。</p>
      </div>
      <div class="info-card">
        <h3>Token信息</h3>
        <p>Token有效期: {{ tokenExpiry }}</p>
        <p v-if="remainingTime">剩余有效时间: {{ remainingTime }}</p>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getCurrentUser } from '../api/auth'

const router = useRouter()
const authStore = useAuthStore()
const userInfo = ref(null)
const remainingTime = ref('')
let countdownTimer = null

// 计算token过期时间
const tokenExpiry = computed(() => {
  if (!authStore.token) return '无'
  // 这里假设token是JWT格式，从token中提取过期时间
  try {
    const tokenData = JSON.parse(atob(authStore.token.split('.')[1]))
    if (tokenData.exp) {
      return new Date(tokenData.exp * 1000).toLocaleString()
    }
  } catch (e) {
    console.error('解析token失败:', e)
  }
  return '未知'
})

// 计算剩余时间
const updateRemainingTime = () => {
  if (!authStore.token) {
    remainingTime.value = ''
    return
  }
  
  try {
    const tokenData = JSON.parse(atob(authStore.token.split('.')[1]))
    if (tokenData.exp) {
      const now = Math.floor(Date.now() / 1000)
      const remaining = tokenData.exp - now
      
      if (remaining <= 0) {
        remainingTime.value = '已过期'
        return
      }
      
      const minutes = Math.floor(remaining / 60)
      const seconds = remaining % 60
      remainingTime.value = `${minutes}分${seconds}秒`
    }
  } catch (e) {
    console.error('计算剩余时间失败:', e)
  }
}

const fetchUserInfo = async () => {
  try {
    const response = await getCurrentUser()
    userInfo.value = response.data
  } catch (error) {
    console.error('获取用户信息失败:', error)
    // 如果获取失败，可能是token已失效，重定向到登录页
    handleLogout()
  }
}

const handleLogout = async () => {
  try {
    // 调用后端退出登录接口
    await logout()
  } catch (error) {
    console.error('退出登录失败:', error)
  } finally {
    // 无论后端调用是否成功，清除前端存储的凭证
    authStore.clearCredentials()
    router.push('/login')
  }
}

// 引入logout方法
import { logout } from '../api/auth'

onMounted(() => {
  // 检查是否已登录
  if (!authStore.token) {
    router.push('/login')
    return
  }
  
  fetchUserInfo()
  
  // 开始倒计时更新
  updateRemainingTime()
  countdownTimer = setInterval(updateRemainingTime, 1000)
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #4CAF50;
  color: white;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
}

.nav {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-info {
  font-weight: 500;
}

.logout-btn {
  background-color: #f44336;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.logout-btn:hover {
  background-color: #d32f2f;
}

.main-content {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
}

.welcome-section {
  margin-bottom: 2rem;
}

.welcome-section h1 {
  color: #333;
  margin-bottom: 1rem;
}

.info-card {
  background-color: #f5f5f5;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.info-card h3 {
  color: #333;
  margin-bottom: 1rem;
}

.info-card p {
  margin-bottom: 0.5rem;
  color: #666;
}
</style>