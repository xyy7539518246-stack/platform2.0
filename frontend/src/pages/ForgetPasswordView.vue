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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const hasError = ref(false)
const countdown = ref(0)
let countdownTimer = null

// 表单数据
const form = reactive({
  account: '',
  verificationCode: '',
  newPassword: '',
  confirmPassword: ''
})

// 验证账号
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
    await axios.post('/user/send-code', {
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
    await axios.post('/user/forgot-password', {
      account: form.account,
      verificationCode: form.verificationCode,
      newPassword: form.newPassword,
      confirmPassword: form.confirmPassword
    })

    ElMessage.success('密码找回成功！请重新登录')
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '找回密码失败')
  } finally {
    loading.value = false
  }
}

// 组件销毁时清理定时器
import { onUnmounted } from 'vue'
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
/* ... existing code ... */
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
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.send-code-btn:hover:not(:disabled) {
  background: #f0f0ff;
}

.send-code-btn:disabled {
  background: #e0e0e0;
  border-color: #ccc;
  color: #999;
  cursor: not-allowed;
}
</style>
