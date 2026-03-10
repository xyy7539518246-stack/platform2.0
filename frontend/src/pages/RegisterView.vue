<template>
  <div class="register">
    <h2>健身平台 - 注册</h2>
    <form @submit.prevent="handleRegister">
      <!-- 用户名 -->
      <div class="form-item">
        <label>用户名 <span class="required">*</span></label>
        <input 
          v-model="form.username" 
          type="text" 
          placeholder="请输入用户名（至少3位）" 
          :class="{ 'error-input': hasError && !validateUsername() }"
        />
        <span class="error-tip" v-if="hasError && !validateUsername()">用户名至少3个字符</span>
      </div>

      <!-- 手机号 -->
      <div class="form-item">
        <label>手机号 <span class="required">*</span></label>
        <input 
          v-model="form.phone" 
          type="tel" 
          placeholder="请输入11位手机号" 
          :class="{ 'error-input': hasError && !validatePhone() }"
        />
        <span class="error-tip" v-if="hasError && !validatePhone()">请输入有效的11位手机号</span>
      </div>

      <!-- 邮箱（选填） -->
      <div class="form-item">
        <label>邮箱（选填）</label>
        <input 
          v-model="form.email" 
          type="email" 
          placeholder="请输入邮箱（选填）" 
          :class="{ 'error-input': hasError && form.email && !validateEmail() }"
        />
        <span class="error-tip" v-if="hasError && form.email && !validateEmail()">请输入有效的邮箱地址</span>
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
        <span class="error-tip" v-if="hasError && !validatePassword()">密码至少6个字符</span>
      </div>

      <!-- 确认密码 -->
      <div class="form-item">
        <label>确认密码 <span class="required">*</span></label>
        <input 
          v-model="form.confirmPassword" 
          type="password" 
          placeholder="请再次输入密码" 
          :class="{ 'error-input': hasError && !validateConfirmPwd() }"
        />
        <span class="error-tip" v-if="hasError && !validateConfirmPwd()">两次输入的密码不一致</span>
      </div>

      <!-- 新增：个人基础信息（必填） -->
      <div class="personal-info">
        <h4>个人基础信息 <span class="required">*</span></h4>
        <div class="info-grid">
          <div class="form-item">
            <label>性别</label>
            <select 
              v-model="form.gender" 
              :class="{ 'error-input': hasError && !form.gender }"
            >
              <option value="">请选择性别</option>
              <option value="MALE">男</option>
              <option value="FEMALE">女</option>
              <option value="OTHER">其他</option>
            </select>
            <span class="error-tip" v-if="hasError && !form.gender">请选择性别</span>
          </div>
          <div class="form-item">
            <label>生日</label>
            <input 
              v-model="form.birthday" 
              type="date" 
              placeholder="请选择生日" 
              :class="{ 'error-input': hasError && !form.birthday }"
            />
            <span class="error-tip" v-if="hasError && !form.birthday">请选择生日</span>
          </div>
          <div class="form-item">
            <label>年龄</label>
            <input 
              v-model="form.age" 
              type="number" 
              placeholder="请输入年龄" 
              min="18" 
              max="80"
              :class="{ 'error-input': hasError && !validateAge() }"
            />
            <span class="error-tip" v-if="hasError && !form.age">请输入年龄</span>
            <span class="error-tip" v-if="hasError && form.age && (form.age < 18 || form.age > 80)">年龄需在18-80岁之间</span>
          </div>
        </div>
      </div>

      <!-- 身体数据（改为必填） -->
      <div class="body-info">
        <h4>身体数据 <span class="required">*</span></h4>
        <div class="info-grid">
          <div class="form-item">
            <label>身高(cm)</label>
            <input 
              v-model="form.height" 
              type="number" 
              placeholder="请输入身高" 
              min="100" 
              max="250"
              :class="{ 'error-input': hasError && !validateHeight() }"
            />
            <span class="error-tip" v-if="hasError && !form.height">请输入身高</span>
            <span class="error-tip" v-if="hasError && form.height && (form.height < 100 || form.height > 250)">身高需在100-250cm之间</span>
          </div>
          <div class="form-item">
            <label>体重(kg)</label>
            <input 
              v-model="form.weight" 
              type="number" 
              placeholder="请输入体重" 
              min="30" 
              max="300"
              :class="{ 'error-input': hasError && !validateWeight() }"
            />
            <span class="error-tip" v-if="hasError && !form.weight">请输入体重</span>
            <span class="error-tip" v-if="hasError && form.weight && (form.weight < 30 || form.weight > 300)">体重需在30-300kg之间</span>
          </div>
          <div class="form-item">
            <label>BMI（自动计算）</label>
            <input 
              v-model="bmiValue" 
              type="text" 
              placeholder="BMI值" 
              readonly
              class="readonly-input"
            />
          </div>
        </div>
      </div>

      <!-- 健身目标 -->
      <div class="form-item">
        <label>健身目标 <span class="required">*</span></label>
        <select 
          v-model="form.fitnessGoal" 
          :class="{ 'error-input': hasError && !form.fitnessGoal }"
        >
          <option value="">请选择健身目标</option>
          <option value="FAT_LOSS">减脂</option>
          <option value="MUSCLE_GAIN">增肌</option>
          <option value="MAINTENANCE">维持体型</option>
          <option value="IMPROVE_STRENGTH">提升力量</option>
        </select>
        <span class="error-tip" v-if="hasError && !form.fitnessGoal">请选择健身目标</span>
      </div>

      <!-- 注册按钮 -->
      <button type="submit" :disabled="loading" class="register-btn">
        {{ loading ? '注册中...' : '注册' }}
      </button>
    </form>

    <!-- 登录链接 -->
    <div class="login-link">
      已有账号？<router-link to="/login">立即登录</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const hasError = ref(false)
// 自动计算BMI值
const bmiValue = ref('')

// 表单数据（完整对接后端，新增性别、生日，身体数据改为必填）
const form = ref({
  username: '',
  phone: '',
  email: '',       // 仅此项为选填
  password: '',
  confirmPassword: '',
  gender: '',      // 新增：性别（必填）
  birthday: '',    // 新增：生日（必填）
  age: '',         // 新增：年龄（必填）
  height: '',      // 改为必填
  weight: '',      // 改为必填
  fitnessGoal: ''  // 健身目标（必填）
})

// 监听身高/体重变化，自动计算BMI
watch([() => form.value.height, () => form.value.weight], () => {
  if (form.value.height && form.value.weight) {
    const heightM = form.value.height / 100
    const bmi = (form.value.weight / (heightM * heightM)).toFixed(2)
    bmiValue.value = bmi
  } else {
    bmiValue.value = ''
  }
})

// 已登录用户自动跳首页
onMounted(() => {
  const token = localStorage.getItem('token')
  if (token) {
    alert('您已登录，无需注册')
    router.push('/')
  }
})

// 分字段验证（新增性别、生日、年龄、身高、体重验证）
const validateUsername = () => form.value.username.length >= 3
const validatePhone = () => /^1[3-9]\d{9}$/.test(form.value.phone)
const validateEmail = () => !form.value.email || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)
const validatePassword = () => form.value.password.length >= 6
const validateConfirmPwd = () => form.value.password === form.value.confirmPassword
const validateAge = () => {
  if (!form.value.age) return false
  const age = Number(form.value.age)
  return age >= 18 && age <= 80
}
const validateHeight = () => {
  if (!form.value.height) return false
  const height = Number(form.value.height)
  return height >= 100 && height <= 250
}
const validateWeight = () => {
  if (!form.value.weight) return false
  const weight = Number(form.value.weight)
  return weight >= 30 && weight <= 300
}

// 整体表单验证（新增所有必填项校验）
const validateForm = () => {
  hasError.value = true
  const validations = [
    validateUsername(),        // 用户名
    validatePhone(),           // 手机号
    validateEmail(),           // 邮箱（选填，仅校验格式）
    validatePassword(),        // 密码
    validateConfirmPwd(),      // 确认密码
    !!form.value.gender,       // 性别必填
    !!form.value.birthday,     // 生日必填
    validateAge(),             // 年龄必填+范围
    validateHeight(),          // 身高必填+范围
    validateWeight(),          // 体重必填+范围
    !!form.value.fitnessGoal   // 健身目标必填
  ]
  return validations.every(Boolean)
}

// 注册处理（对接真实接口）
const handleRegister = async () => {
  if (!validateForm()) return

  loading.value = true
  
  try {
    // 构造注册参数（过滤空值，仅邮箱可选）
    const registerData = {
      username: form.value.username,
      phone: form.value.phone,
      password: form.value.password,
      gender: form.value.gender,
      birthday: form.value.birthday,
      age: Number(form.value.age),
      height: Number(form.value.height),
      weight: Number(form.value.weight),
      fitnessGoal: form.value.fitnessGoal
    }
    // 仅当邮箱填写时，添加到参数中
    if (form.value.email) registerData.email = form.value.email

    // 调用后端注册接口
    await axios.post('/user/register', registerData)

    alert('注册成功！请登录')
    router.push('/login')
  } catch (error) {
    alert(`注册失败：${error.response?.data?.msg || '手机号已注册'}`)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register { 
  max-width: 550px; 
  margin: 2rem auto; 
  padding: 2.5rem; 
  border: 1px solid #eee; 
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.register h2 {
  text-align: center;
  margin-bottom: 2rem;
  color: #222;
  font-size: 1.8rem;
}

.form-item {
  margin-bottom: 1.2rem;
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

input, select {
  width: 100%;
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: border 0.2s;
}

input:focus, select:focus {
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

/* 个人基础信息样式 */
.personal-info {
  margin: 1.8rem 0;
  padding: 1rem;
  background: #f0f2ff;
  border-radius: 8px;
}

.personal-info h4 {
  color: #646cff;
  margin-bottom: 1rem;
  font-size: 15px;
}

/* 身体数据样式（改为必填） */
.body-info {
  margin: 1.8rem 0;
  padding: 1rem;
  background: #f8f9ff;
  border-radius: 8px;
}

.body-info h4 {
  color: #646cff;
  margin-bottom: 1rem;
  font-size: 15px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

/* 只读输入框样式（BMI） */
.readonly-input {
  background-color: #f5f5f5;
  cursor: not-allowed;
  color: #666;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  padding: 0.9rem;
  background: #646cff;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
  margin-top: 1rem;
}

.register-btn:disabled {
  background: #999;
  cursor: not-allowed;
}

.register-btn:not(:disabled):hover {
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

/* 响应式适配 */
@media (max-width: 600px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  .register {
    max-width: 90%;
    padding: 1.5rem;
  }
}
</style>