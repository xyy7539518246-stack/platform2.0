<template>
  <div class="login">
    <h2>健身平台 - 登录</h2>
    <form @submit.prevent="handleLogin">
      <!-- 账号（用户名/手机号） -->
      <div class="form-item">
        <label>账号 <span class="required">*</span></label>
        <input 
          v-model="form.account" 
          type="text" 
          placeholder="用户名/手机号" 
          :class="{ 'error-input': hasError && !form.account }"
        />
        <span class="error-tip" v-if="hasError && !form.account">请输入用户名或手机号</span>
      </div>

      <!-- 密码 -->
      <div class="form-item">
        <label>密码 <span class="required">*</span></label>
        <input 
          v-model="form.password" 
          type="password" 
          placeholder="请输入密码（至少6位）" 
          :class="{ 'error-input': hasError && !validatePassword() }"
        />
        <span class="error-tip" v-if="hasError && !form.password">请输入密码</span>
        <span class="error-tip" v-if="hasError && form.password && form.password.length < 6">密码至少6个字符</span>
      </div>

      <!-- 记住我 + 忘记密码 -->
      <div class="form-actions">
        <label class="remember-checkbox">
          <input v-model="form.remember" type="checkbox" /> 记住我（7天免登录）
        </label>
        <router-link to="/user/reset-password" class="forgot-pwd">忘记密码？</router-link>
      </div>

      <!-- 登录按钮 -->
      <button type="submit" :disabled="loading" class="login-btn">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </form>

    <!-- 注册链接 -->
    <div class="register-link">
      没有账号？<router-link to="/register">立即注册</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/request' // 引入封装的Axios

const router = useRouter()
const loading = ref(false)
const hasError = ref(false)

// 表单数据
const form = ref({
  account: '',       // 用户名/手机号
  password: '',
  remember: false    // 记住我
})

// 已登录用户自动跳首页
onMounted(() => {
  const token = localStorage.getItem('token')
  if (token) {
    alert('您已登录，即将返回首页')
    router.push('/')
  }
})

// 密码验证
const validatePassword = () => {
  return form.value.password.length >= 6
}

// 登录处理（对接真实接口）
const handleLogin = async () => {
  // 基础验证
  hasError.value = true
  if (!form.value.account) return
  if (!validatePassword()) return
  hasError.value = false

  loading.value = true
  
  try {
    // 调用后端登录接口
    const res = await axios.post('/user/login', {
      account: form.value.account, // 后端支持用户名/手机号
      password: form.value.password
    })

    // 存储Token（区分记住我）
    const storage = form.value.remember ? localStorage : sessionStorage
    storage.setItem('token', `Bearer ${res.data.token}`) // Bearer格式
    storage.setItem('userId', res.data.user.id)
    storage.setItem('username', res.data.user.username)
    storage.setItem('role', res.data.user.role) // USER/ADMIN

    alert('登录成功！')
    // 管理员跳后台，普通用户跳首页
    if (res.data.user.role === 'ADMIN') {
      router.push('/admin/dashboard')
    } else {
      router.push('/')
    }
  } catch (error) {
    alert(`登录失败：${error.response?.data?.msg || '账号或密码错误'}`)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login { 
  max-width: 420px; 
  margin: 3rem auto; 
  padding: 2.5rem; 
  border: 1px solid #eee; 
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.login h2 {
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

.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.8rem;
  font-size: 14px;
}

.remember-checkbox {
  display: flex;
  align-items: center;
  color: #666;
  cursor: pointer;
}

.remember-checkbox input {
  width: auto;
  margin-right: 0.5rem;
}

.forgot-pwd {
  color: #646cff;
  text-decoration: none;
}

.forgot-pwd:hover {
  text-decoration: underline;
}

.login-btn {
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

.login-btn:disabled {
  background: #999;
  cursor: not-allowed;
}

.login-btn:not(:disabled):hover {
  background: #535bf2;
}

.register-link {
  text-align: center;
  margin-top: 2rem;
  color: #666;
  font-size: 14px;
}

.register-link a {
  color: #646cff;
  text-decoration: none;
  font-weight: 500;
}

.register-link a:hover {
  text-decoration: underline;
}
</style>