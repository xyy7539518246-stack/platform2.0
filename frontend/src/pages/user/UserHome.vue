<template>
  <div class="user-home-page">
    <!-- 动态导航栏：根据登录状态显示不同内容 -->
    <nav class="user-navbar">
      <div class="nav-container">
        <div class="logo">跃健定制</div>
        <div class="nav-links">
          <!-- 登录状态显示用户专属导航 -->
          <template v-if="isLogin">
            <router-link to="/user/home" class="nav-link">我的首页</router-link>
            <router-link to="/profile" class="nav-link">个人中心</router-link>
            <!-- 新增一键打卡导航链接 -->
            <router-link to="/fitness/check-in-summary" class="nav-link">
              一键打卡
            </router-link>
            <span class="user-name-tag">{{ username }}</span>
            <a @click.prevent="handleLogout" class="logout-btn">退出登录</a>
          </template>
          <!-- 未登录状态显示公开导航 -->
          <template v-else>
            <router-link to="/" class="nav-link">首页</router-link>
            <router-link to="/courses" class="nav-link">课程列表</router-link>
            <router-link to="/login" class="nav-link login-btn">登录</router-link>
            <router-link to="/register" class="nav-link register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </nav>

    <!-- 欢迎区：个性化文案 + 动态背景 -->
    <header class="user-hero">
      <div class="hero-content">
        <h1 v-if="isLogin">
          {{ welcomeWords }}, {{ username }}！
        </h1>
        <h1 v-else>
          欢迎来到跃健定制
        </h1>
        <p v-if="isLogin">
          今日目标：{{ todayGoal }}
        </p>
        <p v-else>
          发现适合你的运动，开启健康生活
        </p>
        <div class="hero-buttons">
          <!-- 生成计划按钮：添加加载状态 + 禁用保护 -->
          <button 
            class="action-btn primary" 
            @click="handleGeneratePlan"
            :disabled="generatePlanLoading"
          >
            {{ generatePlanLoading ? '跳转中...' : '📋 生成计划' }}
          </button>
          <button class="action-btn" @click="handleCheckIn">
            ✅ 一键打卡
          </button>
        </div>
      </div>
    </header>

    <!-- 推荐课程：增加空状态提示 + 卡片 hover 动效强化 -->
    <section class="recommend-section">
      <h2 class="section-title">
        {{ isLogin ? '我的健身计划' : '热门推荐课程' }}
      </h2>
      <!-- 健身计划列表 -->
      <div class="course-grid" v-if="isLogin && userPlans.length > 0">
        <div 
          class="course-card" 
          v-for="plan in userPlans" 
          :key="plan.planId"
          @click="goToPlanDetail(plan.planId)"
        >
          <div class="course-card-header">
            <span class="course-tag">{{ plan.planType || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ plan.planName || '健身计划' }}</h3>
            <p>{{ plan.description || '暂无描述' }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ plan.difficulty || '入门' }}</span>
            <span class="duration">{{ plan.duration || '30 分钟' }}</span>
          </div>
        </div>
      </div>
      <!-- 空状态提示 -->
      <div class="empty-course-tip" v-else-if="isLogin">
        <p>暂无健身计划，快去生成您的专属计划吧</p>
        <!-- 空状态生成计划按钮：同步加载状态 -->
        <button 
          class="more-btn" 
          @click="handleGeneratePlan"
          :disabled="generatePlanLoading"
        >
          {{ generatePlanLoading ? '跳转中...' : '生成计划' }}
        </button>
      </div>
      <!-- 未登录显示推荐课程 -->
      <div class="course-grid" v-else>
        <div 
          class="course-card" 
          v-for="item in recommendCourses" 
          :key="item.id"
          @click="goToCourseDetail(item.id)"
        >
          <div class="course-card-header">
            <span class="course-tag">{{ item.type || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ item.title }}</h3>
            <p>{{ item.desc }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ item.difficulty || '入门' }}</span>
            <span class="duration">{{ item.duration || '30 分钟' }}</span>
          </div>
        </div>
      </div>
      <!-- 查看所有计划按钮 -->
      <div class="view-all-container" v-if="isLogin && userPlans.length > 0">
        <button class="more-btn" @click="viewAllPlans">查看所有计划</button>
      </div>
    </section>
     <!-- 推荐动作区域 -->
    <section class="recommend-actions-section" v-if="isLogin">
      <h2 class="section-title">
        🏋️ 推荐动作
      </h2>
      <div class="course-grid" v-if="recommendedActions.length > 0">
        <div 
          class="course-card" 
          v-for="action in recommendedActions" 
          :key="action.actionId"
          @click="goToActionDetail(action.actionId)"
        >
          <div class="course-card-header">
            <span class="course-tag">{{ action.difficultyName || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ action.name || '健身动作' }}</h3>
            <p>{{ action.description || '暂无描述' }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ action.targetMuscle || '全身' }}</span>
            <span class="duration">{{ action.caloriesPerHour ? action.caloriesPerHour + '卡/小时' : '30 分钟' }}</span>
          </div>
        </div>
      </div>
      <!-- 空状态提示 -->
      <div class="empty-course-tip" v-else>
        <p>暂无推荐动作</p>
      </div>
      <!-- 查看更多动作按钮 -->
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllActions">查看更多动作</button>
      </div>
    </section>

    <!-- 推荐饮食区域 -->
    <section class="recommend-diets-section" v-if="isLogin">
      <h2 class="section-title">
        🥗 推荐饮食
      </h2>
      <div class="course-grid" v-if="recommendedDiets.length > 0">
        <div 
          class="course-card" 
          v-for="diet in recommendedDiets" 
          :key="diet.dietId"
          @click="goToDietDetail(diet.dietId)"
        >
          <div class="course-card-header">
            <span class="course-tag">{{ diet.mealType || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ diet.dietName || '饮食计划' }}</h3>
            <p>{{ diet.materials || '暂无食材说明' }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ diet.nutrition || '均衡营养' }}</span>
            <span class="duration">{{ diet.calories ? diet.calories + '大卡' : '标准' }}</span>
          </div>
        </div>
      </div>
      <!-- 空状态提示 -->
      <div class="empty-course-tip" v-else>
        <p>暂无推荐饮食</p>
      </div>
      <!-- 查看更多饮食按钮 -->
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllDiets">查看更多饮食</button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

// 核心状态：登录状态判断
const isLogin = ref(false)
const username = ref('')
// 新增：生成计划按钮加载状态
const generatePlanLoading = ref(false)

// 个性化欢迎语（按时间段动态切换）
const welcomeWords = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

// 今日目标（简单个性化）
const todayGoal = computed(() => {
  const goals = [
    '完成1组核心训练',
    '打卡30分钟有氧运动',
    '喝够2000ml水',
    '保持8小时睡眠',
    '控制饮食热量摄入'
  ]
  return goals[Math.floor(Math.random() * goals.length)]
})

// 推荐课程数据
const recommendCourses = ref([
  { id: 1, title: '7 天燃脂计划', desc: '高效燃脂，轻松瘦身', type: '减脂', difficulty: '入门', duration: '25分钟' },
  { id: 2, title: '核心力量训练', desc: '强化核心，提升稳定性', type: '力量', difficulty: '中级', duration: '40分钟' },
  { id: 3, title: '瑜伽入门', desc: '放松身心，提升柔韧性', type: '拉伸', difficulty: '新手', duration: '30分钟' }
])

// 用户健身计划
const userPlans = ref([])

// 推荐动作
const recommendedActions = ref([])

// 推荐饮食
const recommendedDiets = ref([])

// 获取用户健身计划
const fetchUserPlans = async () => {
  try {
    const response = await request.get('/fitnessplan/list', {
      params: {
        current: 1,
        pageSize: 3,  // 最多显示 3 个
        status: 'ON_GOING' // 只显示进行中的计划
      }
    })

    console.log('接口响应:', response)
    console.log('响应码:', response.code)
    console.log('响应数据:', response.data)
    console.log('记录数:', response.data?.records?.length)
    
    // 响应拦截器已经返回了 response.data，所以直接判断 response
    if (response.data && response.data.records) {
      userPlans.value = response.data.records
      console.log('健身计划列表:', userPlans.value)
      console.log('第一条计划:', userPlans.value[0])
    } else {
      console.log('没有数据')
      userPlans.value = []
    }
  } catch (error) {
    console.error('获取健身计划失败:', error)
    userPlans.value = []
  }
}

// 获取推荐动作（随机抽取 3 个）
const fetchRecommendedActions = async () => {
  console.log('=== 开始获取推荐动作 ===')
  try {
    // 先获取所有动作
    const response = await request.get('/exercise-action/list', {
      params: {
        pageNum: 1,
        pageSize: 100  // 获取较多数据用于随机抽取
      }
    })
    console.log('动作列表响应:', response)
    console.log('动作响应码:', response.code)
    console.log('动作响应数据:', response.data)
    console.log('动作记录数:', response.data?.records?.length)
    console.log('动作列表响应:', response)
    
    if (response.data && Array.isArray(response.data.records) && response.data.records.length > 0) {
      const allActions = response.data.records
      console.log('所有动作列表:', allActions)
      console.log('第一个动作对象:', allActions[0])
      // 随机抽取 3 个动作
      const shuffled = allActions.sort(() => Math.random() - 0.5)
      recommendedActions.value = shuffled.slice(0, 3)
      
      console.log('推荐动作列表:', recommendedActions.value)
      console.log('第一条推荐动作:', recommendedActions.value[0])
    }else{
      console.log('没有动作数据，条件不满足')
      console.log('response:', response)
      console.log('response.records:', response.records)
      recommendedActions.value = []
    }
  } catch (error) {
    console.error('获取推荐动作失败:', error)
    recommendedActions.value = []
  }
}

// 获取推荐饮食（随机抽取 3 个）
const fetchRecommendedDiets = async () => {
  console.log('=== 开始获取推荐饮食 ===')
  try {
    // 先获取所有饮食
    const response = await request.get('/diet-plan/page', {
      params: {
        pageNum: 1,
        pageSize: 100  // 获取较多数据用于随机抽取
      }
    })
    
    console.log('饮食列表响应:', response)
    console.log('饮食响应码:', response.code)
    console.log('饮食响应数据:', response.data)
    console.log('饮食记录数:', response.data?.records?.length)
    
    if (response.data && Array.isArray(response.data.records) && response.data.records.length > 0) {
      const allDiets = response.data.records
      const shuffled = allDiets.sort(() => Math.random() - 0.5)
      recommendedDiets.value = shuffled.slice(0, 3)
      // 随机抽取 3 个饮食
      
      console.log('推荐饮食列表:', recommendedDiets.value)
      console.log('第一条推荐饮食:', recommendedDiets.value[0])
    }else{
      console.log('没有饮食数据')
      recommendedDiets.value = []
    }
  } catch (error) {
    console.error('获取推荐饮食失败:', error)
    recommendedDiets.value = []
  }
}

// 初始化：检查登录状态 + 获取用户名
onMounted(() => {
  console.log('=== 页面加载，检查登录状态 ===')
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const storedUsername = localStorage.getItem('username') || sessionStorage.getItem('username')
  
  console.log('token:', token)
  console.log('username:', storedUsername)
  
  isLogin.value = !!token
  username.value = storedUsername || '用户'
  
  console.log('isLogin:', isLogin.value)
  
  // 如果已登录，获取用户的健身计划、推荐动作和推荐饮食
  if (isLogin.value) {
    console.log('用户已登录，开始获取健身计划、推荐动作和推荐饮食...')
    fetchUserPlans()
    fetchRecommendedActions()
    fetchRecommendedDiets()
  } else {
    console.log('用户未登录，不获取数据')
  }
})

// 跳转课程详情
const goToCourseDetail = (courseId) => {
  if (!isLogin.value) {
    ElMessage.info('请先登录，解锁更多课程内容')
    router.push('/login')
    return
  }
  router.push(`/course/${courseId}`)
}

// 跳转计划详情
const goToPlanDetail = (planId) => {
  router.push(`/fitness/detail/${planId}`)
}

// 跳转动作详情
const goToActionDetail = (actionId) => {
  // 跳转到动作详情页
  router.push(`/exercise/detail/${actionId}`)
}

// 跳转饮食详情
const goToDietDetail = (dietId) => {
  // 跳转到饮食详情页
  router.push(`/diet/detail/${dietId}`)
}

// 跳转课程列表
const goToCourses = () => {
  router.push('/courses')
}

// 查看所有计划
const viewAllPlans = () => {
  router.push('/fitness/list')
}

// 查看所有动作
const viewAllActions = () => {
  // 跳转到动作列表页
  router.push('/exercise/list')
}

// 查看所有饮食
const viewAllDiets = () => {
  // 跳转到饮食列表页
  router.push('/diet/list')
}

// 生成计划 - 对接生成计划页面（核心优化版）
const handleGeneratePlan = async () => {
  console.log('=== 点击生成计划按钮 ===')
  // 1. 未登录时提示并跳登录（携带跳转回参）
  if (!isLogin.value) {
    ElMessage.info('请先登录，才能生成专属健身计划')
    // 登录后自动跳回生成计划页
    router.push({ 
      path: '/login', 
      query: { redirect: '/fitness/generate' } 
    })
    return
  }

  // 2. 标记加载状态，防止重复点击
  generatePlanLoading.value = true

  try {
    // 3. 改用路由name跳转（更稳定，避免路径拼写错误）
    await router.push({ name: 'PlanGenerate' })
    console.log('✅ 生成计划页面跳转成功')
    ElMessage.success('即将为您生成专属健身计划')
  } catch (error) {
    // 4. 捕获跳转错误并提示
    console.error('❌ 生成计划页面跳转失败:', error)
    ElMessage.error(`跳转失败：${error.message || '请检查页面是否存在'}`)
  } finally {
    // 5. 无论成功失败，重置加载状态
    generatePlanLoading.value = false
  }
}

// 一键打卡 - 对接打卡汇总页面
const handleCheckIn = () => {
  console.log('点击一键打卡')
  // 未登录时提示登录
  if (!isLogin.value) {
    ElMessage.info('请先登录，才能进行打卡操作')
    router.push('/login')
    return
  }
  // 跳转到打卡汇总页面
  router.push('/fitness/check-in-summary')
}

// 退出登录逻辑（优化提示 + 清空数据）
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      closeOnClickModal: false // 点击遮罩不关闭弹窗
    })
    
    // 清空所有存储的登录信息
    const clearStorage = (storage) => {
      storage.removeItem('token')
      storage.removeItem('userId')
      storage.removeItem('username')
      storage.removeItem('role')
      storage.removeItem('expirationTime')
    }
    clearStorage(localStorage)
    clearStorage(sessionStorage)
    
    // 更新状态 + 提示 + 跳转
    isLogin.value = false
    username.value = ''
    ElMessage.success('已安全退出登录')
    router.push('/login')
  } catch {
    // 用户取消退出，无操作
  }
}
</script>

<style scoped>
.user-home-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 导航栏优化：分层设计 + 状态适配 */
.user-navbar {
  background-color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 1rem 0;
  position: sticky;
  top: 0;
  z-index: 100;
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
  font-weight: 700;
  color: #646cff;
  letter-spacing: 0.5px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.nav-link {
  text-decoration: none;
  color: #333;
  font-weight: 500;
  font-size: 14px;
  padding: 0.5rem 0;
  position: relative;
  transition: color 0.2s ease;
}

.nav-link:hover {
  color: #646cff;
}

/* 激活导航下划线 */
.nav-link.router-link-active {
  color: #646cff;
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #646cff;
  border-radius: 1px;
}

/* 用户名标签 */
.user-name-tag {
  color: #646cff;
  font-weight: 500;
  background-color: #f0f0ff;
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 13px;
}

/* 登录/注册按钮样式差异化 */
.login-btn {
  color: #646cff;
  border: 1px solid #646cff;
  padding: 0.5rem 1rem;
  border-radius: 6px;
}

.login-btn:hover {
  background-color: #f0f0ff;
}

.register-btn {
  color: #fff;
  background-color: #646cff;
  padding: 0.5rem 1rem;
  border-radius: 6px;
}

.register-btn:hover {
  background-color: #535bf2;
}

/* 退出按钮优化 */
.logout-btn {
  color: #e74c3c;
  cursor: pointer;
  font-size: 14px;
  padding: 0.5rem 1rem;
  border: 1px solid #e74c3c;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  color: #fff;
  background-color: #e74c3c;
}

/* 欢迎区优化：渐变背景 + 动态文案 */
.user-hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 5rem 2rem;
  text-align: center;
  position: relative;
  overflow: hidden;
}

/* 背景装饰点 */
.user-hero::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 20% 80%, rgba(255,255,255,0.1) 0%, transparent 40%);
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

.hero-content h1 {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  font-weight: 600;
  letter-spacing: 1px;
}

.hero-content p {
  font-size: 1.2rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

/* 按钮容器 */
.hero-buttons {
  display: flex;
  gap: 1.5rem;
  justify-content: center;
  align-items: center;
  margin-top: 2rem;
}
/* 按钮样式 */
.action-btn {
  padding: 1rem 2.5rem;
  font-size: 1.1rem;
  font-weight: 600;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

/* 禁用状态样式 */
.action-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none !important;
  box-shadow: none !important;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.action-btn:not(.primary) {
  background: white;
  color: #667eea;
}

.action-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.3);
}

.action-btn:active {
  transform: translateY(-1px);
}
.btn-primary {
  background: #fff;
  color: #646cff;
  border: none;
  padding: 0.9rem 2.5rem;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.2);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(100, 108, 255, 0.3);
  color: #535bf2;
}

/* 推荐课程区优化 */
.recommend-section {
  max-width: 1200px;
  margin: 4rem auto;
  padding: 0 2rem;
}

/* 推荐动作区 */
.recommend-actions-section {
  max-width: 1200px;
  margin: 4rem auto;
  padding: 0 2rem;
}

/* 推荐饮食区 */
.recommend-diets-section {
  max-width: 1200px;
  margin: 4rem auto;
  padding: 0 2rem;
}

.section-title {
  font-size: 1.8rem;
  margin-bottom: 2rem;
  color: #222;
  font-weight: 600;
  position: relative;
  padding-left: 1rem;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 1.5rem;
  background-color: #646cff;
  border-radius: 2px;
}

/* 课程网格优化 */
.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 2rem;
}

/* 课程卡片：分层设计 + 丰富信息 */
.course-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 0;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.course-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
  border-color: #646cff;
}

.course-card-header {
  padding: 1rem 1.5rem;
  background-color: #f8f9ff;
  border-bottom: 1px solid #eee;
}

.course-tag {
  font-size: 12px;
  color: #646cff;
  background-color: #e0e7ff;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
}

.course-card-body {
  padding: 1.5rem;
}

.course-card-body h3 {
  font-size: 1.2rem;
  margin-bottom: 0.8rem;
  color: #333;
  font-weight: 600;
}

.course-card-body p {
  color: #666;
  font-size: 0.9rem;
  line-height: 1.5;
}

.course-card-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

/* 空状态提示 */
.empty-course-tip {
  text-align: center;
  padding: 4rem 0;
  color: #999;
}

.empty-course-tip p {
  margin-bottom: 1.5rem;
  font-size: 1rem;
}

/* 查看所有计划按钮容器 */
.view-all-container {
  display: flex;
  justify-content: center;
  margin-top: 3rem;
}

.more-btn {
  margin-top: 2rem;
  padding: 0.9rem 2.5rem;
  background-color: #646cff;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  transition: background-color 0.3s ease;
}

/* 禁用状态样式 */
.more-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.more-btn:hover:not(:disabled) {
  background-color: #535bf2;
}

/* 响应式优化：适配移动端 */
@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
    gap: 1rem;
  }
  
  .user-hero {
    padding: 3rem 1rem;
  }
  
  .hero-content h1 {
    font-size: 2rem;
  }
  
  .hero-content p {
    font-size: 1rem;
  }

  .hero-buttons {
    flex-direction: column;
    gap: 1rem;
  }

  .action-btn {
    width: 100%;
    max-width: 280px;
  }
  
  .recommend-section {
    margin: 2rem auto;
    padding: 0 1rem;
  }
  
  .course-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
}

@media (max-width: 480px) {
  .logo {
    font-size: 1.2rem;
  }
  
  .hero-content h1 {
    font-size: 1.8rem;
  }
  
  .btn-primary, .more-btn {
    width: 100%;
    padding: 1rem;
  }
}
</style>