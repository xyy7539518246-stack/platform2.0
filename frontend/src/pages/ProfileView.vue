<template>
  <div class="profile-page">
    <!-- 导航栏 -->
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo">健身平台</div>
        <div class="nav-links">
          <router-link to="/" :class="{ active: $route.path === '/' }">首页</router-link>
          <router-link to="/fitness/list" :class="{ active: $route.path.startsWith('/fitness') }">健身计划</router-link>
          <router-link to="/profile" class="active">个人中心</router-link>
          <a @click.prevent="goToResetPassword">修改密码</a>
          <a @click.prevent="logout">退出登录</a>
        </div>
      </div>
    </nav>

    <!-- 个人中心主内容 -->
    <div class="profile-container">
      <!-- 左侧信息卡片 -->
      <div class="profile-card">
        <div class="avatar">
          <span>{{ username.charAt(0) }}</span>
        </div>
        <h3>{{ username }}</h3>
        <p class="role-tag">{{ role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
        <button class="edit-btn" @click="goToEdit">编辑个人信息</button>
      </div>

      <!-- 右侧详情信息 -->
      <div class="profile-detail">
        <div class="detail-section">
          <h4>基础信息</h4>
          <div class="info-list">
            <div class="info-item">
              <span class="label">用户名：</span>
              <span class="value">{{ userInfo.username || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">手机号：</span>
              <span class="value">{{ userInfo.phone || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱：</span>
              <span class="value">{{ userInfo.email || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">性别：</span>
              <span class="value">{{ getGenderText(userInfo.gender) }}</span>
            </div>
            <div class="info-item">
              <span class="label">生日：</span>
              <span class="value">{{ userInfo.birthday || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">年龄：</span>
              <span class="value">{{ userInfo.age || '未填写' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>身体数据</h4>
          <div class="info-list">
            <div class="info-item">
              <span class="label">身高：</span>
              <span class="value">{{ userInfo.height ? userInfo.height + ' cm' : '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">体重：</span>
              <span class="value">{{ userInfo.weight ? userInfo.weight + ' kg' : '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">BMI：</span>
              <span class="value">{{ calculateBMI() || '未计算' }}</span>
            </div>
            <div class="info-item">
              <span class="label">健身目标：</span>
              <span class="value">{{ getFitnessGoalText(userInfo.fitnessGoal) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>账号信息</h4>
          <div class="info-list">
            <div class="info-item">
              <span class="label">用户ID：</span>
              <span class="value">{{ userInfo.id || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="label">注册时间：</span>
              <span class="value">{{ userInfo.createTime || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="label">最后登录：</span>
              <span class="value">{{ userInfo.lastLoginTime || '未知' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const username = ref('')
const role = ref('')
const userInfo = ref({}) // 存储用户完整信息

// 页面挂载时加载用户信息
onMounted(async () => {
  // 1. 先获取本地存储的用户信息
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const userId = localStorage.getItem('userId')
  username.value = localStorage.getItem('username') || ''
  role.value = localStorage.getItem('role') || ''

  // 2. 未登录则跳登录页
  if (!token || !userId) {
    alert('请先登录')
    router.push('/login')
    return
  }

  // 3. 调用后端接口获取完整用户信息
  loading.value = true
  try {
    const res = await axios.get(`/user/info/${userId}`)
    userInfo.value = res.data
  } catch (error) {
    alert(`获取用户信息失败：${error.response?.data?.msg || '网络错误'}`)
    // 登录过期，清空本地存储
    localStorage.removeItem('token')
    sessionStorage.removeItem('token')
    router.push('/login')
  } finally {
    loading.value = false
  }
})

// 退出登录
const logout = () => {
  if (confirm('确定要退出登录吗？')) {
    // 调用后端登出接口（可选）
    axios.post('/user/logout').catch(() => {})
    
    // 清空本地存储
    localStorage.clear()
    sessionStorage.clear()
    alert('退出登录成功')
    router.push('/login')
  }
}

// 跳转到修改密码页面
const goToResetPassword = () => {
  router.push('/user/reset-password')
}

// 跳转到编辑页
const goToEdit = () => {
  router.push('/user/update')
}

// 性别文字转换（后端枚举转中文）
const getGenderText = (gender) => {
  if (!gender) return '未填写'
  const genderMap = {
    MALE: '男',
    FEMALE: '女',
    OTHER: '其他'
  }
  return genderMap[gender] || '未填写'
}

// 健身目标文字转换
const getFitnessGoalText = (goal) => {
  if (!goal) return '未填写'
  const goalMap = {
    FAT_LOSS: '减脂',
    MUSCLE_GAIN: '增肌',
    MAINTENANCE: '维持体型',
    IMPROVE_STRENGTH: '提升力量'
  }
  return goalMap[goal] || '未填写'
}

// 计算BMI
const calculateBMI = () => {
  if (!userInfo.value.height || !userInfo.value.weight) return ''
  const heightM = userInfo.value.height / 100
  const bmi = (userInfo.value.weight / (heightM * heightM)).toFixed(2)
  
  // BMI范围提示
  let bmiDesc = ''
  if (bmi < 18.5) bmiDesc = '（偏瘦）'
  else if (bmi < 24) bmiDesc = '（正常）'
  else if (bmi < 28) bmiDesc = '（超重）'
  else bmiDesc = '（肥胖）'
  
  return `${bmi} ${bmiDesc}`
}
</script>

<style scoped>
/* 导航栏样式 */
.navbar {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1rem 0;
  margin-bottom: 2rem;
}
.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
}
.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: #646cff;
}
.nav-links a {
  margin-left: 2rem;
  text-decoration: none;
  color: #333;
  font-weight: 500;
}
.nav-links a.active {
  color: #646cff;
  border-bottom: 2px solid #646cff;
}
.nav-links a:hover {
  color: #535bf2;
}

/* 个人中心主容器 */
.profile-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 2rem;
}

/* 左侧信息卡片 */
.profile-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 2rem;
  text-align: center;
}
.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1rem;
}
.profile-card h3 {
  font-size: 1.2rem;
  color: #222;
  margin-bottom: 0.5rem;
}
.role-tag {
  display: inline-block;
  padding: 0.2rem 0.8rem;
  background: #f0f2ff;
  color: #646cff;
  border-radius: 20px;
  font-size: 0.8rem;
  margin-bottom: 1.5rem;
}
.edit-btn {
  width: 100%;
  padding: 0.8rem;
  background: #646cff;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  cursor: pointer;
  transition: background 0.2s;
}
.edit-btn:hover {
  background: #535bf2;
}

/* 右侧详情信息 */
.profile-detail {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 2rem;
}
.detail-section {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #f5f5f5;
}
.detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}
.detail-section h4 {
  font-size: 1.1rem;
  color: #222;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
}
.detail-section h4::before {
  content: '';
  width: 4px;
  height: 18px;
  background: #646cff;
  margin-right: 0.8rem;
  border-radius: 2px;
}

/* 信息列表 */
.info-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}
.info-item {
  display: flex;
  margin-bottom: 0.5rem;
}
.label {
  color: #666;
  min-width: 80px;
  font-weight: 500;
}
.value {
  color: #222;
}

/* 响应式适配 */
@media (max-width: 900px) {
  .profile-container {
    grid-template-columns: 1fr;
  }
  .info-list {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 500px) {
  .nav-container {
    padding: 0 1rem;
  }
  .nav-links a {
    margin-left: 1rem;
    font-size: 0.9rem;
  }
  .profile-container {
    padding: 0 1rem;
  }
  .profile-card, .profile-detail {
    padding: 1.5rem;
  }
}
</style>