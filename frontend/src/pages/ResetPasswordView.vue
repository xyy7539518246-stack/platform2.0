<template>
  <div class="reset-password">
    <h2>健身平台 - 重置密码</h2>
    <form @submit.prevent="handleResetPassword">
      <!-- 手机号/用户名（验证身份） -->
      <div class="form-item">
        <label>账号 <span class="required">*</span></label>
        <input 
          v-model="form.account" 
          type="text" 
          placeholder="请输入注册的手机号/用户名" 
          :class="{ 'error-input': hasError && !form.account }"
        />
        <span class="error-tip" v-if="hasError && !form.account">请输入账号</span>
      </div>

      <!-- 旧密码验证 -->
      <div class="form-item">
        <label>旧密码 <span class="required">*</span></label>
        <input 
          v-model="form.oldPassword" 
          type="password" 
          placeholder="请输入原密码" 
          :class="{ 'error-input': hasError && !validateOldPwd() }"
        />
        <span class="error-tip" v-if="hasError && !form.oldPassword">请输入原密码</span>
        <span class="error-tip" v-if="hasError && form.oldPassword && form.oldPassword.length < 6">密码至少6个字符</span>
      </div>

      <!-- 新密码 -->
      <div class="form-item">
        <label>新密码 <span class="required">*</span></label>
        <input 
          v-model="form.newPassword" 
          type="password" 
          placeholder="请输入新密码（至少6位）" 
          :class="{ 'error-input': hasError && !validateNewPwd() }"
        />
        <span class="error-tip" v-if="hasError && !form.newPassword">请输入新密码</span>
        <span class="error-tip" v-if="hasError && form.newPassword && form.newPassword.length < 6">新密码至少6个字符</span>
      </div>

      <!-- 确认新密码 -->
      <div class="form-item">
        <label>确认新密码 <span class="required">*</span></label>
        <input 
          v-model="form.confirmPassword" 
          type="password" 
          placeholder="请再次输入新密码" 
          :class="{ 'error-input': hasError && !validateConfirmPwd() }"
        />
        <span class="error-tip" v-if="hasError && !validateConfirmPwd()">两次输入的新密码不一致</span>
      </div>

     <!-- 重置按钮 -->
      <button type="submit" :disabled="loading" class="reset-btn">
        {{ loading ? '重置中...' : '重置密码' }}
      </button>
    </form>

    <!-- 忘记密码链接 -->
    <div class="login-link">
      忘记密码？<router-link to="/forget-password">找回密码</router-link>
    </div>
  </div>
</template>

<script setup>import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const hasError = ref(false)
const isLoggedIn = ref(false)

// 表单数据（对接后端reset-password接口）
const form = ref({
  account: '',       // 手机号/用户名（验证身份）
  oldPassword: '',   // 旧密码
  newPassword: '',   // 新密码
  confirmPassword: ''// 确认新密码
})

// 检查登录状态
onMounted(() => {
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const userId = localStorage.getItem('userId') || sessionStorage.getItem('userId')
  
  if (token && userId) {
    isLoggedIn.value = true
    // 已登录状态，自动填充账号为当前用户
    form.value.account = localStorage.getItem('username') || ''
  } else {
    isLoggedIn.value = false
    // 未登录状态，提示用户
    ElMessage.warning('请先登录或输入账号找回密码')
  }
})

// 分字段验证
const validateOldPwd = () => form.value.oldPassword.length >= 6
const validateNewPwd = () => form.value.newPassword.length >= 6
const validateConfirmPwd = () => form.value.newPassword === form.value.confirmPassword

// 整体表单验证
const validateForm = () => {
  hasError.value = true
  const validations = [
    !!form.value.account,    // 账号必填
    validateOldPwd(),        // 旧密码格式
    validateNewPwd(),        // 新密码格式
    validateConfirmPwd()     // 两次密码一致
  ]
  return validations.every(Boolean)
}

// 重置密码处理（对接后端接口）
const handleResetPassword = async () => {
  if (!validateForm()) return

  loading.value = true

  try {
    const response = await request.post('/user/reset-password', {
      account: form.value.account,
      oldPassword: form.value.oldPassword,
      newPassword: form.value.newPassword,
      confirmPassword: form.value.confirmPassword
    })

    console.log('重置密码响应:', response)

    if (response.code === 200 && response.data === true) {
      ElMessage.success('密码重置成功！')

      localStorage.removeItem('token')
      sessionStorage.removeItem('token')
      localStorage.removeItem('userId')
      sessionStorage.removeItem('userId')
      localStorage.removeItem('username')
      sessionStorage.removeItem('username')
      localStorage.removeItem('role')
      sessionStorage.removeItem('role')

      setTimeout(() => {
        router.push('/login')
      }, 500)
    } else {
      throw new Error(response.message || '重置失败')
    }
  } catch (error) {
    console.error('重置密码失败:', error)
    const errorMsg = error.response?.data?.message || error.response?.data?.msg || error.message || '重置失败'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 复用登录/注册页的样式风格，保证视觉统一 */
.reset-password { 
  max-width: 420px; 
  margin: 3rem auto; 
  padding: 2.5rem; 
  border: 1px solid #eee; 
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.reset-password h2 {
  text-align: center;
  margin-bottom: 2rem;
  color: #222;
  font-size: 1.8rem;
}

.form-item {
  margin-bottom: 1.5rem;
}

label {
  display: block;
  margin-bottom: 0.6rem;
  color: #555;
  font-weight: 500;
}

.required {
  color: #e74c3c;
  font-size: 12px;
}

input {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: border 0.2s;
}

input:focus {
  outline: none;
  border-color: #646cff;
  box-shadow: 0 0 0 2px rgba(100, 108, 255, 0.1);
}

.error-input {
  border-color: #e74c3c;
}

.error-tip {
  color: #e74c3c;
  font-size: 12px;
  margin-top: 0.4rem;
  display: block;
}

.reset-btn {
  width: 100%;
  padding: 0.9rem;
  background: #646cff;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.reset-btn:disabled {
  background: #999;
  cursor: not-allowed;
}

.reset-btn:not(:disabled):hover {
  background: #535bf2;
}

.login-link {
  text-align: center;
  margin-top: 2rem;
  color: #666;
  font-size: 14px;
}

.login-link a {
  color: #646cff;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>