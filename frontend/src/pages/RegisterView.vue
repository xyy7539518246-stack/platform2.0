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
          placeholder="请输入用户名（至少 3 位）" 
          :class="{ 'error-input': usernameError }"
          @blur="checkUsername"
        />
        <span class="error-tip" v-if="usernameError">用户名至少 3 个字符</span>
      </div>

      <!-- 手机号 -->
      <div class="form-item">
        <label>手机号 <span class="required">*</span></label>
        <input 
          v-model="form.phone" 
          type="tel" 
          placeholder="请输入 11 位手机号" 
          :class="{ 'error-input': phoneError }"
          @blur="checkPhone"
        />
        <span class="error-tip" v-if="phoneError">请输入有效的 11 位手机号</span>
      </div>
      <!-- 新增：验证码 -->
      <div class="form-item">
        <label>验证码 <span class="required">*</span></label>
        <div class="code-input-wrapper">
          <input
              v-model="form.verificationCode"
              type="text"
              placeholder="请输入 6 位验证码"
              maxlength="6"
              :class="{ 'error-input': verificationCodeError }"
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
        <span class="error-tip" v-if="verificationCodeError">请输入验证码</span>
      </div>

      <!-- 邮箱（选填） -->
      <div class="form-item">
        <label>邮箱（选填）</label>
        <input 
          v-model="form.email" 
          type="email" 
          placeholder="请输入邮箱（选填）" 
          :class="{ 'error-input': emailError }"
          @blur="checkEmail"
        />
        <span class="error-tip" v-if="emailError">请输入有效的邮箱地址</span>
      </div>

      <!-- 密码 -->
      <div class="form-item">
        <label>密码 <span class="required">*</span></label>
        <input 
          v-model="form.password" 
          type="password" 
          placeholder="请输入密码（6-20 位，需包含字母和数字）" 
          :class="{ 'error-input': passwordError }"
          @blur="checkPassword"
        />
        <span class="error-tip" v-if="passwordError">{{ passwordErrorMsg }}</span>
      </div>

      <!-- 确认密码 -->
      <div class="form-item">
        <label>确认密码 <span class="required">*</span></label>
        <input 
          v-model="form.confirmPassword" 
          type="password" 
          placeholder="请再次输入密码" 
          :class="{ 'error-input': confirmPwdError }"
          @blur="checkConfirmPwd"
        />
        <span class="error-tip" v-if="confirmPwdError">两次输入的密码不一致</span>
      </div>

      <!-- 个人基础信息（必填） -->
      <div class="personal-info">
        <h4>个人基础信息 <span class="required">*</span></h4>
        <div class="info-grid">
          <div class="form-item">
            <label>性别</label>
            <select 
              v-model="form.gender" 
              :class="{ 'error-input': genderError }"
              @change="checkGender"
            >
              <option value="">请选择性别</option>
              <option value="MALE">男</option>
              <option value="FEMALE">女</option>
              <option value="UNKNOWN">其他</option>
            </select>
            <span class="error-tip" v-if="genderError">请选择性别</span>
          </div>
          <div class="form-item">
            <label>生日 <span class="required">*</span></label>
            <input 
              v-model="form.birthday" 
              type="date" 
              placeholder="请选择生日" 
              :class="{ 'error-input': birthdayError }"
              @change="calculateAgeFromBirthday"
            />
            <span class="error-tip" v-if="birthdayError">请选择有效的生日</span>
          </div>
          <div class="form-item">
            <label>年龄（自动计算）</label>
            <input 
              v-model="form.age" 
              type="number" 
              placeholder="自动计算" 
              min="10" 
              max="120"
              readonly
              :class="{ 'error-input': ageError }"
              class="readonly-input"
            />
            <span class="error-tip" v-if="ageError">年龄需在 10-120 岁之间</span>
          </div>
        </div>
      </div>

      <!-- 身体数据（必填） -->
      <div class="body-info">
        <h4>身体数据 <span class="required">*</span></h4>
        <div class="info-grid">
          <div class="form-item">
            <label>身高 (m)</label>
            <input 
              v-model.number="form.height"
              type="number" 
              placeholder="请输入身高（如 1.75）" 
              min="0.1" 
              max="3.0"
              step="0.01"
              :class="{ 'error-input': heightError }"
              @blur="checkHeight"
            />
            <span class="error-tip" v-if="heightError">
              {{ !form.height ? '请输入身高' : '身高需在 0.1-3.0m 之间' }}
            </span>
          </div>
          <div class="form-item">
            <label>体重 (kg)</label>
            <input 
              v-model.number="form.weight"
              type="number" 
              placeholder="请输入体重" 
              min="1" 
              max="500"
              :class="{ 'error-input': weightError }"
              @blur="checkWeight"
            />
            <span class="error-tip" v-if="weightError">
              {{ !form.weight ? '请输入体重' : '体重需在 1-500kg 之间' }}
            </span>
          </div>
          <div class="form-item">
            <label>BMI（自动计算，仅供参考）</label>
            <input 
              v-model="bmiValue" 
              type="text" 
              placeholder="BMI 值" 
              readonly
              class="readonly-input"
            />
            <span class="bmi-tip" v-if="bmiValue && bmiCategory">{{ bmiCategory }}</span>
          </div>
        </div>
      </div>

    <!-- 健身目标（必填） -->
      <div class="form-item">
        <label>健身目标 <span class="required">*</span></label>
        <select 
          v-model="form.fitnessGoal" 
          :class="{ 'error-input': fitnessGoalError }"
          @change="checkFitnessGoal"
        >
          <option value="">请选择健身目标</option>
          <option value="FAT_LOSS">减脂</option>
          <option value="MUSCLE_GAIN">增肌</option>
          <option value="MAINTENANCE">维持体型</option>
          <option value="IMPROVE_STRENGTH">提升力量</option>
          <option value="IMPROVE_ENDURANCE">提升耐力</option>
          <option value="FLEXIBILITY">柔韧性训练</option>
        </select>
        <span class="error-tip" v-if="fitnessGoalError">请选择健身目标</span>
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
import { ref, onMounted, watch, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'



const router = useRouter()
const loading = ref(false)
const countdown = ref(0)
let countdownTimer = null

// 错误状态
const usernameError = ref(false)
const phoneError = ref(false)
const verificationCodeError = ref(false)
const emailError = ref(false)
const passwordError = ref(false)
const confirmPwdError = ref(false)
const genderError = ref(false)
const birthdayError = ref(false)
const ageError = ref(false)
const heightError = ref(false)
const weightError = ref(false)
const fitnessGoalError = ref(false)

// 密码错误提示
const passwordErrorMsg = ref('')

// BMI 值
const bmiValue = ref('')

// BMI 分类
const bmiCategory = computed(() => {
  const num = parseFloat(bmiValue.value)
  if (isNaN(num)) return ''
  if (num < 18.5) return '（偏瘦）'
  if (num < 24) return '（正常）'
  if (num < 28) return '（偏胖）'
  return '（肥胖）'
})

// 表单数据（年龄初始值改为 0，避免 null 显示问题）
const form = ref({
  username: '',
  phone: '',
  verificationCode: '',
  email: '',
  password: '',
  confirmPassword: '',
  gender: '',
  birthday: '',
  age: 0,
  height: 0.0,
  weight: 0,
  fitnessGoal: ''
})

// 计算 BMI
watch([() => form.value.height, () => form.value.weight], () => {
  if (form.value.height > 0 && form.value.weight > 0) {
    const bmi = (form.value.weight / (form.value.height * form.value.height)).toFixed(2)
    bmiValue.value = isNaN(bmi) || !isFinite(bmi) ? '' : bmi
  } else {
    bmiValue.value = ''
  }
})
// 新增：发送验证码
const handleSendCode = async () => {
  if (!/^1[3-9]\d{9}$/.test(form.value.phone)) {
    ElMessage.error('请输入正确的手机号')
    return
  }

  try {
    await request.post('/user/send-code', {
      account: form.value.phone,
      type: 'REGISTER'
    })

    ElMessage.success('验证码已发送，请注意查收')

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

// 生日自动计算年龄
const calculateAgeFromBirthday = () => {
  if (!form.value.birthday) {
    form.value.age = 0  // 改为 0
    birthdayError.value = true
    return
  }
  
  const birthDate = new Date(form.value.birthday)
  const today = new Date()
  
  if (birthDate >= today) {
    birthdayError.value = true
    form.value.age = 0  // 改为 0
    return
  }
  
  let age = today.getFullYear() - birthDate.getFullYear()
  const monthDiff = today.getMonth() - birthDate.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
    age--
  }
  
  form.value.age = age
  birthdayError.value = false
  ageError.value = age < 10 || age > 120
}

// 已登录检查
onMounted(() => {
  const token = localStorage.getItem('token')
  if (token) {
    alert('您已登录，无需注册')
    router.push('/')
  }
})

// 验证方法
const checkUsername = () => {
  usernameError.value = form.value.username.length < 3
}

const checkPhone = () => {
  phoneError.value = !/^1[3-9]\d{9}$/.test(form.value.phone)
}

const checkEmail = () => {
  emailError.value = form.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)
}

const checkPassword = () => {
  const pwd = form.value.password
  if (pwd.length < 6 || pwd.length > 20) {
    passwordError.value = true
    passwordErrorMsg.value = '密码长度必须在 6-20 位之间'
    return
  }
  const hasLetter = /[a-zA-Z]/.test(pwd)
  const hasDigit = /\d/.test(pwd)
  if (!hasLetter || !hasDigit) {
    passwordError.value = true
    passwordErrorMsg.value = '密码必须包含字母和数字'
    return
  }
  passwordError.value = false
  passwordErrorMsg.value = ''
}

const checkConfirmPwd = () => {
  confirmPwdError.value = form.value.password !== form.value.confirmPassword
}

const checkGender = () => {
  genderError.value = !form.value.gender
}

const checkHeight = () => {
  heightError.value = !form.value.height || form.value.height < 0.1 || form.value.height > 3.0
}

const checkWeight = () => {
  weightError.value = !form.value.weight || form.value.weight < 1 || form.value.weight > 500
}

const checkFitnessGoal = () => {
  fitnessGoalError.value = !form.value.fitnessGoal
}

// 整体表单验证
const validateForm = () => {
  checkUsername()
  checkPhone()
  checkEmail()
  checkPassword()
  checkConfirmPwd()
  checkGender()
  checkHeight()
  checkWeight()

  // 验证码验证
  if (!form.value.verificationCode) {
    verificationCodeError.value = true
    return false
  }
  verificationCodeError.value = false

  // 生日和年龄验证
  if (!form.value.birthday) {
    birthdayError.value = true
  }
  // 年龄为 0 且没有选择生日时，标记错误
  if (form.value.age === 0 && !form.value.birthday) {
    ageError.value = true
  } else {
    ageError.value = form.value.age < 10 || form.value.age > 120
  }

    // 健身目标验证
  checkFitnessGoal()

  return !([
    usernameError.value,
    phoneError.value,
    verificationCodeError.value,
    emailError.value,
    passwordError.value,
    confirmPwdError.value,
    genderError.value,
    birthdayError.value,
    ageError.value,
    heightError.value,
    weightError.value
  ].some(Boolean))
}

// ... existing code ...

// 注册提交
const handleRegister = async () => {
  if (!validateForm()) {
    alert('请填写所有必填项并修正错误')
    return
  }

  loading.value = true

  try {
    const registerData = {
      username: form.value.username,
      phone: form.value.phone,
      verificationCode: form.value.verificationCode,
      password: form.value.password,
      confirmPassword : form.value.confirmPassword,
      gender: form.value.gender,
      birthday: form.value.birthday,
      age: Number(form.value.age),
      height: form.value.height,
      weight: Number(form.value.weight),
      fitnessGoal: form.value.fitnessGoal
    }

    if (form.value.email) {
      registerData.email = form.value.email
    }

    const response = await request.post('/user/register', registerData)

    // 检查响应码
    if (response.code === 200) {
      alert('注册成功！请登录')
      router.push('/login')
    } else {
      throw new Error( response.message || '注册失败')
    }
  }  catch (error) {
    // 正确获取错误信息
    const errorMsg = error.response?.data?.message || error.response?.data?.msg || error.message || '注册失败'
    alert(errorMsg)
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
  height: 40px;
  padding: 0 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: border 0.2s;
  box-sizing: border-box;
}

input[type="number"] {
  -moz-appearance: textfield;
}

input[type="number"]::-webkit-outer-spin-button,
input[type="number"]::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.readonly-input {
  background-color: #f5f5f5;
  cursor: not-allowed;
  color: #666;
  text-align: center;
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

.bmi-tip {
  color: #27ae60;
  font-size: 12px;
  margin-top: 0.4rem;
  display: block;
  text-align: center;
}

.personal-info, .body-info {
  margin: 1.8rem 0;
  padding: 1rem;
  background: #f8f9ff;
  border-radius: 8px;
}

.personal-info h4, .body-info h4 {
  color: #646cff;
  margin-bottom: 1rem;
  font-size: 15px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  align-items: center;
}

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

@media (max-width: 600px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  .register {
    max-width: 90%;
    padding: 1.5rem;
  }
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
</style>
