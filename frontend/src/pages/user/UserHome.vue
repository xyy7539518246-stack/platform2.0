<template>
  <div class="user-home-page">
    <!-- 导航栏 -->
    <nav class="user-navbar">
      <div class="nav-container">
        <div class="logo">跃健定制</div>
        <div class="nav-links">
          <template v-if="isLogin">
            <router-link to="/user/home" class="nav-link">我的首页</router-link>
            <router-link to="/profile" class="nav-link">个人中心</router-link>
            <router-link to="/fitness/check-in-summary" class="nav-link">一键打卡</router-link>
            <span class="user-name-tag">{{ username }}</span>
            <a @click.prevent="handleLogout" class="logout-btn">退出登录</a>
          </template>
          <template v-else>
            <router-link to="/" class="nav-link">首页</router-link>
            <router-link to="/courses" class="nav-link">课程列表</router-link>
            <router-link to="/login" class="nav-link login-btn">登录</router-link>
            <router-link to="/register" class="nav-link register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </nav>

    <!-- 欢迎区 -->
    <header class="user-hero">
      <div class="hero-content">
        <h1 v-if="isLogin">{{ welcomeWords }}, {{ username }}！</h1>
        <h1 v-else>欢迎来到跃健定制</h1>
        <p v-if="isLogin">{{ todayGoal }}</p>
        <p v-else>发现适合你的运动，开启健康生活</p>
        <div class="hero-buttons">
          <button class="action-btn primary" @click="handleGeneratePlan" :disabled="generatePlanLoading">
            {{ generatePlanLoading ? '跳转中...' : '📋 生成计划' }}
          </button>
          <button class="action-btn" @click="handleCheckIn">
            ✅ 一键打卡
          </button>
        </div>
      </div>
    </header>

    <!-- 健身计划列表 -->
    <section class="recommend-section">
      <h2 class="section-title">{{ isLogin ? '我的健身计划' : '热门推荐课程' }}</h2>

      <div class="course-grid" v-if="isLogin && userPlans.length > 0">
        <div class="course-card" v-for="plan in userPlans" :key="plan.planId" @click="showPlanDetail(plan)">
          <div class="course-card-header">
            <span class="course-tag">{{ plan.planType || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ formatPlanName(plan.planName, plan.planType) || '健身计划' }}</h3>
            <p>{{ getPlanDescription(plan) }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ getPlanDifficulty(plan) }}</span>
            <span class="duration">{{ plan.duration || '30 分钟' }}</span>
          </div>
        </div>
      </div>

      <div class="empty-course-tip" v-else-if="isLogin">
        <p>暂无健身计划，快去生成您的专属计划吧</p>
        <button class="more-btn" @click="handleGeneratePlan" :disabled="generatePlanLoading">
          {{ generatePlanLoading ? '跳转中...' : '生成计划' }}
        </button>
      </div>

      <div class="course-grid" v-else>
        <div class="course-card" v-for="item in recommendCourses" :key="item.id" @click="goToCourseDetail(item.id)">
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

      <div class="view-all-container" v-if="isLogin && userPlans.length > 0">
        <button class="more-btn" @click="viewAllPlans">查看所有计划</button>
      </div>
    </section>

    <!-- 推荐动作 -->
    <section class="recommend-actions-section" v-if="isLogin">
      <h2 class="section-title">🏋️ 推荐动作</h2>
      <div class="course-grid" v-if="recommendedActions.length > 0">
        <div class="course-card" v-for="action in recommendedActions" :key="action.actionId" @click="showActionDetail(action)">
          <div class="course-card-header">
            <span class="course-tag">{{ action.difficultyName || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ action.name || '健身动作' }}</h3>
            <p>{{ getActionDescription(action) }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ action.targetMuscle || '全身' }}</span>
            <span class="duration">{{ action.caloriesPerHour ? action.caloriesPerHour + '卡/小时' : '30 分钟' }}</span>
          </div>
        </div>
      </div>
      <div class="empty-course-tip" v-else>
        <p>暂无推荐动作</p>
      </div>
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllActions">查看更多动作</button>
      </div>
    </section>

    <!-- 推荐饮食 -->
    <section class="recommend-diets-section" v-if="isLogin">
      <h2 class="section-title">🥗 推荐饮食</h2>
      <div class="course-grid" v-if="recommendedDiets.length > 0">
        <div class="course-card" v-for="diet in recommendedDiets" :key="diet.dietId" @click="showDietDetail(diet)">
          <div class="course-card-header">
            <span class="course-tag">{{ diet.mealType || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ diet.dietName || '饮食计划' }}</h3>
            <p>{{ getDietDescription(diet) }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ diet.nutrition || '均衡营养' }}</span>
            <span class="duration">{{ diet.calories ? diet.calories + '大卡' : '标准' }}</span>
          </div>
        </div>
      </div>
      <div class="empty-course-tip" v-else>
        <p>暂无推荐饮食</p>
      </div>
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllDiets">查看更多饮食</button>
      </div>
    </section>

    <!-- 弹窗部分保持不变... -->
    <el-dialog v-model="planDetailVisible" title="健身计划详情" width="600px" :close-on-click-modal="false">
      <div v-if="currentPlan" class="plan-detail-content">
        <div class="plan-header">
          <el-tag size="large">{{ currentPlan.planType }}</el-tag>
          <el-tag size="large" type="success">{{ currentPlan.status || '进行中' }}</el-tag>
        </div>
        <h3>{{ formatPlanName(currentPlan.planName, currentPlan.planType) }}</h3>
        <p class="plan-description">{{ getPlanDescription(currentPlan) }}</p>
        <el-divider />
        <div class="plan-info-grid">
          <div class="info-item">
            <span class="info-label">难度：</span>
            <span class="info-value">{{ getPlanDifficulty(currentPlan) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">周期：</span>
            <span class="info-value">{{ currentPlan.duration || '30' }}分钟/次</span>
          </div>
          <div class="info-item">
            <span class="info-label">打卡次数：</span>
            <span class="info-value">{{ currentPlan.checkInTimes || 0 }} 次</span>
          </div>
        </div>
        <el-divider />
        <div class="action-list">
          <h4>训练动作：</h4>
          <div v-if="getPlanActions() && getPlanActions().length > 0">
            <div v-for="(action, index) in getPlanActions()" :key="index" class="action-item">
              <span class="action-index">{{ index + 1 }}.</span>
              <span class="action-name">{{ getActionName(action) || '未知动作' }}</span>
              <span class="action-muscle">（{{ getTargetMuscle(action) || '全身' }}）</span>
            </div>
          </div>
          <el-empty v-else description="暂无动作数据" :image-size="80" />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="planDetailVisible = false">关闭</el-button>
          <el-button type="primary" @click="goToPlanDetailPage(currentPlan?.planId)">查看详情</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="actionDetailVisible" title="动作详情" width="600px" :close-on-click-modal="false">
      <div v-if="currentAction" class="action-detail-content">
        <div class="action-header">
          <el-tag size="large">{{ currentAction.difficultyName || '通用' }}</el-tag>
          <el-tag size="large" type="success">{{ currentAction.targetMuscle || '全身' }}</el-tag>
        </div>
        <h3>{{ currentAction.name }}</h3>
        <p class="action-description">{{ getActionDescription(currentAction) }}</p>
        <el-divider />
        <div class="action-info-grid">
          <div class="info-item">
            <span class="info-label">主要肌群：</span>
            <span class="info-value">{{ currentAction.targetMuscle || '全身' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">次要肌群：</span>
            <span class="info-value">{{ currentAction.secondaryMuscle || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">热量消耗：</span>
            <span class="info-value">{{ currentAction.caloriesPerHour ? currentAction.caloriesPerHour + ' 卡/小时' : '-' }}</span>
          </div>
        </div>
        <el-divider />
        <div class="action-tips">
          <h4>💡 动作要领：</h4>
          <p>{{ currentAction.description || '请遵循专业指导进行训练' }}</p>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="actionDetailVisible = false">关闭</el-button>
          <el-button type="primary" @click="goToActionDetailPage(currentAction?.actionId)">查看详情</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="dietDetailVisible" title="饮食详情" width="600px" :close-on-click-modal="false">
      <div v-if="currentDiet" class="diet-detail-content">
        <div class="diet-header">
          <el-tag size="large">{{ currentDiet.mealType || '通用' }}</el-tag>
          <el-tag size="large" type="success">{{ currentDiet.nutrition || '均衡营养' }}</el-tag>
        </div>
        <h3>{{ currentDiet.dietName }}</h3>
        <p class="diet-description">{{ getDietDescription(currentDiet) }}</p>
        <el-divider />
        <div class="diet-info-grid">
          <div class="info-item">
            <span class="info-label">食材：</span>
            <span class="info-value">{{ currentDiet.materials || '暂无食材信息' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">热量：</span>
            <span class="info-value">{{ currentDiet.calories ? currentDiet.calories + ' 大卡' : '标准' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">营养类型：</span>
            <span class="info-value">{{ currentDiet.nutrition || '均衡营养' }}</span>
          </div>
        </div>
        <el-divider />
        <div class="diet-tips">
          <h4>💡 饮食建议：</h4>
          <p>{{ currentDiet.suggestions || '均衡饮食，合理搭配营养' }}</p>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dietDetailVisible = false">关闭</el-button>
          <el-button type="primary" @click="goToDietDetailPage(currentDiet?.dietId)">查看详情</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const isLogin = ref(false)
const username = ref('')
const generatePlanLoading = ref(false)
const planDetailVisible = ref(false)
const currentPlan = ref(null)
const actionDetailVisible = ref(false)
const currentAction = ref(null)
const dietDetailVisible = ref(false)
const currentDiet = ref(null)

const welcomeWords = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

const todayGoal = computed(() => {
  const goals = ['完成 1 组核心训练', '打卡 30 分钟有氧运动', '喝够 2000ml 水', '保持 8 小时睡眠', '控制饮食热量摄入']
  return goals[Math.floor(Math.random() * goals.length)]
})

const getPlanDescription = (plan) => {
  if (plan.description) return plan.description
  const typeDescriptions = {
    '增肌计划': '专注肌肉增长，提升力量水平',
    '减脂计划': '高效燃脂，塑造完美身材',
    '塑形计划': '线条雕刻，优化体态',
    '康复计划': '恢复训练，重建体能'
  }
  return typeDescriptions[plan.planType] || '个性化定制训练方案'
}

// 修复计划名称中重复的"计划"二字
const formatPlanName = (planName, planType) => {
  if (!planName) return ''
  
  // 如果 planName 包含 planType 且 planType 以"计划"结尾，则移除重复的"计划"
  if (planType && planType.endsWith('计划') && planName.includes(planType)) {
    // 例如："增肌计划计划 - 第 1 号"，planType="增肌计划"
    // 替换后："增肌计划 - 第 1 号"
    return planName.replace(new RegExp(`${planType}计划`, 'g'), planType)
  }
  
  return planName
}
const getPlanDifficulty = (plan) => {
  if (plan.difficulty) return plan.difficulty
  const typeDifficulties = {
    '增肌计划': '中级',
    '减脂计划': '初级',
    '塑形计划': '中级',
    '康复计划': '入门'
  }
  return typeDifficulties[plan.planType] || '入门'
}

const getActionDescription = (action) => {
  if (action.description) return action.description
  const defaultDescriptions = {
    '平板支撑': '核心训练基础动作，锻炼腹部和背部肌群',
    '深蹲': '下肢训练王牌动作，锻炼大腿和臀部',
    '俯卧撑': '上肢推力基础动作，锻炼胸肌和手臂',
    '硬拉': '全身力量训练动作，锻炼后链肌群',
    '卷腹': '腹部训练经典动作，锻炼腹直肌'
  }
  for (const [key, value] of Object.entries(defaultDescriptions)) {
    if (action.name && action.name.includes(key)) return value
  }
  return '科学训练，全面提升身体素质'
}

const showActionDetail = async (action) => {
  currentAction.value = action
  actionDetailVisible.value = true
}

const goToActionDetailPage = (actionId) => {
  if (actionId) {
    actionDetailVisible.value = false
    router.push(`/exercise/detail/${actionId}`)
  }
}

const showDietDetail = async (diet) => {
  currentDiet.value = diet
  dietDetailVisible.value = true
}

const goToDietDetailPage = (dietId) => {
  if (dietId) {
    dietDetailVisible.value = false
    router.push(`/diet/detail/${dietId}`)
  }
}

const getDietDescription = (diet) => {
  if (diet.materials) return diet.materials
  const defaultDescriptions = {
    '早餐': '营养丰富的早餐，提供一天所需的能量',
    '午餐': '均衡搭配的午餐，补充上午消耗的能量',
    '晚餐': '清淡健康的晚餐，帮助消化和睡眠',
    '加餐': '健康小食，补充能量和营养'
  }
  for (const [key, value] of Object.entries(defaultDescriptions)) {
    if (diet.mealType && diet.mealType.includes(key)) return value
  }
  return '科学搭配，均衡营养'
}

const recommendCourses = ref([
  { id: 1, title: '7 天燃脂计划', desc: '高效燃脂，轻松瘦身', type: '减脂', difficulty: '入门', duration: '25 分钟' },
  { id: 2, title: '核心力量训练', desc: '强化核心，提升稳定性', type: '力量', difficulty: '中级', duration: '40 分钟' },
  { id: 3, title: '瑜伽入门', desc: '放松身心，提升柔韧性', type: '拉伸', difficulty: '新手', duration: '30 分钟' }
])

const userPlans = ref([])
const recommendedActions = ref([])
const recommendedDiets = ref([])

const fetchUserPlans = async () => {
  try {
    const response = await request.get('/fitnessplan/list', {
      params: { current: 1, pageSize: 3, status: 'ON_GOING' }
    })
    if (response.code === 200) {
      userPlans.value = response.data?.records || []
    } else {
      userPlans.value = []
    }
  } catch (error) {
    console.error('获取健身计划失败:', error)
    userPlans.value = []
  }
}

const getPlanActions = () => {
  if (!currentPlan.value) return []
  return currentPlan.value.exerciseActionsWithReps ||
      currentPlan.value.exerciseActions ||
      currentPlan.value.actions ||
      currentPlan.value.exerciseList ||
      currentPlan.value.trainingActions ||
      []
}

const getActionName = (action) => {
  // 后端返回的结构是 { action: {...}, reps: 10 }
  // 所以需要访问 action.action.actionName
  return action.action?.actionName ||
      action.action?.name ||
      action.actionName ||
      action.exerciseActionDetailResponse?.actionName ||
      action.name ||
      '未知动作'
}

const getTargetMuscle = (action) => {
  return action.action?.targetMuscle ||
      action.action?.muscle ||
      action.targetMuscle ||
      action.exerciseActionDetailResponse?.targetMuscle ||
      action.muscle ||
      '全身'
}

const showPlanDetail = async (plan) => {
  try {
    const response = await request.get(`/fitnessplan/${plan.planId}`)
    if (response.code === 200 && response.data) {
      currentPlan.value = response.data
      planDetailVisible.value = true
    } else {
      ElMessage.error('获取计划详情失败')
    }
  } catch (error) {
    console.error('获取计划详情失败:', error)
    ElMessage.error('获取计划详情失败')
  }
}

const goToPlanDetailPage = (planId) => {
  if (planId) {
    planDetailVisible.value = false
    router.push(`/fitness/detail/${planId}`)
  }
}

const fetchRecommendedActions = async () => {
  try {
    const response = await request.get('/exercise-action/list', {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.data && Array.isArray(response.data.records) && response.data.records.length > 0) {
      const allActions = response.data.records
      const shuffled = allActions.sort(() => Math.random() - 0.5)
      recommendedActions.value = shuffled.slice(0, 3)
    } else {
      recommendedActions.value = []
    }
  } catch (error) {
    console.error('获取推荐动作失败:', error)
    recommendedActions.value = []
  }
}

const fetchRecommendedDiets = async () => {
  try {
    const response = await request.get('/diet-plan/page', {
      params: { pageNum: 1, pageSize: 100 }
    })
    if (response.data && Array.isArray(response.data.records) && response.data.records.length > 0) {
      const allDiets = response.data.records
      const shuffled = allDiets.sort(() => Math.random() - 0.5)
      recommendedDiets.value = shuffled.slice(0, 3)
    } else {
      recommendedDiets.value = []
    }
  } catch (error) {
    console.error('获取推荐饮食失败:', error)
    recommendedDiets.value = []
  }
}

const refreshData = () => {
  fetchUserPlans()
  fetchRecommendedActions()
  fetchRecommendedDiets()
}

router.afterEach(() => {
  refreshData()
})

onMounted(() => {
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const storedUsername = localStorage.getItem('username') || sessionStorage.getItem('username')
  isLogin.value = !!token
  username.value = storedUsername || '用户'

  if (isLogin.value) {
    fetchUserPlans()
    fetchRecommendedActions()
    fetchRecommendedDiets()
  }
})

const goToCourseDetail = (courseId) => {
  if (!isLogin.value) {
    ElMessage.info('请先登录，解锁更多课程内容')
    router.push('/login')
    return
  }
  router.push(`/course/${courseId}`)
}

const viewAllPlans = () => {
  router.push('/fitness/list')
}

const viewAllActions = () => {
  router.push('/exercise/list')
}

const viewAllDiets = () => {
  router.push('/diet/list')
}

const handleGeneratePlan = async () => {
  if (!isLogin.value) {
    ElMessage.info('请先登录，才能生成专属健身计划')
    router.push({ path: '/login', query: { redirect: '/fitness/generate' } })
    return
  }
  generatePlanLoading.value = true
  try {
    await router.push({ name: 'PlanGenerate' })
    ElMessage.success('即将为您生成专属健身计划')
  } catch (error) {
    console.error('生成计划页面跳转失败:', error)
    ElMessage.error(`跳转失败：${error.message || '请检查页面是否存在'}`)
  } finally {
    generatePlanLoading.value = false
  }
}

const handleCheckIn = () => {
  if (!isLogin.value) {
    ElMessage.info('请先登录，才能进行打卡操作')
    router.push('/login')
    return
  }
  router.push('/fitness/check-in-summary')
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      closeOnClickModal: false
    })
    const clearStorage = (storage) => {
      storage.removeItem('token')
      storage.removeItem('userId')
      storage.removeItem('username')
      storage.removeItem('role')
      storage.removeItem('expirationTime')
    }
    clearStorage(localStorage)
    clearStorage(sessionStorage)
    isLogin.value = false
    username.value = ''
    ElMessage.success('已安全退出登录')
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}
</script>

<style scoped>
.user-home-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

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

.user-name-tag {
  color: #646cff;
  font-weight: 500;
  background-color: #f0f0ff;
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 13px;
}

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

.user-hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 5rem 2rem;
  text-align: center;
  position: relative;
  overflow: hidden;
}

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

.hero-buttons {
  display: flex;
  gap: 1.5rem;
  justify-content: center;
  align-items: center;
  margin-top: 2rem;
}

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

.recommend-section,
.recommend-actions-section,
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

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 2rem;
}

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

.empty-course-tip {
  text-align: center;
  padding: 4rem 0;
  color: #999;
}

.empty-course-tip p {
  margin-bottom: 1.5rem;
  font-size: 1rem;
}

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

.more-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.more-btn:hover:not(:disabled) {
  background-color: #535bf2;
}

.create-plan-btn {
  margin-top: 1.5rem;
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

.create-plan-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.create-plan-btn:hover:not(:disabled) {
  background-color: #535bf2;
}

.plan-detail-content,
.action-detail-content,
.diet-detail-content {
  padding: 10px 0;
}

.plan-header,
.action-header,
.diet-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.plan-detail-content h3,
.action-detail-content h3,
.diet-detail-content h3 {
  margin: 10px 0;
  font-size: 20px;
  color: #333;
}

.plan-description,
.action-description,
.diet-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.plan-info-grid,
.action-info-grid,
.diet-info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin: 20px 0;
}

.info-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 6px;
}

.info-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.info-value {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.action-list h4,
.action-tips h4,
.diet-tips h4 {
  margin: 15px 0 10px;
  font-size: 16px;
  color: #333;
}

.action-item {
  display: flex;
  align-items: center;
  padding: 8px 10px;
  margin-bottom: 8px;
  background: #f9f9f9;
  border-radius: 4px;
  font-size: 14px;
}

.action-index {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  background: #409eff;
  color: white;
  border-radius: 50%;
  margin-right: 10px;
  font-size: 12px;
}

.action-name {
  flex: 1;
  color: #333;
  font-weight: 500;
}

.action-muscle {
  color: #999;
  font-size: 13px;
  margin-left: 8px;
}

.action-tips p,
.diet-tips p {
  color: #666;
  line-height: 1.6;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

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
</style>
