<template>
  <div class="admin-dashboard">
    <!-- 管理员导航栏 -->
    <nav class="admin-navbar">
      <div class="nav-container">
        <div class="logo">健身平台 - 管理控制台</div>
        <div class="nav-links">
          <router-link to="/admin/dashboard">控制台首页</router-link>
          <router-link to="/admin/users">用户管理</router-link>
          <router-link to="/admin/fitness-plans">计划管理</router-link>
          <router-link to="/admin/users">用户首页</router-link>
          <a @click.prevent="handleLogout" class="logout-btn">退出登录</a>
        </div>
      </div>
    </nav>

    <!-- 欢迎区 -->
    <header class="admin-hero">
      <div class="hero-content">
        <h1>欢迎回来，{{ username }}</h1>
        <p>管理员控制台</p>
      </div>
    </header>

    <!-- 功能卡片区域 -->
    <section class="dashboard-content">
      <div class="stats-grid">
        <div class="stat-card" @click="navigateTo('/admin/users')">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <h3>用户管理</h3>
            <p>管理系统所有用户</p>
          </div>
        </div>

        <div class="stat-card" @click="navigateTo('/admin/fitness-plans')">
          <div class="stat-icon">📋</div>
          <div class="stat-info">
            <h3>计划管理</h3>
            <p>查看健身计划</p>
          </div>
        </div>

        <div class="stat-card" @click="navigateTo('/admin/diet-plans')">
          <div class="stat-icon">🍽️</div>
          <div class="stat-info">
            <h3>饮食计划</h3>
            <p>管理饮食方案</p>
          </div>
        </div>

        <div class="stat-card" @click="navigateTo('/admin/exercise-actions')">
          <div class="stat-icon">🏋️</div>
          <div class="stat-info">
            <h3>动作管理</h3>
            <p>管理训练动作</p>
          </div>
        </div>
      </div>

      <!-- 快捷操作区 -->
      <div class="quick-actions">
        <h2>快捷操作</h2>
        <div class="action-buttons">
          <button class="action-btn" @click="navigateTo('/admin/users')">
            查看用户列表
          </button>
          <button class="action-btn" @click="navigateTo('/admin/fitness-plans')">
            查看健身计划
          </button>
          <button class="action-btn primary" @click="navigateTo('/admin/add-admin')">
            添加管理员
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const username = ref('')

onMounted(() => {
  // 从存储中获取用户名
  const storedUsername = localStorage.getItem('username') || sessionStorage.getItem('username')
  username.value = storedUsername || '管理员'

  // 验证管理员权限
  // const role = localStorage.getItem('role') || sessionStorage.getItem('role')
  // if (role !== 'ADMIN') {
  //   ElMessage.error('无权访问管理控制台')
  //   router.push('/')
  // }
})

const navigateTo = (path) => {
  router.push(path)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 清除登录信息
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('expirationTime')

    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userId')
    sessionStorage.removeItem('username')
    sessionStorage.removeItem('role')
    sessionStorage.removeItem('expirationTime')

    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}
</script>

<style scoped>
.admin-dashboard {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 管理员导航栏 */
.admin-navbar {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 1rem 0;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: #fff;
}

.nav-links a {
  margin-left: 2rem;
  text-decoration: none;
  color: #fff;
  font-weight: 500;
  transition: all 0.3s ease;
  cursor: pointer;
}

.nav-links a:hover {
  opacity: 0.8;
  text-decoration: underline;
}

.logout-btn {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.5rem 1.5rem;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

/* 欢迎区 */
.admin-hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 3rem 2rem;
  text-align: center;
}

.admin-hero h1 {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.admin-hero p {
  font-size: 1.2rem;
  opacity: 0.9;
}

/* 内容区域 */
.dashboard-content {
  max-width: 1400px;
  margin: 2rem auto;
  padding: 0 2rem;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
  margin-bottom: 3rem;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  display: flex;
  align-items: center;
  gap: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
}

.stat-icon {
  font-size: 3rem;
}

.stat-info h3 {
  font-size: 1.3rem;
  color: #1e3a8a;
  margin-bottom: 0.5rem;
}

.stat-info p {
  color: #64748b;
  font-size: 0.95rem;
}

/* 快捷操作区 */
.quick-actions {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.quick-actions h2 {
  font-size: 1.5rem;
  color: #1e293b;
  margin-bottom: 1.5rem;
}

.action-buttons {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.action-btn {
  padding: 0.8rem 2rem;
  background: #f1f5f9;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  color: #475569;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: #e2e8f0;
  border-color: #cbd5e1;
  transform: translateY(-2px);
}

.action-btn.primary {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  border: none;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

/* 响应式优化 */
@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }

  .nav-links a {
    margin: 0.5rem;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-btn {
    width: 100%;
  }
}
</style>
