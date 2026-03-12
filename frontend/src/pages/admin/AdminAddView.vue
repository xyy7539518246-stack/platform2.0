<template>
  <div class="add-admin-page">
    <!-- 管理员导航栏 -->
    <nav class="admin-navbar">
      <div class="nav-container">
        <div class="logo">健身平台 - 管理控制台</div>
        <div class="nav-links">
          <router-link to="/admin/dashboard">控制台首页</router-link>
          <router-link to="/admin/users">用户管理</router-link>
          <router-link to="/admin/fitness-plans">计划管理</router-link>
          <router-link to="/">用户首页</router-link>
          <a @click.prevent="handleLogout" class="logout-btn">退出登录</a>
        </div>
      </div>
    </nav>

    <!-- 主要内容区 -->
    <div class="main-content">
      <div class="form-container">
        <div class="form-header">
          <h1>👨‍💼 添加管理员</h1>
          <p>填写以下信息以添加新的管理员账号</p>
        </div>

        <el-form
          ref="formRef"
          :model="formData"
          :rules="formRules"
          label-width="120px"
          size="large"
        >
          <!-- 基本信息 -->
          <el-divider content-position="left">📝 基本信息</el-divider>
          
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="formData.username"
              placeholder="请输入用户名（3-20 位）"
              clearable
              maxlength="20"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="formData.password"
              type="password"
              placeholder="请输入密码（6-20 位）"
              show-password
              clearable
              maxlength="20"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="formData.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              show-password
              clearable
              maxlength="20"
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="formData.phone"
              placeholder="请输入 11 位手机号"
              clearable
              maxlength="11"
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="formData.email"
              placeholder="请输入邮箱地址（可选）"
              clearable
            />
          </el-form-item>

          <!-- 身体信息 -->
          <el-divider content-position="left">💪 身体信息</el-divider>

          <el-form-item label="年龄" prop="age">
            <el-input-number
              v-model="formData.age"
              :min="0"
              :max="120"
              placeholder="请输入年龄"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="生日" prop="birthday">
            <el-date-picker
              v-model="formData.birthday"
              type="date"
              placeholder="选择生日"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              :disabled-date="disabledDate"
            />
          </el-form-item>

          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="formData.gender">
              <el-radio label="MALE">男</el-radio>
              <el-radio label="FEMALE">女</el-radio>
              <el-radio label="UNKNOWN">未知</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="身高 (m)" prop="height">
            <el-input-number
              v-model="formData.height"
              :min="0.1"
              :max="3.0"
              :precision="2"
              :step="0.01"
              placeholder="请输入身高（米）"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="体重 (kg)" prop="weight">
            <el-input-number
              v-model="formData.weight"
              :min="1.0"
              :max="500.0"
              :precision="1"
              :step="0.1"
              placeholder="请输入体重（公斤）"
              style="width: 100%"
            />
          </el-form-item>

          <!-- 健身信息 -->
          <el-divider content-position="left">🏋️ 健身信息</el-divider>

          <el-form-item label="健身等级" prop="grade">
            <el-select v-model="formData.grade" placeholder="请选择健身等级" style="width: 100%">
              <el-option label="初学者 (BEGINNER)" value="BEGINNER" />
              <el-option label="中级 (INTERMEDIATE)" value="INTERMEDIATE" />
              <el-option label="高级 (ADVANCED)" value="ADVANCED" />
              <el-option label="专家级 (EXPERT)" value="EXPERT" />
            </el-select>
          </el-form-item>

          <el-form-item label="健身目标" prop="fitnessGoal">
            <el-input
              v-model="formData.fitnessGoal"
              type="textarea"
              :rows="3"
              placeholder="请输入健身目标（默认为'管理平台'）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <!-- 提交按钮 -->
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="loading" size="large">
              {{ loading ? '添加中...' : '确认添加' }}
            </el-button>
            <el-button @click="handleReset" size="large">重置表单</el-button>
            <el-button @click="handleBack" size="large">返回控制台</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive ,watch} from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request' // 导入的是request，不是axios

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
  age: 18,
  birthday: null,
  gender: 'MALE',
  height: 1.75,
  weight: 65.0,
  grade: 'BEGINNER',
  fitnessGoal: '管理平台'
})

// 自动计算年龄
const calculateAge = (birthday) => {
  if (!birthday) return 18
  const birthDate = new Date(birthday)
  const today = new Date()
  
  let age = today.getFullYear() - birthDate.getFullYear()
  const monthDiff = today.getMonth() - birthDate.getMonth()
  
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
    age--
  }
  return age
}

// 监听生日变化
watch(() => formData.birthday, (newVal) => {
  if (newVal) {
    formData.age = calculateAge(newVal)
  }
})

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度必须在 3-20 位之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度必须在 6-20 位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value && value !== formData.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' },
    { required: false }
  ],
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' },
    { type: 'number', min: 0, max: 120, message: '年龄必须在 0-120 岁之间', trigger: 'blur' }
  ],
  birthday: [
    { type: 'date', message: '请选择生日', trigger: 'change' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  height: [
    { required: true, message: '请输入身高', trigger: 'blur' },
    { type: 'number', min: 0.1, max: 3.0, message: '身高必须在 0.1-3.0 米之间', trigger: 'blur' }
  ],
  weight: [
    { required: true, message: '请输入体重', trigger: 'blur' },
    { type: 'number', min: 1.0, max: 500.0, message: '体重必须在 1.0-500.0 公斤之间', trigger: 'blur' }
  ],
  grade: [
    { required: true, message: '请选择健身等级', trigger: 'change' }
  ]
}

// 禁用未来日期
const disabledDate = (time) => {
  return time && time.getTime() > Date.now()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    // 表单校验
    const valid = await formRef.value.validate()
    if (!valid) {
      ElMessage.warning('请填写完整的表单信息')
      return
    }

    loading.value = true

    // 读取正确的Token存储位置（sessionStorage优先）

    // 🔥 核心修复：用request（导入的实例），不是axios
    const res = await request.post('/admin/add', formData)
    console.log('响应结果:', res)

    if (res.code === 200) {
      await ElMessageBox.alert(
        `管理员 ${formData.username} 添加成功！`,
        '添加成功',
        { confirmButtonText: '确定', type: 'success' }
      )
      handleReset()
      const choice = await ElMessageBox.confirm(
        '是否继续添加管理员？',
        '提示',
        { confirmButtonText: '继续添加', cancelButtonText: '返回控制台' }
      )
      if (!choice) router.push('/admin/dashboard')
    } else {
      throw new Error(res.msg || res.message || '添加失败')
    }
  } catch (error) {
    console.error('添加管理员失败:', error)
    // 兼容不同的错误信息字段
    ElMessage.error(error.response?.data?.msg || error.response?.data?.message || error.message || '添加失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 重置表单
const handleReset = () => {
  if (formRef.value) formRef.value.resetFields()
  formData.age = 18
  formData.height = 1.75
  formData.weight = 65.0
  formData.gender = 'MALE'
  formData.grade = 'BEGINNER'
  formData.fitnessGoal = '管理平台'
  ElMessage.success('表单已重置')
}

// 返回控制台
const handleBack = () => {
  router.push('/admin/dashboard')
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 清除所有存储
    const clearStorage = (storage) => {
      storage.removeItem('token')
      storage.removeItem('userId')
      storage.removeItem('username')
      storage.removeItem('role')
      storage.removeItem('expirationTime')
    }
    clearStorage(localStorage)
    clearStorage(sessionStorage)

    ElMessage.success('已安全退出登录')
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}
</script>

<style scoped>
.add-admin-page {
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

/* 主内容区 */
.main-content {
  max-width: 1000px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.form-container {
  background: #fff;
  border-radius: 12px;
  padding: 2.5rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.form-header {
  margin-bottom: 2rem;
  text-align: center;
}

.form-header h1 {
  font-size: 2rem;
  color: #1e3a8a;
  margin-bottom: 0.5rem;
}

.form-header p {
  color: #64748b;
  font-size: 1rem;
}

/* 分割线样式 */
.el-divider {
  margin: 2rem 0;
  background-color: #e2e8f0;
}

.el-divider__text {
  color: #1e3a8a;
  font-weight: 600;
}

/* 按钮组 */
.el-form-item:last-child {
  margin-top: 2rem;
  display: flex;
  gap: 1rem;
  justify-content: center;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }

  .nav-links a {
    margin: 0.5rem;
  }

  .main-content {
    padding: 0 1rem;
  }

  .form-container {
    padding: 1.5rem;
  }

  .form-header h1 {
    font-size: 1.5rem;
  }

  .el-form-item {
    margin-bottom: 1.5rem;
  }
}
</style>