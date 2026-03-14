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
            @click="showPlanDetail(plan)"
        >
          <div class="course-card-header">
            <span class="course-tag">{{ plan.planType || '通用' }}</span>
          </div>
          <div class="course-card-body">
            <h3>{{ getPlanDisplayName(plan) }}</h3>
            <p>{{ getPlanDescription(plan) }}</p>
          </div>
          <div class="course-card-footer">
            <span class="difficulty">{{ getPlanDifficulty(plan) }}</span>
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
    <!-- 健身计划详情弹窗 -->
    <el-dialog
        v-model="planDetailVisible"
        title="健身计划详情"
        width="600px"
        :close-on-click-modal="false"
    >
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
            <div
                v-for="(action, index) in getPlanActions()"
                :key="index"
                class="action-item"
            >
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
          <el-button type="primary" @click="goToPlanDetailPage(currentPlan?.planId)">
            查看详情
          </el-button>
        </div>
      </template>
    </el-dialog>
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
            @click="showActionDetail(action)"
        >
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
      <!-- 空状态提示 -->
      <div class="empty-course-tip" v-else>
        <p>暂无推荐动作</p>
      </div>
      <!-- 查看更多动作按钮 -->
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllActions">查看更多动作</button>
      </div>
    </section>

    <!-- 动作详情弹窗 -->
    <el-dialog
        v-model="actionDetailVisible"
        title="动作详情"
        width="600px"
        :close-on-click-modal="false"
    >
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
          <el-button type="primary" @click="goToActionDetailPage(currentAction?.actionId)">
            查看详情
          </el-button>
        </div>
      </template>
    </el-dialog>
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
            @click="showDietDetail(diet)"
        >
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
      <!-- 空状态提示 -->
      <div class="empty-course-tip" v-else>
        <p>暂无推荐饮食</p>
      </div>
      <!-- 查看更多饮食按钮 -->
      <div class="view-all-container">
        <button class="more-btn" @click="viewAllDiets">查看更多饮食</button>
      </div>
    </section>
    <!-- 饮食详情弹窗 -->
    <el-dialog
        v-model="dietDetailVisible"
        title="饮食详情"
        width="600px"
        :close-on-click-modal="false"
    >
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
          <el-button type="primary" @click="goToDietDetailPage(currentDiet?.dietId)">
            查看详情
          </el-button>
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

// 核心状态：登录状态判断
const isLogin = ref(false)
const username = ref('')
// 新增：生成计划按钮加载状态
const generatePlanLoading = ref(false)
// 新增：计划详情弹窗相关
const planDetailVisible = ref(false)
const currentPlan = ref(null)
// 新增：动作详情弹窗相关
const actionDetailVisible = ref(false)
const currentAction = ref(null)

// 新增：饮食详情弹窗相关
const dietDetailVisible = ref(false)
const currentDiet = ref(null)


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
    '完成 1 组核心训练',
    '打卡 30 分钟有氧运动',
    '喝够 2000ml 水',
    '保持 8 小时睡眠',
    '控制饮食热量摄入'
  ]
  return goals[Math.floor(Math.random() * goals.length)]
})



// 根据 planType 获取描述
const getPlanDescription = (plan) => {
  if (plan.description) {
    return plan.description
  }

  const typeDescriptions = {
    '增肌计划': '专注肌肉增长，提升力量水平',
    '减脂计划': '高效燃脂，塑造完美身材',
    '塑形计划': '线条雕刻，优化体态',
    '康复计划': '恢复训练，重建体能'
  }

  return typeDescriptions[plan.planType] || '个性化定制训练方案'
}

// 根据 planType 获取难度
const getPlanDifficulty = (plan) => {
  if (plan.difficulty) {
    return plan.difficulty
  }

  const typeDifficulties = {
    '增肌计划': '中级',
    '减脂计划': '初级',
    '塑形计划': '中级',
    '康复计划': '入门'
  }

  return typeDifficulties[plan.planType] || '入门'
}

// 新增：获取简洁的计划名称（避免"计划"重复）
const getPlanDisplayName = (plan) => {
  if (!plan.planName) {
    return '我的计划'
  }

  // 如果计划名称中已包含"计划"且与 planType 重复，则移除
  const planType = plan.planType || ''
  let displayName = plan.planName

  // 处理格式："增肌计划 - 第 1 号" -> "增肌 - 第 1 号"
  if (planType && planType.endsWith('计划') && displayName.startsWith(planType)) {
    const cleanType = planType.slice(0, -2) // 移除"计划"两个字
    displayName = displayName.replace(planType, cleanType)
  }

  return displayName
}

// 获取动作描述（智能匹配）
const getActionDescription = (action) => {
  if (action.description) {
    return action.description
  }

  // 根据动作名称生成默认描述
  const defaultDescriptions = {
    '平板支撑': '核心训练基础动作，锻炼腹部和背部肌群',
    '深蹲': '下肢训练王牌动作，锻炼大腿和臀部',
    '俯卧撑': '上肢推力基础动作，锻炼胸肌和手臂',
    '硬拉': '全身力量训练动作，锻炼后链肌群',
    '卷腹': '腹部训练经典动作，锻炼腹直肌'
  }

  // 模糊匹配动作名称
  for (const [key, value] of Object.entries(defaultDescriptions)) {
    if (action.name && action.name.includes(key)) {
      return value
    }
  }

  return '科学训练，全面提升身体素质'
}

// 显示动作详情弹窗
const showActionDetail = async (action) => {
  console.log('点击动作卡片，动作对象:', action)
  console.log('动作 ID:', action.actionId)
  console.log('动作名称:', action.name)
  currentAction.value = action
  actionDetailVisible.value = true
}

// 跳转到动作详情页（从弹窗）
const goToActionDetailPage = (actionId) => {
  if (actionId) {
    actionDetailVisible.value = false
    router.push(`/exercise/detail/${actionId}`)
  }
}

// 显示饮食详情弹窗
const showDietDetail = async (diet) => {
  console.log('点击饮食卡片，饮食对象:', diet)
  console.log('饮食 ID:', diet.dietId)
  console.log('饮食名称:', diet.dietName)
  currentDiet.value = diet
  dietDetailVisible.value = true
}

// 跳转到饮食详情页（从弹窗）
const goToDietDetailPage = (dietId) => {
  if (dietId) {
    dietDetailVisible.value = false
    router.push(`/diet/detail/${dietId}`)
  }
}

// 获取饮食描述（智能匹配）
const getDietDescription = (diet) => {
  if (diet.materials) {
    return diet.materials
  }

  // 根据餐食类型生成默认描述
  const defaultDescriptions = {
    '早餐': '营养丰富的早餐，提供一天所需的能量',
    '午餐': '均衡搭配的午餐，补充上午消耗的能量',
    '晚餐': '清淡健康的晚餐，帮助消化和睡眠',
    '加餐': '健康小食，补充能量和营养'
  }

  // 模糊匹配餐食类型
  for (const [key, value] of Object.entries(defaultDescriptions)) {
    if (diet.mealType && diet.mealType.includes(key)) {
      return value
    }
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

    // 修复：直接判断 response.code，因为 request 拦截器已经处理过
    if (response.code === 200) {
      userPlans.value = response.data?.records || []
      console.log('健身计划列表:', userPlans.value)
      console.log('记录数:', userPlans.value.length)

      if (userPlans.value.length > 0) {
        console.log('第一条计划:', userPlans.value[0])
      }
    } else {
      console.log('获取健身计划失败，code:', response.code)
      userPlans.value = []
    }
  } catch (error) {
    console.error('获取健身计划失败:', error)
    ElMessage.error('获取健身计划失败')
    userPlans.value = []
  }
}

// 辅助函数：获取健身计划中的动作列表（兼容不同字段名）
const getPlanActions = () => {
  if (!currentPlan.value) return [];

  // 尝试多个可能的字段名
  return currentPlan.value.exerciseActionsWithReps ||
      currentPlan.value.exerciseActions ||
      currentPlan.value.actions ||
      currentPlan.value.exerciseList ||
      currentPlan.value.trainingActions ||
      [];
};

// 辅助函数：获取动作名称
const getActionName = (action) => {
  if (!action) return '未知动作';

  // 尝试多个可能的字段路径
  return action.actionName ||
      action.name ||
      action.exerciseActionDetailResponse?.actionName ||
      action.exerciseAction?.actionName ||
      action.exerciseAction?.name ||
      '未知动作';
};

// 辅助函数：获取目标肌群
const getTargetMuscle = (action) => {
  if (!action) return '全身';

  return action.targetMuscle ||
      action.muscle ||
      action.exerciseActionDetailResponse?.targetMuscle ||
      action.exerciseAction?.targetMuscle ||
      action.exerciseAction?.muscle ||
      '全身';
};

// 显示计划详情弹窗（先获取详情数据）
const showPlanDetail = async (plan) => {
  console.log('点击计划卡片，计划对象:', plan)
  console.log('计划 ID:', plan.planId)

  try {
    // 先调用详情接口获取完整数据（包含动作列表）
    const response = await request.get(`/fitnessplan/${plan.planId}`)
    console.log('计划详情响应:', response)

    if (response.code === 200 && response.data) {
      currentPlan.value = response.data
      console.log('当前计划详情:', currentPlan.value)
      console.log('动作列表:', currentPlan.value.exerciseActionsWithReps)

      // 打印第一个动作的完整结构，用于调试
      if (currentPlan.value.exerciseActionsWithReps && currentPlan.value.exerciseActionsWithReps.length > 0) {
        console.log('第一个动作对象完整结构:', JSON.stringify(currentPlan.value.exerciseActionsWithReps[0], null, 2))
      }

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


// 页面激活时重新获取数据
const refreshData = () => {
  console.log('=== 页面激活，刷新数据 ===')
  fetchUserPlans()
  fetchRecommendedActions()
  fetchRecommendedDiets()
}
// 监听路由变化，当从其他页面返回时刷新数据
router.afterEach(() => {
  refreshData()
})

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

  // 监听路由变化，当从其他页面返回时刷新数据
  router.afterEach(() => {
    refreshData()
  })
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
    // 3. 改用路由 name 跳转（更稳定，避免路径拼写错误）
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
.plan-detail-content {
  padding: 10px 0;
}

.plan-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.plan-detail-content h3 {
  margin: 10px 0;
  font-size: 20px;
  color: #333;
}

.plan-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.plan-info-grid {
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

.action-list h4 {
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.action-detail-content {
  padding: 10px 0;
}

.action-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.action-detail-content h3 {
  margin: 10px 0;
  font-size: 20px;
  color: #333;
}

.action-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.action-info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin: 20px 0;
}

.action-tips h4 {
  margin: 15px 0 10px;
  font-size: 16px;
  color: #333;
}

.action-tips p {
  color: #666;
  line-height: 1.6;
}
.action-tips p {
  color: #666;
  line-height: 1.6;
}

.diet-detail-content {
  padding: 10px 0;
}

.diet-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.diet-detail-content h3 {
  margin: 10px 0;
  font-size: 20px;
  color: #333;
}

.diet-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.diet-info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin: 20px 0;
}

.diet-tips h4 {
  margin: 15px 0 10px;
  font-size: 16px;
  color: #333;
}

.diet-tips p {
  color: #666;
  line-height: 1.6;
}
</style>
