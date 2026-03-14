<template>
  <div class="plan-detail-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Trophy /></el-icon>
        </div>
        <div class="banner-text">
          <h1>{{ planDetail?.planName || '计划详情' }}</h1>
          <div class="banner-tags">
            <el-tag size="large" effect="light" type="warning">
              <el-icon style="margin-right: 4px;"><Star /></el-icon>
              {{ planDetail?.planType }}
            </el-tag>
            <el-tag size="large" effect="light" :type="planDetail?.status === 'DOING' ? 'success' : 'info'">
              <el-icon style="margin-right: 4px;"><CircleCheck /></el-icon>
              {{ planDetail?.status === 'DOING' ? '进行中' : planDetail?.status }}
            </el-tag>
            <el-tag size="large" effect="light" type="primary">
              <el-icon style="margin-right: 4px;"><Clock /></el-icon>
              {{ planDetail?.duration }}周周期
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

    <div v-if="planDetail" class="main-content">
      <el-row :gutter="20">
        <!-- 左侧：动作列表 -->
        <el-col :span="16">
          <el-card class="actions-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <el-icon><Document /></el-icon>
                  <span>训练动作</span>
                </div>
                <el-tag type="primary" effect="plain" round>
                  共 {{ actionList.length }} 个动作
                </el-tag>
              </div>
            </template>

            <el-timeline class="action-timeline">
              <el-timeline-item
                  v-for="(action, index) in actionList"
                  :key="index"
                  :timestamp="`动作 ${index + 1}`"
                  placement="top"
                  size="large"
              >
                <el-card class="action-item" shadow="hover">
                  <div class="action-header">
                    <div class="action-number">{{ index + 1 }}</div>
                    <div class="action-info">
                      <h4 class="action-name">{{ action.action?.actionName || action.action?.name || '未知动作' }}</h4>
                      <el-tag size="small" type="success" effect="light">
                        <el-icon style="margin-right: 4px;"><Location /></el-icon>
                        {{ action.action?.targetMuscle || action.action?.muscle || '全身' }}
                      </el-tag>
                    </div>
                  </div>

                  <div class="action-details">
                    <div class="detail-row">
                      <div class="detail-item">
                        <el-icon :size="18" color="#409EFF"><Grid /></el-icon>
                        <span>组数：<strong>{{ action.action?.sets || '-' }}</strong> 组</span>
                      </div>
                      <div class="detail-item">
                        <el-icon :size="18" color="#67c23a"><TrendCharts /></el-icon>
                        <span>次数：<strong>{{ action.reps || '-' }}</strong> 次</span>
                      </div>
                    </div>
                    <p v-if="action.action?.description" class="action-desc">
                      <el-icon><Document /></el-icon>
                      说明：{{ action.action?.description }}
                    </p>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>

            <el-empty v-if="!actionList || actionList.length === 0" description="暂无动作数据" :image-size="200" />
          </el-card>

          <!-- 饮食计划卡片 -->
          <el-card v-if="dietPlans && dietPlans.length > 0" class="diet-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <el-icon><Food /></el-icon>
                  <span>关联饮食计划</span>
                </div>
                <el-tag type="success" effect="plain" round>
                  共 {{ dietPlans.length }} 个计划
                </el-tag>
              </div>
            </template>

            <div class="diet-list">
              <el-card v-for="(diet, index) in dietPlans" :key="diet.dietId" class="diet-item" shadow="hover">
                <div class="diet-header">
                  <div class="diet-info">
                    <h4 class="diet-name">
                      <el-icon :size="18" color="#2ecc71"><Food /></el-icon>
                      {{ diet.planName || diet.dietName }}
                    </h4>
                    <div class="diet-tags">
                      <el-tag size="small" type="success" effect="light">
                        <el-icon style="margin-right: 4px;"><Clock /></el-icon>
                        {{ diet.mealType }}
                      </el-tag>
                      <el-tag size="small" type="warning" effect="light">
                        <el-icon style="margin-right: 4px;"><Food /></el-icon>
                        {{ diet.calories }} 大卡
                      </el-tag>
                    </div>
                  </div>
                </div>

                <div v-if="diet.materials || diet.ingredients" class="diet-materials">
                  <div class="materials-label">
                    <el-icon :size="16" color="#67c23a"><ShoppingBag /></el-icon>
                    <span>食材：</span>
                  </div>
                  <p class="materials-text">{{ diet.materials || diet.ingredients }}</p>
                </div>

                <div class="diet-actions">
                  <el-button
                      type="success"
                      size="small"
                      @click="toDietDetail(diet.dietId)"
                      round
                  >
                    <el-icon><View /></el-icon>
                    查看详情
                  </el-button>
                </div>
              </el-card>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：计划信息和打卡 -->
        <el-col :span="8">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><List /></el-icon>
                <span>计划详情</span>
              </div>
            </template>

            <el-descriptions :column="1" border class="plan-descriptions">
              <el-descriptions-item label="计划名称">
                <span class="desc-value">{{ planDetail.planName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="计划类型">
                <el-tag type="warning" effect="light" size="small">
                  {{ planDetail.planType }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="训练周期">
                <div class="desc-with-icon">
                  <el-icon :size="18" color="#409EFF"><Timer /></el-icon>
                  <span>{{ planDetail.duration }} 周</span>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="每周频率">
                <div class="desc-with-icon">
                  <el-icon :size="18" color="#67c23a"><Clock /></el-icon>
                  <span>{{ getFrequencyText() }} 次/周</span>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                <div class="desc-with-icon">
                  <el-icon :size="18" color="#909399"><Clock /></el-icon>
                  <span>{{ formatTime(planDetail.createTime) }}</span>
                </div>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>

          <el-card class="checkin-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Checked /></el-icon>
                <span>打卡专区</span>
              </div>
            </template>

            <div class="checkin-content">
              <div class="checkin-status">
                <div class="status-icon">
                  <el-icon v-if="planDetail.status === 'ON_GOING'" :size="40" color="#67c23a">
                    <CircleCheck />
                  </el-icon>
                  <el-icon v-else :size="40" color="#909399">
                    <CircleClose />
                  </el-icon>
                </div>
                <div class="status-text">
                  <h4>{{  planDetail.status === 'ON_GOING' ? '计划进行中' : '计划未开始/已结束' }}</h4>
                  <p>{{  planDetail.status === 'ON_GOING'? '坚持就是胜利，继续加油！' : '当前状态无法打卡' }}</p>
                </div>
              </div>

              <el-button
                  type="success"
                  @click="handleCheckIn"
                  :loading="checkingIn"
                  class="check-in-btn"
                  size="large"
                  round
              >
                <el-icon v-if="!checkingIn"><Checked /></el-icon>
                {{ checkingIn ? '打卡中...' : '立即打卡' }}
              </el-button>

              <div class="checkin-stats">
                <div class="stat-item">
                  <div class="stat-value">{{ planDetail.checkInTimes || 0 }}</div>
                  <div class="stat-label">已打卡</div>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item">
                  <div class="stat-value">{{ getCompletedCycles() }}</div>
                  <div class="stat-label">已完成周期 (周)</div>
                </div>
              </div>
            </div>
          </el-card>

          <el-card class="tips-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Bell /></el-icon>
                <span>温馨提示</span>
              </div>
            </template>

            <div class="tips-list">
              <div class="tip-item">
                <el-icon :size="18" color="#f56c6c"><Warning /></el-icon>
                <span>训练前请充分热身</span>
              </div>
              <div class="tip-item">
                <el-icon :size="18" color="#67c23a"><CircleCheck /></el-icon>
                <span>循序渐进，不要急于求成</span>
              </div>
              <div class="tip-item">
                <el-icon :size="18" color="#409eff"><Food /></el-icon>
                <span>训练期间注意补充水分</span>
              </div>
              <div class="tip-item">
                <el-icon :size="18" color="#e6a23c"><Moon /></el-icon>
                <span>保证充足睡眠，助力恢复</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-empty v-else :description="loading ? '加载中...' : '计划不存在'" :image-size="200" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  ArrowLeft,
  Trophy,
  Star,
  CircleCheck,
  CircleClose,
  Clock,
  Document,
  Location,
  Grid,
  TrendCharts,
  List,
  Timer,
  Checked,
  Bell,
  Warning,
  Food,
  ShoppingBag,
  View
} from '@element-plus/icons-vue';
import { getPlanDetail, checkInPlan } from '@/api/fitness';

const route = useRoute();
const router = useRouter();
const planDetail = ref(null);
const actionList = ref([]);
const dietPlans = ref([]);
const loading = ref(false);
const checkingIn = ref(false);
const planId = route.params.planId;

const goBack = () => {
  router.push('/fitness/list');
};

const formatTime = (time) => {
  if (!time) return '-';
  const date = new Date(time);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}`;
};

// 获取频率文本（从多个可能的字段尝试）
const getFrequencyText = () => {
  if (!planDetail.value) return '-';

  // 尝试多个可能的字段名
  const freq = planDetail.value.trainingDaysPerWeek ||
      planDetail.value.frequencyPerWeek ||
      planDetail.value.frequency ||
      planDetail.value.weeklyFrequency;

  if (freq) return freq;

  // 如果都没有，尝试从动作数量推断
  if (actionList.value && actionList.value.length > 0) {
    // 假设每个训练日 1-2 个动作
    const actionCount = actionList.value.length;
    if (actionCount <= 5) return '3';
    if (actionCount <= 10) return '4';
    return '5';
  }

  return '-';
};

// 计算已完成的周期数
const getCompletedCycles = () => {
  if (!planDetail.value) return 0;

  const checkInTimes = planDetail.value.checkInTimes || 0;
  const frequency = parseInt(getFrequencyText()) || 4; // 默认每周 4 次

  // 已完成周期 = 打卡次数 / 每周频率
  return Math.floor(checkInTimes / frequency);
};


const fetchPlanDetail = async () => {
  loading.value = true;
  try {
    const res = await getPlanDetail(planId);
    if (res.code === 200 && res.data) {
      planDetail.value = res.data;
      actionList.value = res.data.exerciseActionsWithReps ||
          res.data.exerciseActions ||
          res.data.actions ||
          res.data.trainingActions ||
          [];
      dietPlans.value = res.data.dietPlans || [];
      console.log('计划详情完整数据:', JSON.stringify(res.data, null, 2));
      console.log('动作列表:', actionList.value);
      console.log('饮食计划:', dietPlans.value);

      // 检查是否有频率字段
      console.log('频率相关字段:', {
        trainingDaysPerWeek: res.data.trainingDaysPerWeek,
        frequencyPerWeek: res.data.frequencyPerWeek,
        frequency: res.data.frequency,
        weeklyFrequency: res.data.weeklyFrequency
      });
    } else {
      ElMessage.error('获取计划详情失败');
      setTimeout(() => goBack(), 1500);
    }
  } catch (error) {
    console.error('获取计划详情失败：', error);
    ElMessage.error('获取计划详情失败');
    setTimeout(() => goBack(), 1500);
  } finally {
    loading.value = false;
  }
};

const handleCheckIn = async () => {
  checkingIn.value = true;
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      fetchPlanDetail();
    } else {
      ElMessage.error(res.message || '打卡失败');
    }
  } catch (error) {
    ElMessage.error('今日已打卡或打卡失败');
  } finally {
    checkingIn.value = false;
  }
};

const toDietDetail = (dietId) => {
  router.push(`/diet/detail/${dietId}`);
};

onMounted(() => {
  if (planId) {
    fetchPlanDetail();
  } else {
    ElMessage.error('缺少计划 ID');
    setTimeout(() => goBack(), 1500);
  }
});
</script>

<style scoped>
/* 页面整体布局 */
.plan-detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f2ff 100%);
  padding: 0;
}

/* 顶部横幅 - 蓝色主题 */
.page-banner {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  padding: 50px 20px;
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.3);
}

.banner-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
}

.banner-icon {
  width: 90px;
  height: 90px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.banner-text h1 {
  font-size: 36px;
  color: white;
  margin: 0 0 15px 0;
  font-weight: 700;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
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
  padding: 30px 20px;
}

/* 卡片通用样式 */
.actions-card, .info-card, .checkin-card, .tips-card, .diet-card {
  border-radius: 16px;
  border: none;
  overflow: hidden;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.header-title .el-icon {
  color: #409EFF;
  font-size: 22px;
}

/* 动作时间轴 */
.action-timeline {
  padding: 20px 0;
}

.action-item {
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 2px solid #e4e7ed;
}

.action-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.2);
  border-color: #409EFF;
}

.action-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.action-number {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.action-info {
  flex: 1;
}

.action-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.action-details {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.detail-row {
  display: flex;
  gap: 20px;
  margin-bottom: 12px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  font-size: 14px;
}

.detail-item strong {
  color: #409EFF;
  font-size: 16px;
}

.action-desc {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #dcdfe6;
  color: #666;
  font-size: 13px;
  line-height: 1.6;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.action-desc .el-icon {
  flex-shrink: 0;
}

/* 计划信息描述列表 */
.plan-descriptions {
  margin-top: 10px;
}

.desc-value {
  font-weight: 500;
  color: #333;
}

.desc-with-icon {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
}

/* 打卡卡片 */
.checkin-content {
  padding: 10px 0;
}

.checkin-status {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.status-icon {
  flex-shrink: 0;
}

.status-text h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.status-text p {
  margin: 0;
  font-size: 13px;
  color: #666;
}

.check-in-btn {
  width: 100%;
  margin-bottom: 20px;
  font-weight: 600;
  font-size: 16px;
  padding: 15px 0;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.check-in-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(103, 194, 58, 0.4);
}

.check-in-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.checkin-stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 20px;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-radius: 12px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 13px;
  color: #666;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: #dcdfe6;
}

/* 温馨提示 */
.tips-list {
  padding: 10px 0;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  margin-bottom: 8px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.tip-item:hover {
  background: #ecf5ff;
  transform: translateX(5px);
}

.tip-item span {
  color: #666;
  font-size: 14px;
}

/* 饮食计划卡片 */
.diet-card {
  margin-top: 20px;
}

.diet-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
  padding: 10px 0;
}

.diet-item {
  border-radius: 12px;
  border: 2px solid #e1f3d8;
  transition: all 0.3s ease;
}

.diet-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(46, 204, 113, 0.2);
  border-color: #2ecc71;
}

.diet-header {
  margin-bottom: 15px;
}

.diet-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.diet-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.diet-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.diet-materials {
  background: #f9fff9;
  padding: 12px;
  border-radius: 8px;
  border-left: 3px solid #2ecc71;
  margin-bottom: 15px;
}

.materials-label {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 13px;
  color: #666;
  font-weight: 600;
}

.materials-text {
  line-height: 1.6;
  color: #666;
  font-size: 14px;
  margin: 0;
  white-space: pre-wrap;
}

.diet-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.diet-actions .el-button {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  border: none;
  padding: 8px 20px;
  font-weight: 600;
}

.diet-actions .el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.3);
}

/* 响应式设计 */
@media (max-width: 992px) {
  .banner-text h1 {
    font-size: 28px;
  }

  .diet-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    text-align: center;
  }

  .banner-icon {
    width: 70px;
    height: 70px;
  }

  .banner-text h1 {
    font-size: 24px;
  }

  .main-content {
    padding: 15px;
  }

  .diet-list {
    grid-template-columns: 1fr;
  }
}
</style>
