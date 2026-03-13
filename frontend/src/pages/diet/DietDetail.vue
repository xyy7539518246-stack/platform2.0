<template>
  <div class="diet-detail-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Food /></el-icon>
        </div>
        <div class="banner-text">
          <h1>{{ dietDetail?.planName || dietDetail?.dietName || '饮食计划详情' }}</h1>
          <div class="banner-tags">
            <el-tag size="large" effect="light" type="success">
              <el-icon style="margin-right: 4px;"><Clock /></el-icon>
              {{ dietDetail?.mealType }}
            </el-tag>
            <el-tag size="large" effect="light" type="warning">
              <el-icon style="margin-right: 4px;"><Food /></el-icon>
              {{ dietDetail?.calories }} 大卡
            </el-tag>
            <el-tag v-if="dietDetail?.nutrition" size="large" effect="light" type="primary">
              {{ dietDetail?.nutrition }}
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

    <div v-if="dietDetail" class="main-content">
      <el-row :gutter="20">
        <!-- 左侧：营养信息 -->
        <el-col :span="12">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><TrendCharts /></el-icon>
                <span>营养信息</span>
              </div>
            </template>
            <el-descriptions :column="1" size="large" border>
              <el-descriptions-item label="计划名称" label-class-name="desc-label">
                <span class="desc-value">{{ dietDetail.planName || dietDetail.dietName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="餐食类型" label-class-name="desc-label">
                <el-tag type="success" effect="light">
                  <el-icon style="margin-right: 4px;"><Clock /></el-icon>
                  {{ dietDetail.mealType }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="热量值" label-class-name="desc-label">
                <div class="calories-info">
                  <el-icon :size="24" color="#f56c6c"><Warning /></el-icon>
                  <span class="calories-value">{{ dietDetail.calories }}</span>
                  <span class="calories-unit">大卡</span>
                </div>
              </el-descriptions-item>
              <el-descriptions-item v-if="dietDetail.nutrition" label="营养类型" label-class-name="desc-label">
                <el-tag type="primary" effect="light">
                  {{ dietDetail.nutrition }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item v-if="dietDetail.fitnessPlanName" label="关联健身计划" label-class-name="desc-label">
                <span class="desc-value">{{ dietDetail.fitnessPlanName }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>

          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Grid /></el-icon>
                <span>营养元素</span>
              </div>
            </template>
            <div class="nutrition-grid">
              <div v-if="dietDetail.protein" class="nutrition-item">
                <div class="nutrition-icon protein">
                  <el-icon :size="24"><Grid /></el-icon>
                </div>
                <div class="nutrition-info">
                  <span class="nutrition-label">蛋白质</span>
                  <span class="nutrition-value">{{ dietDetail.protein }}g</span>
                </div>
              </div>
              <div v-if="dietDetail.carbohydrate" class="nutrition-item">
                <div class="nutrition-icon carb">
                  <el-icon :size="24"><Grid /></el-icon>
                </div>
                <div class="nutrition-info">
                  <span class="nutrition-label">碳水化合物</span>
                  <span class="nutrition-value">{{ dietDetail.carbohydrate }}g</span>
                </div>
              </div>
              <div v-if="dietDetail.fat" class="nutrition-item">
                <div class="nutrition-icon fat">
                  <el-icon :size="24"><Grid /></el-icon>
                </div>
                <div class="nutrition-info">
                  <span class="nutrition-label">脂肪</span>
                  <span class="nutrition-value">{{ dietDetail.fat }}g</span>
                </div>
              </div>
              <div v-if="dietDetail.fiber" class="nutrition-item">
                <div class="nutrition-icon fiber">
                  <el-icon :size="24"><Grid /></el-icon>
                </div>
                <div class="nutrition-info">
                  <span class="nutrition-label">膳食纤维</span>
                  <span class="nutrition-value">{{ dietDetail.fiber }}g</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：食材和建议 -->
        <el-col :span="12">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><ShoppingBag /></el-icon>
                <span>食材详情</span>
              </div>
            </template>
            <div class="ingredients-content">
              <div v-if="dietDetail.materials || dietDetail.ingredients" class="materials-list">
                <p class="materials-text">{{ dietDetail.materials || dietDetail.ingredients }}</p>
              </div>
              <el-empty v-else description="暂无食材信息" :image-size="80" />
            </div>
          </el-card>

          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Document /></el-icon>
                <span>饮食建议</span>
              </div>
            </template>
            <div class="suggestions-content">
              <div v-if="dietDetail.suggestions" class="suggestions-text">
                <p>{{ dietDetail.suggestions }}</p>
              </div>
              <el-empty v-else description="暂无饮食建议" :image-size="80" />
            </div>
          </el-card>

          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Clock /></el-icon>
                <span>用餐提示</span>
              </div>
            </template>
            <div class="tips-content">
              <div class="tip-item">
                <el-icon :size="20" color="#f56c6c"><Warning /></el-icon>
                <span>建议按时用餐，保持良好饮食习惯</span>
              </div>
              <div class="tip-item">
                <el-icon :size="20" color="#67c23a"><CircleCheck /></el-icon>
                <span>配合适量运动，效果更佳</span>
              </div>
              <div class="tip-item">
                <el-icon :size="20" color="#409eff"><Star /></el-icon>
                <span>多喝水，促进新陈代谢</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-empty v-else :description="loading ? '加载中...' : '数据加载失败'" :image-size="200" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Food,
  Clock,
  Warning,
  TrendCharts,
  Grid,
  ShoppingBag,
  Document,
  CircleCheck,
  Star
} from '@element-plus/icons-vue'
import { getDietPlanDetail } from '@/api/dietPlan'

const route = useRoute()
const router = useRouter()
const dietDetail = ref(null)
const loading = ref(false)

const dietId = route.params.dietId

const goBack = () => {
  router.push('/diet/list')
}

const fetchDietDetail = async () => {
  loading.value = true
  try {
    const res = await getDietPlanDetail(dietId)
    console.log('饮食详情响应:', res)

    if (res.code === 200 && res.data) {
      dietDetail.value = res.data
      console.log('饮食详情数据:', res.data)
    } else {
      ElMessage.error('获取饮食计划详情失败')
      setTimeout(() => goBack(), 1500)
    }
  } catch (error) {
    console.error('获取饮食计划详情失败:', error)
    ElMessage.error('获取饮食计划详情失败')
    setTimeout(() => goBack(), 1500)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (dietId) {
    fetchDietDetail()
  } else {
    ElMessage.error('缺少饮食计划 ID')
    setTimeout(() => goBack(), 1500)
  }
})
</script>

<style scoped>
/* 页面整体布局 */
.diet-detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0fff4 0%, #f6ffed 100%);
  padding: 0;
}

/* 顶部横幅 - 绿色主题 */
.page-banner {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  padding: 40px 20px;
  box-shadow: 0 4px 20px rgba(46, 204, 113, 0.3);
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
  color: #2ecc71;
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

/* 热量信息 */
.calories-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.calories-value {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.calories-unit {
  font-size: 14px;
  color: #909399;
}

/* 营养元素网格 */
.nutrition-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  padding: 10px 0;
}

.nutrition-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: linear-gradient(135deg, #f9fff9 0%, #f0fff4 100%);
  border-radius: 8px;
  border: 1px solid #e1f3d8;
}

.nutrition-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.nutrition-icon.protein {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.nutrition-icon.carb {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.nutrition-icon.fat {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.nutrition-icon.fiber {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.nutrition-info {
  display: flex;
  flex-direction: column;
}

.nutrition-label {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}

.nutrition-value {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

/* 食材内容 */
.ingredients-content {
  padding: 15px 0;
}

.materials-list {
  background: #f9f9f9;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #2ecc71;
}

.materials-text {
  line-height: 1.8;
  color: #666;
  font-size: 14px;
  margin: 0;
  white-space: pre-wrap;
}

/* 饮食建议 */
.suggestions-content {
  padding: 15px 0;
}

.suggestions-text {
  background: linear-gradient(135deg, #fff9e6 0%, #fffbf0 100%);
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #f5a623;
}

.suggestions-text p {
  line-height: 1.8;
  color: #666;
  font-size: 14px;
  margin: 0;
  white-space: pre-wrap;
}

/* 用餐提示 */
.tips-content {
  padding: 10px 0;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  margin-bottom: 8px;
  background: #f5f7fa;
  border-radius: 6px;
}

.tip-item span {
  color: #666;
  font-size: 14px;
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

  .nutrition-grid {
    grid-template-columns: 1fr;
  }
}
</style>
