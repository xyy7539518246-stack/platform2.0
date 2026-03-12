<template>
  <div class="login">
    <h2>健身平台 - 登录</h2>
    <form @submit.prevent="handleLogin">
      <!-- 账号（用户名/手机号） -->
      <div class="form-item">
        <label>账号 <span class="required">*</span></label>
        <input
            v-model="form.username"
            type="text"
            placeholder="用户名/手机号"
            :class="{ 'error-input': errors.username }"
            @blur="validateUsername"
        />
        <span class="error-tip" v-if="errors.username">{{ errors.username }}</span>
      </div>

      <!-- 密码 -->
      <div class="form-item">
        <label>密码 <span class="required">*</span></label>
        <input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :class="{ 'error-input': errors.password }"
            @blur="validatePassword"
        />
        <span class="error-tip" v-if="errors.password">{{ errors.password }}</span>
      </div>

    <!-- 记住我 + 忘记密码 -->
      <div class="form-actions">
        <label class="remember-checkbox">
          <input v-model="form.remember" type="checkbox" /> 记住我（7 天免登录）
        </label>
        <router-link to="/forget-password" class="forgot-pwd">忘记密码？</router-link>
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

<script setup>import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'

const router = useRouter()
const loading = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: '',
  remember: false
})

// 错误信息
const errors = reactive({
  username: '',
  password: ''
})

// 验证用户名
const validateUsername = () => {
  if (!form.username || form.username.trim() === '') {
    errors.username = '请输入用户名或手机号'
    return false
  }

    // 如果是手机号格式，验证格式
  const phoneRegex = /^1[3-9]\d{9}$/
  if (phoneRegex.test(form.username)) {
    errors.username = ''
    return true
  }

    // 用户名验证（至少 2 个字符）
  if (form.username.length < 2) {
    errors.username = '用户名至少 2 个字符'
    return false
  }

  errors.username = ''
  return true
}

// 验证密码
const validatePassword = () => {
  if (!form.password || form.password.trim() === '') {
    errors.password = '请输入密码'
    return false
  }
  
  if (form.password.length < 6) {
    errors.password = '密码至少 6 个字符'
    return false
  }
  
  errors.password = ''
  return true
}


// 清除错误
const clearErrors = () => {
  errors.username = ''
  errors.password = ''
}


// 登录处理
const handleLogin = async () => {
  clearErrors()
  
  // 表单验证
  const isUsernameValid = validateUsername()
  const isPasswordValid = validatePassword()
  
  if (!isUsernameValid || !isPasswordValid) {
    return
  }

  loading.value = true

  try {
    // 调用后端登录接口（字段名与后端一致）
    const res = await axios.post('/user/login', {
      username: form.username.trim(),
      password: form.password
    })
    // 注意：由于 request.js 的响应拦截器已经返回了 response.data
    // 所以这里的 res 就是后端返回的 { code, msg, data }

    if (res.code !== 200) {
      throw new Error(res.msg || '登录失败')
    }

    // 后端返回数据结构：
    // {
    //   code: 200,
    //   data: {
    //     userId, username, phone, email, gender, role, grade, status,
    //     age, height, weight, fitnessGoal,
    //     token, tokenType, expirationTime
    //   }
    // }
     const userData = res.data// 这才是真正的用户数据
 // 存储 Token 和用户信息（统一使用 Bearer 格式）
    const tokenWithPrefix = `Bearer ${userData.token}`
    
    if (form.remember) {
      // 记住我：存储到 localStorage（7 天）
      localStorage.setItem('token', tokenWithPrefix)
      localStorage.setItem('userId', userData.userId)
      localStorage.setItem('username', userData.username)
      localStorage.setItem('role', userData.role)
      localStorage.setItem('expirationTime', userData.expirationTime)
    } else {
      // 不记住我：存储到 sessionStorage（会话结束清除）
      sessionStorage.setItem('token', tokenWithPrefix)
      sessionStorage.setItem('userId', userData.userId)
      sessionStorage.setItem('username', userData.username)
      sessionStorage.setItem('role', userData.role)
      sessionStorage.setItem('expirationTime', userData.expirationTime)
    }

    ElMessage.success('登录成功！')

    // 等待存储操作完成
    await new Promise(resolve => setTimeout(resolve, 100))
    // 根据角色跳转页面
    if (userData.role === 'ADMIN') {
      ElMessage.success('欢迎管理员')
      router.push('/admin/dashboard')
    } else {
      router.push('/')
    }
    
  } catch (error) {
    console.error('登录失败:', error)
    
    // 提取后端返回的错误信息
    const errorMsg = error.response?.data?.msg || error.message || '登录失败，请检查账号和密码'
    ElMessage.error(errorMsg)
    
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>.login {
  max-width: 420px;
  margin: 3rem auto;
  padding: 2.5rem;
  border: 1px solid #eee;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  background: #fff;
}

.login h2 {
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

.remember-checkbox {
  display: flex;
  align-items: center;
  color: #666;
  cursor: pointer;
  user-select: none;
}

.remember-checkbox input {
  width: auto;
  margin-right: 0.6rem;
  cursor: pointer;
}

.remember-checkbox input {
  width: auto;
  margin-right: 0.5rem;
}

.forgot-pwd {
  color: #646cff;
  text-decoration: none;
  transition: color 0.2s;
}

.forgot-pwd:hover {
  color: #535bf2;
  text-decoration: underline;
}

.login-btn {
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

.login-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  box-shadow: none;
  opacity: 0.7;
}


.login-btn:not(:disabled):hover {
  background: linear-gradient(135deg, #535bf2 0%, #454ae6 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.3);
}

.login-btn:not(:disabled):active {
  transform: translateY(0);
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
  margin-left: 0.5rem;
  transition: color 0.2s;
}
.register-link a:hover {
  color: #535bf2;
  text-decoration: underline;
}

/* 响应式优化 */
@media (max-width: 480px) {
  .login {
    margin: 2rem 1rem;
    padding: 2rem 1.5rem;
  }
  
  .login h2 {
    font-size: 1.5rem;
  }
  
  .form-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.8rem;
  }
}
</style>