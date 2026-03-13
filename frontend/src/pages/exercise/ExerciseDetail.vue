<template>
  <div class="exercise-detail-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Trophy /></el-icon>
        </div>
        <div class="banner-text">
          <h1>{{ exerciseDetail?.actionName || exerciseDetail?.name || '动作详情' }}</h1>
          <div class="banner-tags">
            <el-tag size="large" effect="light" type="success">
              {{ getDifficultyText(exerciseDetail?.difficulty) }}
            </el-tag>
            <el-tag size="large" effect="light" type="primary">
              {{ exerciseDetail?.targetMuscle || exerciseDetail?.muscle }}
            </el-tag>
            <el-tag v-if="exerciseDetail?.secondaryMuscle" size="large" effect="light" type="warning">
              {{ exerciseDetail?.secondaryMuscle }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>

    <!-- 返回列表按钮 -->
    <div class="back-bar">
      <el-button @click="goBack" round>
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>

    <div v-if="exerciseDetail" class="main-content">
      <el-row :gutter="20">
        <!-- 左侧：动作图片 -->
        <el-col :span="12">
          <el-card class="image-card" shadow="hover">
            <div class="image-container">
              <el-image
                  v-if="exerciseDetail.imgUrl"
                  :src="exerciseDetail.imgUrl"
                  :alt="exerciseDetail.actionName"
                  class="action-image"
                  fit="cover"
              >
                <template #error>
                  <div class="image-placeholder">
                    <el-icon :size="80" color="#ff6b6b"><PictureFilled /></el-icon>
                    <p class="placeholder-text">暂无动作图片</p>
                    <p class="placeholder-tip">{{ exerciseDetail.actionName }}</p>
                  </div>
                </template>
              </el-image>
              <div v-else class="image-placeholder">
                <el-icon :size="80" color="#ff6b6b"><PictureFilled /></el-icon>
                <p class="placeholder-text">暂无动作图片</p>
                <p class="placeholder-tip">{{ exerciseDetail.actionName }}</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：基本信息 -->
        <el-col :span="12">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Trophy /></el-icon>
                <span>基本信息</span>
              </div>
            </template>
            <el-descriptions :column="1" size="large" border>
              <el-descriptions-item label="动作名称" label-class-name="desc-label">
                <span class="desc-value">{{ exerciseDetail.actionName || exerciseDetail.name }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="目标肌群" label-class-name="desc-label">
                <el-tag type="success" effect="light">
                  <el-icon style="margin-right: 4px;"><Location /></el-icon>
                  {{ exerciseDetail.targetMuscle || exerciseDetail.muscle }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item v-if="exerciseDetail.secondaryMuscle" label="次要肌群" label-class-name="desc-label">
                <span class="desc-value">{{ exerciseDetail.secondaryMuscle }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="难度等级" label-class-name="desc-label">
                <el-tag :type="getDifficultyType(exerciseDetail.difficulty)" effect="light" round>
                  {{ getDifficultyText(exerciseDetail.difficulty) }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>

          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Tools /></el-icon>
                <span>所需器械</span>
              </div>
            </template>
            <div class="equipment-content">
              <el-icon v-if="!exerciseDetail.equipment" :size="40" color="#67c23a"><CircleCheckFilled /></el-icon>
              <el-icon v-else :size="32" color="#909399"><Tools /></el-icon>
              <span class="equipment-text">{{ exerciseDetail.equipment || '无需器械' }}</span>
            </div>
          </el-card>

          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Money /></el-icon>
                <span>热量消耗</span>
              </div>
            </template>
            <div class="calories-content">
              <el-statistic :value="exerciseDetail.caloriesPerHour">
                <template #suffix>
                  <span class="calories-unit">大卡/小时</span>
                </template>
              </el-statistic>
              <el-progress
                  :percentage="caloriesPercentage"
                  :stroke-width="12"
                  :color="customColor"
                  class="calories-progress"
              />
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 动作描述 -->
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card class="description-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Document /></el-icon>
                <span>动作描述</span>
              </div>
            </template>
            <div class="description-content">
              <p>{{ exerciseDetail.description || '暂无描述' }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-empty v-else :description="loading ? '加载中...' : '数据加载失败'" :image-size="200" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Trophy,
  Tools,
  Document,
  Money,
  PictureFilled,
  Location,
  CircleCheckFilled
} from '@element-plus/icons-vue'
import { getExerciseActionDetail } from '@/api/exerciseAction'

const route = useRoute()
const router = useRouter()
const exerciseDetail = ref(null)
const loading = ref(false)

const actionId = route.params.actionId

const getDifficultyText = (difficulty) => {
  if (!difficulty) return '通用'
  const map = { 0: '入门', 1: '简单', 2: '中等', 3: '困难', 4: '专家' }
  return map[difficulty] || difficulty
}

const getDifficultyType = (difficulty) => {
  if (!difficulty) return 'info'
  const map = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger', 4: 'danger' }
  return map[difficulty] || 'info'
}

const caloriesPercentage = computed(() => {
  const calories = exerciseDetail.value?.caloriesPerHour || 0
  return Math.min((calories / 1000) * 100, 100)
})

const customColor = computed(() => {
  const calories = exerciseDetail.value?.caloriesPerHour || 0
  if (calories < 300) return '#67c23a'
  if (calories < 600) return '#e6a23c'
  return '#f56c6c'
})

const goBack = () => {
  router.push('/exercise/list')
}

const fetchExerciseDetail = async () => {
  loading.value = true
  try {
    const res = await getExerciseActionDetail(actionId)
    console.log('动作详情响应:', res)

    if (res.code === 200 && res.data) {
      exerciseDetail.value = res.data
      console.log('动作详情数据:', res.data)
    } else {
      ElMessage.error('获取动作详情失败')
      setTimeout(() => goBack(), 1500)
    }
  } catch (error) {
    console.error('获取动作详情失败:', error)
    ElMessage.error('获取动作详情失败')
    setTimeout(() => goBack(), 1500)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (actionId) {
    fetchExerciseDetail()
  } else {
    ElMessage.error('缺少动作 ID')
    setTimeout(() => goBack(), 1500)
  }
})
</script>

<style scoped>
/* 页面整体布局 */
.exercise-detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #fdf6f5 0%, #fff5f3 100%);
  padding: 0;
}

/* 顶部横幅 */
.page-banner {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  padding: 40px 20px;
  box-shadow: 0 4px 20px rgba(255, 107, 107, 0.3);
}

.banner-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
}

.banner-icon {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  backdrop-filter: blur(10px);
}

.banner-text h1 {
  font-size: 32px;
  color: white;
  margin: 0 0 15px 0;
  font-weight: 700;
  letter-spacing: 1px;
}

.banner-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 返回列表按钮 */
.back-bar {
  max-width: 1200px;
  margin: 20px auto 0;
  padding: 0 20px;
}

/* 主要内容区 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 图片卡片 */
.image-card {
  border-radius: 12px;
  border: none;
  overflow: hidden;
}

.image-container {
  background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 100%);
  border-radius: 12px;
  overflow: hidden;
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: inset 0 2px 8px rgba(0, 0, 0, 0.05);
}

.action-image {
  width: 100%;
  height: 100%;
  min-height: 400px;
  object-fit: cover;
}

.image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  text-align: center;
}

.placeholder-text {
  margin-top: 16px;
  font-size: 16px;
  color: #909399;
  font-weight: 500;
}

.placeholder-tip {
  margin-top: 8px;
  font-size: 14px;
  color: #c0c4cc;
}

/* 信息卡片 */
.info-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
  color: #333;
}

.card-header .el-icon {
  color: #ff6b6b;
  font-size: 18px;
}

/* 描述列表样式 */
:deep(.el-descriptions__label) {
  font-weight: 600;
  color: #666;
  width: 100px;
}

:deep(.el-descriptions__content) {
  color: #333;
}

.desc-value {
  font-weight: 500;
  color: #333;
}

/* 器械内容 */
.equipment-content {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}

.equipment-text {
  font-size: 15px;
  color: #666;
  font-weight: 500;
}

/* 热量消耗 */
.calories-content {
  padding: 10px 0;
}

.calories-unit {
  font-size: 14px;
  color: #909399;
  margin-left: 4px;
}

.calories-progress {
  margin-top: 15px;
}

/* 动作描述 */
.description-card {
  border-radius: 12px;
  border: none;
}

.description-content {
  padding: 10px 0;
}

.description-content p {
  line-height: 1.8;
  color: #666;
  font-size: 15px;
  margin: 0;
  white-space: pre-wrap;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    text-align: center;
  }

  .banner-icon {
    width: 60px;
    height: 60px;
  }

  .banner-text h1 {
    font-size: 24px;
  }

  .main-content {
    padding: 15px;
  }
}
</style>
