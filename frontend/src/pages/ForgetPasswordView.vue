<template>
  <div class="reset-password">
    <h2>健身平台 - 找回密码</h2>
    <form @submit.prevent="handleResetPassword">
      <!-- 手机号/用户名 -->
      <div class="form-item">
        <label>账号 <span class="required">*</span></label>
        <input
            v-model="form.account"
            type="text"
            placeholder="请输入注册的手机号/用户名"
            :class="{ 'error-input': hasError && !form.account }"
            @blur="validateAccount"
        />
        <span class="error-tip" v-if="hasError && !form.account">请输入账号</span>
      </div>

      <!-- 验证码 -->
      <div class="form-item">
        <label>验证码 <span class="required">*</span></label>
        <div class="code-input-wrapper">
          <input
              v-model="form.verificationCode"
              type="text"
              placeholder="请输入 6 位验证码"
              maxlength="6"
              :class="{ 'error-input': hasError && !form.verificationCode }"
          />
          <button
              type="button"
              class="send-code-btn"
              :disabled="countdown > 0"
              @click="handleSendCode"
          >
            {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
          </button>
        </div>
        <span class="error-tip" v-if="hasError && !form.verificationCode">请输入验证码</span>
      </div>

      <!-- 新密码 -->
      <div class="form-item">
        <label>新密码 <span class="required">*</span></label>
        <input
            v-model="form.newPassword"
            type="password"
            placeholder="请输入新密码（至少 6 位，包含字母和数字）"
            :class="{ 'error-input': hasError && !validateNewPwd() }"
        />
        <span class="error-tip" v-if="hasError && !form.newPassword">请输入新密码</span>
        <span class="error-tip" v-if="hasError && form.newPassword && form.newPassword.length < 6">新密码至少 6 个字符</span>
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

      <!-- 找回按钮 -->
      <button type="submit" :disabled="loading" class="reset-btn">
        {{ loading ? '找回中...' : '找回密码' }}
      </button>
    </form>

    <!-- 返回登录链接 -->
    <div class="login-link">
      <router-link to="/login">返回登录</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onUnmounted ,onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const hasError = ref(false)
const countdown = ref(0)
const isLoggedIn = ref(false)
let countdownTimer = null


// 表单数据
const form = reactive({
  account: '',
  verificationCode: '',
  newPassword: '',
  confirmPassword: ''
})

// 检查登录状态
onMounted(() => {
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const userId = localStorage.getItem('userId') || sessionStorage.getItem('userId')
  
  if (token && userId) {
    isLoggedIn.value = true
    // 已登录状态，自动填充账号为当前用户
    form.account = localStorage.getItem('username') || ''
    ElMessage.info('已登录状态，可以直接找回密码')
  } else {
    isLoggedIn.value = false
    ElMessage.warning('未登录状态，找回密码后需要重新登录')
  }
})// 验证账号
const validateAccount = () => {
  if (!form.account || form.account.trim() === '') {
    hasError.value = true
    return false
  }
  hasError.value = false
  return true
}

// 分字段验证
const validateNewPwd = () => {
  if (!form.newPassword || form.newPassword.length < 6) return false
  const hasLetter = /[a-zA-Z]/.test(form.newPassword)
  const hasDigit = /\d/.test(form.newPassword)
  return hasLetter && hasDigit
}
const validateConfirmPwd = () => form.newPassword === form.confirmPassword

// 整体表单验证
const validateForm = () => {
  hasError.value = true

  if (!form.account) return false
  if (!form.verificationCode) return false
  if (!validateNewPwd()) return false
  if (!validateConfirmPwd()) return false

  return true
}

// 发送验证码
const handleSendCode = async () => {
  if (!validateAccount()) {
    ElMessage.error('请先输入正确的账号')
    return
  }

  try {
    await request.post('/user/send-code', {
      account: form.account,
      type: 'FORGOT_PASSWORD'
    })

    ElMessage.success('验证码已发送，请注意查收短信')

    // 开始倒计时
    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '发送验证码失败')
  }
}

// 找回密码处理
const handleResetPassword = async () => {
  if (!validateForm()) return

  loading.value = true

  try {
    await request.post('/user/forgot-password', {
      account: form.account,
      verificationCode: form.verificationCode,
      newPassword: form.newPassword,
      confirmPassword: form.confirmPassword
    })

    ElMessage.success('密码找回成功！')
    
    // 如果未登录，跳转到登录页
    if (!isLoggedIn.value) {
      ElMessage.success('请重新登录')
      router.push('/login')
    } else {
      // 已登录，跳转到个人中心
      ElMessage.success('密码已更新，请牢记新密码')
      router.push('/profile')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '找回密码失败')
  } finally {
    loading.value = false
  }
}


// 组件销毁时清理定时器
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
/* 与登录页完全一致的容器样式 */
.reset-password {
  max-width: 420px;
  margin: 3rem auto;
  padding: 2.5rem;
  border: 1px solid #eee;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  background: #fff;
}

.reset-password h2 {
  text-align: center;
  margin-bottom: 2rem;
  color: #222;
  font-size: 1.8rem;
  font-weight: 600;
}

.form-item {
  margin-bottom: 1.5rem;
}

label {
  display: block;
  margin-bottom: 0.6rem;
  color: #333;
  font-weight: 500;
  font-size: 14px;
}

.required {
  color: #e74c3c;
  font-size: 12px;
  margin-left: 2px;
}

input {
  width: 100%;
  padding: 0.85rem 1rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.2s ease;
  box-sizing: border-box;
}

input:focus {
  outline: none;
  border-color: #646cff;
  box-shadow: 0 0 0 3px rgba(100, 108, 255, 0.1);
}

input::placeholder {
  color: #aaa;
}

.error-input {
  border-color: #e74c3c !important;
  background-color: #fef5f5;
}

.error-input:focus {
  box-shadow: 0 0 0 3px rgba(231, 76, 60, 0.1) !important;
}

.error-tip {
  color: #e74c3c;
  font-size: 12px;
  margin-top: 0.5rem;
  display: block;
  line-height: 1.4;
}

/* 验证码输入框与按钮布局 */
.code-input-wrapper {
  display: flex;
  gap: 10px;
}

.code-input-wrapper input {
  flex: 1;
}

.send-code-btn {
  padding: 0.85rem 1.2rem;
  background: #fff;
  border: 1px solid #646cff;
  color: #646cff;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.send-code-btn:hover:not(:disabled) {
  background: #f0f0ff;
  color: #535bf2;
  border-color: #535bf2;
}

.send-code-btn:disabled {
  background: #e0e0e0;
  border-color: #ccc;
  color: #999;
  cursor: not-allowed;
}

/* 找回密码按钮样式（与登录按钮一致） */
.reset-btn {
  width: 100%;
  padding: 0.95rem;
  background: linear-gradient(135deg, #646cff 0%, #535bf2 100%);
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(100, 108, 255, 0.2);
}

.reset-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  box-shadow: none;
  opacity: 0.7;
}

.reset-btn:not(:disabled):hover {
  background: linear-gradient(135deg, #535bf2 0%, #454ae6 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.3);
}

.reset-btn:not(:disabled):active {
  transform: translateY(0);
}

/* 返回登录链接样式（与注册链接一致） */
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
  transition: color 0.2s;
}

.login-link a:hover {
  color: #535bf2;
  text-decoration: underline;
}

/* 响应式优化（与登录页一致） */
@media (max-width: 480px) {
  .reset-password {
    margin: 2rem 1rem;
    padding: 2rem 1.5rem;
  }
  
  .reset-password h2 {
    font-size: 1.5rem;
  }
  
  .code-input-wrapper {
    flex-direction: column;
  }
}
</style>