<template>
  <div class="user-home-page">
    <!-- 动态导航栏：根据登录状态显示不同内容 -->
    <nav class="user-navbar">
      <div class="nav-container">
        <div class="logo">
          <el-icon :size="28" color="#6366f1"><Trophy /></el-icon>
          <span>跃健定制</span>
        </div>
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
      <div class="hero-bg-decoration">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
        <div class="circle circle-3"></div>
      </div>
      <div class="hero-content">
        <div class="welcome-icon">
          <el-icon :size="64" color="white"><Sunny /></el-icon>
        </div>
        <h1 v-if="isLogin">{{ welcomeWords }}, {{ username }}！</h1>
        <h1 v-else>欢迎来到跃健定制</h1>
        <p v-if="isLogin" class="hero-subtitle">
          <el-icon><Location /></el-icon>
          {{ todayGoal }}
        </p>
        <p v-else class="hero-subtitle">发现适合你的运动，开启健康生活</p>
        <div class="hero-buttons">
          <button class="action-btn primary" @click="handleGeneratePlan" :disabled="generatePlanLoading">
            <el-icon v-if="!generatePlanLoading"><Document /></el-icon>
            <el-icon v-else><Loading /></el-icon>
            {{ generatePlanLoading ? '跳转中...' : '生成计划' }}
          </button>
          <button class="action-btn" @click="handleCheckIn">
            <el-icon><Checked /></el-icon>
            一键打卡
          </button>
        </div>
      </div>
    </header>

    <!-- 健身计划列表 -->
    <section class="recommend-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon :size="24" color="#6366f1"><Trophy /></el-icon>
          {{ isLogin ? '我的健身计划' : '热门推荐课程' }}
        </h2>
        <el-tag v-if="isLogin && userPlans.length > 0" type="primary" effect="light" round>
          共 {{ userPlans.length }} 个计划
        </el-tag>
      </div>

      <div class="course-grid" v-if="isLogin && userPlans.length > 0">
        <div class="course-card" v-for="plan in userPlans" :key="plan.planId" @click="showPlanDetail(plan)">
          <div class="course-card-header">
            <span class="course-tag">{{ plan.planType || '通用' }}</span>
            <el-icon :size="20" color="#6366f1"><Star /></el-icon>
          </div>
          <div class="course-card-body">
            <h3>{{ plan.planName || '健身计划' }}</h3>
            <p>{{ getPlanDescription(plan) }}</p>
          </div>
          <div class="course-card-footer">
            <div class="footer-item">
              <el-icon :size="16" color="#9ca3af"><Timer /></el-icon>
              <span>{{ plan.duration || '30 分钟' }}</span>
            </div>
            <div class="footer-item">
              <el-icon :size="16" color="#f59e0b"><TrendCharts /></el-icon>
              <span>{{ getPlanDifficulty(plan) }}</span>
            </div>
            <div class="footer-item">
              <el-icon :size="16" color="#10b981"><Checked /></el-icon>
              <span>{{ plan.checkInTimes || 0 }} 次</span>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-course-tip" v-else-if="isLogin">
        <div class="empty-icon">
          <el-icon :size="80" color="#a78bfa"><Document /></el-icon>
        </div>
        <h3>暂无健身计划</h3>
        <p>开启您的第一个健身计划，迈向健康人生</p>
        <button class="create-plan-btn" @click="handleGeneratePlan" :disabled="generatePlanLoading">
          <el-icon v-if="!generatePlanLoading"><Plus /></el-icon>
          <el-icon v-else><Loading /></el-icon>
          {{ generatePlanLoading ? '跳转中...' : '生成计划' }}
        </button>
      </div>

      <div class="course-grid" v-else>
        <div class="course-card" v-for="item in recommendCourses" :key="item.id" @click="goToCourseDetail(item.id)">
          <div class="course-card-header">
            <span class="course-tag">{{ item.type || '通用' }}</span>
            <el-icon :size="20" color="#6366f1"><Star /></el-icon>
          </div>
          <div class="course-card-body">
            <h3>{{ item.title }}</h3>
            <p>{{ item.desc }}</p>
          </div>
          <div class="course-card-footer">
            <div class="footer-item">
              <el-icon :size="16" color="#9ca3af"><Timer /></el-icon>
              <span>{{ item.duration || '30 分钟' }}</span>
            </div>
            <div class="footer-item">
              <el-icon :size="16" color="#f59e0b"><TrendCharts /></el-icon>
              <span>{{ item.difficulty || '入门' }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="view-all-container" v-if="isLogin && userPlans.length > 0">
        <button class="more-btn" @click="viewAllPlans">
          <el-icon><ArrowRight /></el-icon>
          查看所有计划
        </button>
      </div>
    </section>

    <!-- 推荐动作 -->
    <section class="recommend-actions-section" v-if="isLogin">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon :size="24" color="#8b5cf6"><Dumbbell /></el-icon>
          🏋️ 推荐动作
        </h2>
        <el-tag v-if="recommendedActions.length > 0" type="warning" effect="light" round>
          共 {{ recommendedActions.length }} 个动作
        </el-tag>
      </div>
      <div class="course-grid" v-if="recommendedActions.length > 0">
        <div class="course-card" v-for="action in recommendedActions" :key="action.actionId" @click="showActionDetail(action)">
          <div class="course-card-header">
            <span class="course-tag">{{ action.difficultyName || '通用' }}</span>
            <el-icon :size="20" color="#8b5cf6"><Star /></el-icon>
          </div>
          <div class="course-card-body">
            <h3>{{ action.name || '健身动作' }}</h3>
            <p>{{ getActionDescription(action) }}</p>
          </div>
          <div class="course-card-footer">
            <div class="footer-item">
              <el-icon :size="16" color="#ef4444"><Position /></el-icon>
              <span>{{ action.targetMuscle || '全身' }}</span>
            </div>
            <div class="footer-item">
              <el-icon :size="16" color="#10b981"><Money /></el-icon>
              <span>{{ action.caloriesPerHour ? action.caloriesPerHour + '卡/小时' : '30 分钟' }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="empty-course-tip" v-else>
        <div class="empty-icon">
          <el-icon :size="80" color="#a78bfa"><Dumbbell /></el-icon>
        </div>
        <h3>暂无推荐动作</h3>
        <p>探索更多健身动作，丰富训练内容</p>
      </div>
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllActions">
          <el-icon><ArrowRight /></el-icon>
          查看更多动作
        </button>
      </div>
    </section>

    <!-- 推荐饮食 -->
    <section class="recommend-diets-section" v-if="isLogin">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon :size="24" color="#10b981"><Food /></el-icon>
          🥗 推荐饮食
        </h2>
        <el-tag v-if="recommendedDiets.length > 0" type="success" effect="light" round>
          共 {{ recommendedDiets.length }} 个计划
        </el-tag>
      </div>
      <div class="course-grid" v-if="recommendedDiets.length > 0">
        <div class="course-card" v-for="diet in recommendedDiets" :key="diet.dietId" @click="showDietDetail(diet)">
          <div class="course-card-header">
            <span class="course-tag">{{ diet.mealType || '通用' }}</span>
            <el-icon :size="20" color="#10b981"><Star /></el-icon>
          </div>
          <div class="course-card-body">
            <h3>{{ diet.dietName || '饮食计划' }}</h3>
            <p>{{ getDietDescription(diet) }}</p>
          </div>
          <div class="course-card-footer">
            <div class="footer-item">
              <el-icon :size="16" color="#f59e0b"><Food /></el-icon>
              <span>{{ diet.nutrition || '均衡营养' }}</span>
            </div>
            <div class="footer-item">
              <el-icon :size="16" color="#ef4444"><Money /></el-icon>
              <span>{{ diet.calories ? diet.calories + '大卡' : '标准' }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="empty-course-tip" v-else>
        <div class="empty-icon">
          <el-icon :size="80" color="#a78bfa"><Food /></el-icon>
        </div>
        <h3>暂无推荐饮食</h3>
        <p>科学搭配饮食，助力健身目标</p>
      </div>
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllDiets">
          <el-icon><ArrowRight /></el-icon>
          查看更多饮食
        </button>
      </div>
    </section>

    <!-- 计划详情弹窗 -->
    <el-dialog v-model="planDetailVisible" title="健身计划详情" width="600px" :close-on-click-modal="false">
      <div v-if="currentPlan" class="plan-detail-content">
        <div class="plan-header">
          <el-tag size="large">{{ currentPlan.planType }}</el-tag>
          <el-tag size="large" type="success">{{ currentPlan.status || '进行中' }}</el-tag>
        </div>
        <h3>{{ currentPlan.planName }}</h3>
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

    <!-- 动作详情弹窗 -->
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

    <!-- 饮食详情弹窗 -->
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
import {
  Trophy,
  Sunny,
  Location,
  Document,
  Loading,
  Checked,
  Star,
  Timer,
  TrendCharts,
  ArrowRight,
  Dumbbell,
  Position,
  Money,
  Food,
  Plus
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

// 核心状态
const isLogin = ref(false)
const username = ref('')
const generatePlanLoading = ref(false)
const planDetailVisible = ref(false)
const currentPlan = ref(null)
const actionDetailVisible = ref(false)
const currentAction = ref(null)
const dietDetailVisible = ref(false)
const currentDiet = ref(null)

// 个性化欢迎语
const welcomeWords = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

// 今日目标
const todayGoal = computed(() => {
  const goals = [
    '完成 1 组核心训练',
    '打卡 30 分钟有氧运动',
    '喝够 2000ml 水',
    '保持 8 小时睡眠',
    '控制饮食热量摄入'
  ]
  return goals[Math.floor(Math.random() * goals.length)]
})

// 获取计划描述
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

// 获取计划难度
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

// 获取动作描述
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

// 显示动作详情
const showActionDetail = async (action) => {
  currentAction.value = action
  actionDetailVisible.value = true
}

// 跳转到动作详情页
const goToActionDetailPage = (actionId) => {
  if (actionId) {
    actionDetailVisible.value = false
    router.push(`/exercise/detail/${actionId}`)
  }
}

// 显示饮食详情
const showDietDetail = async (diet) => {
  currentDiet.value = diet
  dietDetailVisible.value = true
}

// 跳转到饮食详情页
const goToDietDetailPage = (dietId) => {
  if (dietId) {
    dietDetailVisible.value = false
    router.push(`/diet/detail/${dietId}`)
  }
}

// 获取饮食描述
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

// 推荐课程数据
const recommendCourses = ref([
  { id: 1, title: '7 天燃脂计划', desc: '高效燃脂，轻松瘦身', type: '减脂', difficulty: '入门', duration: '25 分钟' },
  { id: 2, title: '核心力量训练', desc: '强化核心，提升稳定性', type: '力量', difficulty: '中级', duration: '40 分钟' },
  { id: 3, title: '瑜伽入门', desc: '放松身心，提升柔韧性', type: '拉伸', difficulty: '新手', duration: '30 分钟' }
])

// 用户健身计划
const userPlans = ref([])
const recommendedActions = ref([])
const recommendedDiets = ref([])

// 获取用户健身计划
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

// 获取计划动作
const getPlanActions = () => {
  if (!currentPlan.value) return []
  return currentPlan.value.exerciseActionsWithReps ||
      currentPlan.value.exerciseActions ||
      currentPlan.value.actions ||
      currentPlan.value.exerciseList ||
      currentPlan.value.trainingActions ||
      []
}

// 获取动作名称
const getActionName = (action) => {
  return action.actionName || action.exerciseActionDetailResponse?.actionName || action.name || '未知动作'
}

// 获取目标肌群
const getTargetMuscle = (action) => {
  return action.targetMuscle || action.exerciseActionDetailResponse?.targetMuscle || action.muscle || '全身'
}

// 显示计划详情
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

// 跳转到计划详情页
const goToPlanDetailPage = (planId) => {
  if (planId) {
    planDetailVisible.value = false
    router.push(`/fitness/detail/${planId}`)
  }
}

// 获取推荐动作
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

// 获取推荐饮食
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

// 刷新数据
const refreshData = () => {
  fetchUserPlans()
  fetchRecommendedActions()
  fetchRecommendedDiets()
}

router.afterEach(() => {
  refreshData()
})

// 初始化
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

// 跳转课程详情
const goToCourseDetail = (courseId) => {
  if (!isLogin.value) {
    ElMessage.info('请先登录，解锁更多课程内容')
    router.push('/login')
    return
  }
  router.push(`/course/${courseId}`)
}

// 查看所有计划
const viewAllPlans = () => {
  router.push('/fitness/list')
}

// 查看所有动作
const viewAllActions = () => {
  router.push('/exercise/list')
}

// 查看所有饮食
const viewAllDiets = () => {
  router.push('/diet/list')
}

// 生成计划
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

// 一键打卡
const handleCheckIn = () => {
  if (!isLogin.value) {
    ElMessage.info('请先登录，才能进行打卡操作')
    router.push('/login')
    return
  }
  router.push('/fitness/check-in-summary')
}

// 退出登录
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
  background: linear-gradient(135deg, #f5f3ff 0%, #ede9fe 100%);
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.user-navbar {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 100%);
  box-shadow: 0 2px 12px rgba(99, 102, 241, 0.1);
  padding: 1rem 0;
  position: sticky;
  top: 0;
  z-index: 100;
  backdrop-filter: blur(10px);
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
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 1.5rem;
  font-weight: 700;
  color: #6366f1;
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
  color: #6366f1;
}

.nav-link.router-link-active {
  color: #6366f1;
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #6366f1;
  border-radius: 1px;
}

.user-name-tag {
  color: #6366f1;
  font-weight: 500;
  background-color: #f0f0ff;
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 13px;
}

.login-btn {
  color: #6366f1;
  border: 1px solid #6366f1;
  padding: 0.5rem 1rem;
  border-radius: 6px;
}

.login-btn:hover {
  background-color: #f0f0ff;
}

.register-btn {
  color: #fff;
  background-color: #6366f1;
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
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  padding: 6rem 2rem;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero-bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  right: -50px;
  animation-delay: 7s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  right: 10%;
  animation-delay: 14s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
  }
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

.welcome-icon {
  width: 100px;
  height: 100px;
  margin: 0 auto 20px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.hero-content h1 {
  font-size: 3rem;
  margin-bottom: 1rem;
  font-weight: 700;
  letter-spacing: 1px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.hero-subtitle {
  font-size: 1.3rem;
  margin-bottom: 2rem;
  opacity: 0.95;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.hero-buttons {
  display: flex;
  gap: 1.5rem;
  justify-content: center;
  align-items: center;
  margin-top: 2rem;
  flex-wrap: wrap;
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
  backdrop-filter: blur(10px);
}

.action-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none !important;
  box-shadow: none !important;
}

.action-btn.primary {
  background: rgba(255, 255, 255, 0.25);
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.action-btn:not(.primary) {
  background: white;
  color: #6366f1;
}

.action-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.3);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 1.8rem;
  color: #1f2937;
  font-weight: 700;
  position: relative;
}

.section-title::before {
  content: '';
  position: absolute;
  left: -20px;
  top: 50%;
  transform: translateY(-50%);
  width: 6px;
  height: 28px;
  background: linear-gradient(180deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 3px;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
}

.course-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.1);
  border: 2px solid transparent;
}

.course-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(99, 102, 241, 0.2);
  border-color: #6366f1;
}

.course-card-header {
  padding: 1.2rem 1.5rem;
  background: linear-gradient(135deg, #e0e7ff 0%, #ddd6fe 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.course-tag {
  font-size: 12px;
  color: #6366f1;
  background-color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 6px;
  font-weight: 600;
}

.course-card-body {
  padding: 1.5rem;
}

.course-card-body h3 {
  font-size: 1.3rem;
  margin-bottom: 0.8rem;
  color: #1f2937;
  font-weight: 700;
}

.course-card-body p {
  color: #6b7280;
  font-size: 0.95rem;
  line-height: 1.6;
}

.course-card-footer {
  padding: 1rem 1.5rem;
  background: #f9fafb;
  border-top: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-around;
  align-items: center;
}

.footer-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
}

.empty-course-tip {
  text-align: center;
  padding: 5rem 0;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.1);
}

.empty-icon {
  margin-bottom: 24px;
  opacity: 0.6;
}

.empty-course-tip h3 {
  font-size: 1.5rem;
  color: #6366f1;
  margin-bottom: 12px;
  font-weight: 600;
}

.empty-course-tip p {
  color: #9ca3af;
  font-size: 1rem;
  margin-bottom: 24px;
}

.create-plan-btn {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  border: none;
  padding: 1rem 3rem;
  border-radius: 12px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 auto;
}

.create-plan-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.4);
}

.view-all-container {
  display: flex;
  justify-content: center;
  margin-top: 3rem;
}

.more-btn {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  border: none;
  padding: 1rem 3rem;
  border-radius: 12px;
  cursor: pointer;
  font-size: 1.1rem;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
  display: flex;
  align-items: center;
  gap: 8px;
}

.more-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.4);
}

.recommend-section,
.recommend-actions-section,
.recommend-diets-section {
  max-width: 1200px;
  margin: 4rem auto;
  padding: 0 2rem;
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

  .hero-content h1 {
    font-size: 2rem;
  }

  .hero-buttons {
    flex-direction: column;
    gap: 1rem;
  }

  .action-btn {
    width: 100%;
    max-width: 280px;
  }

  .course-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
}
</style>
