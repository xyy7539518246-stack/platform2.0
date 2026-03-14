<template>
  <div class="profile-page">
    <!-- 导航栏 -->
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo">跃健定制</div>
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
              <span class="value">{{ userInfo.height ? userInfo.height + ' m' : '未填写' }}</span>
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
              <span class="label">用户 ID：</span>
              <span class="value">{{ userInfo.userId || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="label">注册时间：</span>
              <span class="value">{{ formatTime(userInfo.registerTime) || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="label">最后登录：</span>
              <span class="value">{{ formatTime(userInfo.loginTime) || '未知' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showEditDialog" class="dialog-overlay" @click="showEditDialog = false">
      <div class="edit-dialog" @click.stop>
        <div class="dialog-header">
          <h3>编辑个人信息</h3>
          <button class="close-btn" @click="showEditDialog = false">×</button>
        </div>
        
        <div class="dialog-body">
          <form @submit.prevent="handleSubmit" class="edit-form">
            <div class="form-group">
              <label>用户名</label>
              <input v-model="editForm.username" type="text" placeholder="请输入用户名" required />
            </div>

            <div class="form-group">
              <label>手机号</label>
              <input v-model="editForm.phone" type="tel" placeholder="请输入手机号" pattern="[0-9]{11}" />
            </div>

            <div class="form-group">
              <label>邮箱</label>
              <input v-model="editForm.email" type="email" placeholder="请输入邮箱" />
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>性别</label>
                <select v-model="editForm.gender">
                  <option value="">请选择</option>
                  <option value="MALE">男</option>
                  <option value="FEMALE">女</option>
                  <option value="OTHER">其他</option>
                </select>
              </div>

              <div class="form-group">
                <label>年龄</label>
                <input v-model.number="editForm.age" type="number" placeholder="请输入年龄" min="1" max="150" />
              </div>
            </div>

            <div class="form-group">
              <label>生日</label>
              <input v-model="editForm.birthday" type="date" />
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>身高 (m)</label>
                <input v-model.number="editForm.height" type="number" placeholder="请输入身高" min="0.1" max="3.0" />
              </div>

              <div class="form-group">
                <label>体重 (kg)</label>
                <input v-model.number="editForm.weight" type="number" placeholder="请输入体重" min="20" max="300" />
              </div>
            </div>

            <div class="form-group">
              <label>健身目标</label>
              <select v-model="editForm.fitnessGoal">
                <option value="">请选择</option>
                <option value="FAT_LOSS">减脂</option>
                <option value="MUSCLE_GAIN">增肌</option>
                <option value="MAINTENANCE">维持体型</option>
                <option value="IMPROVE_STRENGTH">提升力量</option>
              </select>
            </div>
          </form>
        </div>

        <div class="dialog-footer">
          <button type="button" class="cancel-btn" @click="showEditDialog = false">取消</button>
          <button type="button" class="submit-btn" @click="handleSubmit" :disabled="loading">
            {{ loading ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const username = ref('')
const role = ref('')
const userInfo = ref({}) // 存储用户完整信息
const showEditDialog = ref(false)

const editForm = ref({
  userId: '',
  username: '',
  phone: '',
  email: '',
  gender: '',
  birthday: '',
  age: '',
  height: null,
  weight: null,
  fitnessGoal: ''
})
// 页面挂载时加载用户信息
onMounted(async () => {
  // 1. 先获取本地存储的用户信息（优先 sessionStorage，与登录逻辑保持一致）
  const token = sessionStorage.getItem('token') || localStorage.getItem('token')
  const userId = sessionStorage.getItem('userId') || localStorage.getItem('userId')
  const storedRole = sessionStorage.getItem('role') || localStorage.getItem('role') || ''
  username.value = sessionStorage.getItem('username') || localStorage.getItem('username') || ''
  role.value = storedRole

  console.log('=== Profile 页面加载 ===')
  console.log('token:', token ? token.substring(0, 20) + '...' : '不存在')
  console.log('userId:', userId, '类型:', typeof userId)
  console.log('role:', storedRole)

  // 2. 未登录则跳登录页
  if (!token) {
    console.log('未登录，跳转登录页')
    router.push('/login')
    return
  }

  // 3. 检查 userId 是否为空
  if (!userId) {
    console.error('userId 为空！')
    return
  }

  // 4. 根据角色调用不同的接口
  loading.value = true
  try {
    if (storedRole === 'ADMIN') {
      // 管理员使用 admin 接口
      const url = `/admin/user/${userId}`
      console.log('请求 URL:', url)
      const res = await request.get(url)
      console.log('管理员信息响应:', res)
      console.log('管理员信息响应 data:', res.data)
      userInfo.value = res.data
      console.log('userInfo 设置成功:', userInfo.value)
    } else {
      // 普通用户使用 user 接口
      const url = `/user/info/${userId}`
      console.log('请求 URL:', url)
      const res = await request.get(url)
      console.log('用户信息响应:', res)
      console.log('用户信息响应 data:', res.data)
      userInfo.value = res.data
      console.log('userInfo 设置成功:', userInfo.value)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    if (error.response) {
      console.error('错误状态码:', error.response.status)
      console.error('错误数据:', error.response.data)
    } else if (error.request) {
      console.error('请求已发送但没有收到响应:', error.request)
    } else {
      console.error('请求配置错误:', error.message)
    }
  } finally {
    loading.value = false
  }
})

// 打开编辑弹窗
const openEditDialog = () => {
  editForm.value = {
    userId: sessionStorage.getItem('userId') || localStorage.getItem('userId'),
    username: userInfo.value.username || '',
    phone: userInfo.value.phone || '',
    email: userInfo.value.email || '',
    gender: userInfo.value.gender || '',
    birthday: userInfo.value.birthday || '',
    age: userInfo.value.age || '',
    height: userInfo.value.height || null,
    weight: userInfo.value.weight || null,
    fitnessGoal: userInfo.value.fitnessGoal || ''
  }
  showEditDialog.value = true
}

// 保存编辑
const handleSubmit = async () => {
  loading.value = true
    // 将性别从英文转换为中文
  const genderMap = {
    'MALE': '男',
    'FEMALE': '女',
    'OTHER': '未知',
    'UNKNOWN': '未知',
    '': '未知'
  }
    const submitData = {
    ...editForm.value,
    gender: genderMap[editForm.value.gender] || '未知'
  }
  try {
    await request.put('/user/update', editForm.value)
    ElMessage.success('保存成功')
    showEditDialog.value = false
    
    // 重新加载用户信息
    const userId = sessionStorage.getItem('userId') || localStorage.getItem('userId')
    const storedRole = sessionStorage.getItem('role') || localStorage.getItem('role') || ''
    
    if (storedRole === 'ADMIN') {
      const res = await request.get(`/admin/user/${userId}`)
      userInfo.value = res.data
    } else {
      const res = await request.get(`/user/info/${userId}`)
      userInfo.value = res.data
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '保存失败')
    console.error('保存失败:', error)
  } finally {
    loading.value = false
  }
}

// 退出登录
const logout = () => {
  if (confirm('确定要退出登录吗？')) {
    // 调用后端登出接口（可选）
    request.post('/user/logout').catch(() => {})
    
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
// 跳转到编辑页
const goToEdit = () => {
  openEditDialog()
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

  // 如果是中文，直接返回
  if (goal.includes('增肌') || goal.includes('减脂') || goal.includes('维持') || goal.includes('提升')) {
    return goal
  }

  // 如果是英文枚举，转换为中文
  const goalMap = {
    FAT_LOSS: '减脂',
    MUSCLE_GAIN: '增肌',
    MAINTENANCE: '维持体型',
    IMPROVE_STRENGTH: '提升力量',
    FLEXIBILITY: '提升柔韧性'
  }
  return goalMap[goal] || goal
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 计算BMI
const calculateBMI = () => {
  if (!userInfo.value.height || !userInfo.value.weight) return ''
  const bmi = (userInfo.value.weight / (userInfo.value.height * userInfo.value.height)).toFixed(2)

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

/* 弹窗样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.edit-dialog {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.dialog-header {
  padding: 1.5rem 2rem;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-header h3 {
  margin: 0;
  font-size: 1.3rem;
  color: #222;
}

.close-btn {
  background: none;
  border: none;
  font-size: 2rem;
  color: #999;
  cursor: pointer;
  line-height: 1;
  padding: 0;
  width: 30px;
  height: 30px;
}

.close-btn:hover {
  color: #333;
}

.dialog-body {
  padding: 2rem;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.form-group input,
.form-group select {
  padding: 0.85rem 1rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.2s;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #646cff;
  box-shadow: 0 0 0 3px rgba(100, 108, 255, 0.1);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.dialog-footer {
  padding: 1.5rem 2rem;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 1rem;
}

.cancel-btn,
.submit-btn {
  flex: 1;
  padding: 0.95rem;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.cancel-btn:hover {
  background: #e8e8e8;
}

.submit-btn {
  background: linear-gradient(135deg, #646cff 0%, #535bf2 100%);
  color: white;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.3);
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  opacity: 0.7;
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