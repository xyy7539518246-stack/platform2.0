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
            <el-tag size="large" effect="light" :type="canCheckIn() ? 'success' : 'info'">
              <el-icon style="margin-right: 4px;"><CircleCheck /></el-icon>
              {{ getPlanStatusText() }}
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
                      <h4 class="action-name">{{ getActionName(action) }}</h4>
                      <el-tag size="small" type="success" effect="light">
                        <el-icon style="margin-right: 4px;"><Location /></el-icon>
                        {{ getTargetMuscle(action) }}
                      </el-tag>
                    </div>
                  </div>

                  <div class="action-details">
                    <div class="detail-row">
                      <div class="detail-item">
                        <el-icon :size="18" color="#409EFF"><Grid /></el-icon>
                        <span>次数：<strong>{{ action.reps || '-' }}</strong> 次</span>
                      </div>
                      <div class="detail-item">
                        <el-icon :size="18" color="#67c23a"><TrendCharts /></el-icon>
                        <span>难度：<strong>{{ getDifficultyText(getActionDifficulty(action)) }}</strong></span>
                      </div>
                    </div>
                    <p v-if="getActionDescription(action)" class="action-desc">
                      <el-icon><Document /></el-icon>
                      说明：{{ getActionDescription(action) }}
                    </p>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>

            <el-empty v-if="!actionList || actionList.length === 0" description="暂无动作数据" :image-size="200" />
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
                  <span>{{ planDetail.frequency || '-' }} 次/周</span>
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
                  <el-icon :size="40" :color="getPlanStatusColor()">
                    <component :is="getPlanStatusIcon()" />
                  </el-icon>
                </div>
                <div class="status-text">
                  <h4>{{ getPlanStatusText() }}</h4>
                  <p>{{ canCheckIn() ? '坚持就是胜利，继续加油！' : '当前状态无法打卡' }}</p>
                </div>
              </div>

              <el-button
                  type="success"
                  @click="handleCheckIn"
                  :loading="checkingIn"
                  :disabled="!canCheckIn()"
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
                  <div class="stat-value">{{ planDetail.duration || 0 }}</div>
                  <div class="stat-label">总周期 (周)</div>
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
  Moon
} from '@element-plus/icons-vue';
import { getPlanDetail, checkInPlan } from '@/api/fitness';

const route = useRoute();
const router = useRouter();
const planDetail = ref(null);
const actionList = ref([]);
const loading = ref(false);
const checkingIn = ref(false);
const planId = route.params.planId;

// 获取动作名称的辅助函数
const getActionName = (action) => {
  // 后端返回的数据结构：{ action: { name: 'xxx' }, reps: 10 }
  return action?.action?.name || '未知动作';
};

// 获取目标肌群的辅助函数
const getTargetMuscle = (action) => {
  return action?.action?.targetMuscle || action?.targetMuscle || '全身';
};

// 获取动作描述的辅助函数
const getActionDescription = (action) => {
  return action?.action?.description || action?.description;
};

// 获取难度等级的辅助函数
const getActionDifficulty = (action) => {
  return action?.action?.difficulty || action?.difficulty;
};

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

const getDifficultyText = (difficulty) => {
  if (!difficulty) return '-';
  const difficultyMap = {
    1: '初级',
    2: '中级',
    3: '高级',
    4: '专家级'
  };
  return difficultyMap[difficulty] || '-';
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
      console.log('计划详情:', planDetail.value);
      console.log('动作列表:', actionList.value);
      console.log('第一个动作详情:', actionList.value[0]);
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
  if (!canCheckIn()) {
    ElMessage.warning('当前状态无法打卡');
    return;
  }

  checkingIn.value = true;
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      // 更新打卡次数
      if (planDetail.value) {
        planDetail.value.checkInTimes = (planDetail.value.checkInTimes || 0) + 1;
      }
    } else {
      ElMessage.error(res.message || '打卡失败');
    }
  } catch (error) {
    console.error('打卡失败：', error);
    ElMessage.error(error.response?.data?.message || '今日已打卡或打卡失败');
  } finally {
    checkingIn.value = false;
  }
};

// 判断是否可以打卡
const canCheckIn = () => {
  if (!planDetail.value) return false;
  const status = planDetail.value.status;
  // 支持字符串和枚举对象两种格式
  return status === 'DOING' || status === 'ON_GOING' || status?.value === 'ON_GOING';
};

// 获取计划状态图标
const getPlanStatusIcon = () => {
  if (!planDetail.value) return 'CircleClose';
  const status = planDetail.value.status;
  return (status === 'DOING' || status === 'ON_GOING' || status?.value === 'ON_GOING') ? 'CircleCheck' : 'CircleClose';
};

// 获取计划状态颜色
const getPlanStatusColor = () => {
  if (!planDetail.value) return '#909399';
  const status = planDetail.value.status;
  return (status === 'DOING' || status === 'ON_GOING' || status?.value === 'ON_GOING') ? '#67c23a' : '#909399';
};

// 获取计划状态文字
const getPlanStatusText = () => {
  if (!planDetail.value) return '计划状态未知';
  const status = planDetail.value.status;
  if (status === 'DOING' || status === 'ON_GOING' || status?.value === 'ON_GOING') {
    return '计划进行中';
  }
  return '计划未开始/已结束';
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
.actions-card, .info-card, .checkin-card, .tips-card {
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
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.detail-item strong {
  color: #409EFF;
  font-size: 16px;
}

.action-desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.action-desc .el-icon {
  margin-top: 2px;
}

/* 计划详情描述 */
.plan-descriptions {
  :deep(.el-descriptions__label) {
    font-weight: 600;
    color: #666;
    width: 100px;
  }

  :deep(.el-descriptions__content) {
    color: #333;
  }
}

.desc-value {
  font-weight: 500;
  color: #333;
}

.desc-with-icon {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 打卡卡片 */
.checkin-content {
  padding: 10px 0;
}

.checkin-status {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f2ff 100%);
  border-radius: 12px;
  margin-bottom: 20px;
  border: 2px solid #d9ecff;
}

.status-icon {
  flex-shrink: 0;
}

.status-text h4 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.status-text p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.check-in-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
  box-shadow: 0 4px 16px rgba(103, 194, 58, 0.3);
  transition: all 0.3s ease;
}

.check-in-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(103, 194, 58, 0.4);
}

.check-in-btn:disabled {
  background: #dcdfe6;
  cursor: not-allowed;
}

.checkin-stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 20px 0;
  margin-top: 20px;
  background: #f5f7fa;
  border-radius: 12px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #409EFF;
  margin-bottom: 6px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.stat-divider {
  width: 2px;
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
  font-size: 14px;
  color: #666;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .main-content {
    padding: 20px 15px;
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
    font-size: 26px;
  }

  .action-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
