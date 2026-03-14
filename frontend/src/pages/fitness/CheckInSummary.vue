<template>
  <div class="checkin-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Checked /></el-icon>
        </div>
        <div class="banner-text">
          <h1>今日打卡</h1>
          <p>坚持每一天，遇见更好的自己</p>
        </div>
        <div class="banner-actions">
          <el-button @click="goToHome" class="home-btn" round>
            <el-icon><HomeFilled /></el-icon>
            返回首页
          </el-button>
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <!-- 空状态 -->
      <div v-if="ongoingPlans.length === 0" class="empty-card">
        <div class="empty-icon">
          <el-icon :size="120" color="#a78bfa"><Document /></el-icon>
        </div>
        <h2>暂无进行中的健身计划</h2>
        <p>开始你的第一个健身计划，开启健康之旅</p>
        <el-button type="primary" @click="$router.push('/fitness/generate')" class="create-btn">
          <el-icon><Plus /></el-icon>
          创建新计划
        </el-button>
      </div>

      <!-- 打卡列表 -->
      <div v-else>
        <!-- 统计卡片 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :span="8">
            <div class="stat-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#6366f1"><TrendCharts /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ ongoingPlans.length }}</div>
                <div class="stat-label">进行中计划</div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#8b5cf6"><Calendar /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ today }}</div>
                <div class="stat-label">今日日期</div>
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#a78bfa"><Star /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ completedCount }}</div>
                <div class="stat-label">今日已完成</div>
              </div>
            </div>
          </el-col>
        </el-row>

        <!-- 一键打卡按钮 -->
        <div class="check-all-action">
          <el-button
              type="primary"
              @click="checkInAllPlans"
              :loading="isCheckingInAll"
              size="large"
              class="check-all-btn"
          >
            <el-icon v-if="!isCheckingInAll"><Checked /></el-icon>
            {{ isCheckingInAll ? '打卡中...' : '一键全部打卡' }}
          </el-button>
        </div>

        <!-- 计划列表 -->
        <div class="plan-list">
          <div
              class="plan-card"
              v-for="plan in ongoingPlans"
              :key="plan.planId"
          >
            <div class="card-header">
              <div class="plan-icon">
                <el-icon :size="28" color="#6366f1"><Trophy /></el-icon>
              </div>
              <div class="plan-details">
                <h3>{{ plan.planName }}</h3>
                <div class="plan-tags">
                  <el-tag size="small" type="warning" effect="light">
                    <el-icon style="margin-right: 4px;"><Star /></el-icon>
                    {{ plan.type }}
                  </el-tag>
                  <el-tag size="small" type="success" effect="light">
                    <el-icon style="margin-right: 4px;"><CircleCheck /></el-icon>
                    进行中
                  </el-tag>
                </div>
              </div>
            </div>
            <div class="card-footer">
              <div class="plan-stats">
                <div class="stat-item">
                  <span class="label">已打卡</span>
                  <span class="value">{{ plan.checkInTimes || 0 }}次</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item">
                  <span class="label">周期</span>
                  <span class="value">{{ plan.duration || 0 }}周</span>
                </div>
              </div>
              <el-button
                  type="success"
                  @click="checkInSinglePlan(plan.planId)"
                  :loading="checkingInIds.includes(plan.planId)"
                  size="large"
                  round
                  class="check-btn"
              >
                <el-icon v-if="!checkingInIds.includes(plan.planId)"><Checked /></el-icon>
                {{ checkingInIds.includes(plan.planId) ? '打卡中...' : '打卡' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import {
  Checked,
  HomeFilled,
  Document,
  Plus,
  TrendCharts,
  Calendar,
  Star,
  Trophy,
  CircleCheck
} from '@element-plus/icons-vue';
import { getMyPlanList, checkInPlan } from '@/api/fitness';

const router = useRouter();
const ongoingPlans = ref([]);
const isCheckingInAll = ref(false);
const checkingInIds = ref([]);
const completedCount = ref(0);

// 获取今日日期
const today = computed(() => {
  const date = new Date();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${month}/${day}`;
});

/**
 * 返回首页
 */
const goToHome = () => {
  router.push('/user/home');
};

/**
 * 获取用户进行中的健身计划
 */
const fetchOngoingPlans = async () => {
  try {
    const res = await getMyPlanList({
      status: 'ON_GOING',
      current: 1,
      pageSize: 100 // 获取所有计划
    });
    console.log('打卡页面获取到的健身计划:', res);
    if (res.code === 200 && res.data && res.data.records) {
      ongoingPlans.value = res.data.records;
      console.log('进行中的计划数量:', ongoingPlans.value.length);
    } else {
      ongoingPlans.value = [];
      console.log('没有进行中的计划');
    }
  } catch (error) {
    console.error('获取进行中的计划失败：', error);
    ElMessage.error('获取计划失败，请稍后重试');
    ongoingPlans.value = [];
  }
};

/**
 * 为单个计划打卡
 * @param {number} planId - 计划 ID
 */
const checkInSinglePlan = async (planId) => {
  checkingInIds.value.push(planId);
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      completedCount.value++;
      // 从列表中移除已打卡的计划
      ongoingPlans.value = ongoingPlans.value.filter(plan => plan.planId !== planId);
    } else {
      ElMessage.error(res.message || '打卡失败');
    }
  } catch (error) {
    console.error('打卡失败:', error);
    ElMessage.error('打卡失败，请稍后重试');
  } finally {
    checkingInIds.value = checkingInIds.value.filter(id => id !== planId);
  }
};

/**
 * 一键全部打卡
 */
const checkInAllPlans = async () => {
  isCheckingInAll.value = true;
  try {
    // 遍历所有进行中的计划，逐一打卡
    for (const plan of ongoingPlans.value) {
      try {
        await checkInPlan(plan.planId);
        completedCount.value++;
      } catch (error) {
        console.error(`计划 ${plan.planId} 打卡失败:`, error);
      }
    }
    ElMessage.success('所有计划打卡成功！');
    ongoingPlans.value = []; // 清空列表
  } catch (error) {
    console.error('批量打卡失败:', error);
    ElMessage.error('部分计划打卡失败，请检查后重试');
  } finally {
    isCheckingInAll.value = false;
  }
};

onMounted(() => {
  fetchOngoingPlans();
});
</script>

<style scoped lang="scss">
// 全局基础样式
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.checkin-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f3ff 0%, #ede9fe 100%);
  padding: 0;
}

/* 顶部横幅 - 蓝紫色主题 */
.page-banner {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  padding: 50px 20px;
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.3);
  position: relative;
}

.banner-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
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

.banner-text {
  flex: 1;
}

.banner-text h1 {
  font-size: 36px;
  color: white;
  margin: 0 0 8px 0;
  font-weight: 700;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.banner-text p {
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
  font-size: 15px;
}

/* 返回首页按钮 */
.banner-actions {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
}

.home-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.5);
  color: white;
  padding: 10px 20px;
  font-weight: 600;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.home-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: white;
  transform: translateY(-50%) translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 255, 255, 0.3);
}

/* 主要内容区 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

/* 空状态卡片 */
.empty-card {
  background: #fff;
  border-radius: 16px;
  padding: 80px 20px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.empty-icon {
  margin-bottom: 24px;
  opacity: 0.5;
}

.empty-card h2 {
  font-size: 24px;
  color: #4c1d95;
  margin-bottom: 12px;
  font-weight: 600;
}

.empty-card p {
  font-size: 16px;
  color: #6b7280;
  margin-bottom: 32px;
}

.create-btn {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
  padding: 14px 32px;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.4);
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }

  .stat-icon {
    width: 64px;
    height: 64px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #e0e7ff 0%, #ddd6fe 100%);
  }

  .stat-content {
    flex: 1;

    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #6366f1;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 14px;
      color: #6b7280;
    }
  }
}

/* 一键打卡按钮 */
.check-all-action {
  text-align: center;
  margin-bottom: 32px;
}

.check-all-btn {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
  padding: 16px 48px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(99, 102, 241, 0.3);
}

.check-all-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(99, 102, 241, 0.4);
}

/* 计划列表 */
.plan-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

.plan-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }

  .card-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;

    .plan-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      background: linear-gradient(135deg, #e0e7ff 0%, #ddd6fe 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }

    .plan-details {
      flex: 1;

      h3 {
        font-size: 18px;
        font-weight: 600;
        color: #4c1d95;
        margin-bottom: 8px;
      }

      .plan-tags {
        display: flex;
        gap: 8px;
      }
    }
  }

  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 16px;
    border-top: 2px solid #f3f4f6;

    .plan-stats {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-item {
        display: flex;
        flex-direction: column;
        gap: 4px;

        .label {
          font-size: 12px;
          color: #9ca3af;
        }

        .value {
          font-size: 18px;
          font-weight: 600;
          color: #6366f1;
        }
      }

      .stat-divider {
        width: 1px;
        height: 32px;
        background: #e5e7eb;
      }
    }

    .check-btn {
      background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
      border: none;
      padding: 10px 28px;
      font-weight: 600;
      box-shadow: 0 2px 8px rgba(16, 185, 129, 0.3);
    }

    .check-btn:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(16, 185, 129, 0.4);
    }
  }
}

/* 响应式设计 */
@media (max-width: 992px) {
  .banner-content {
    flex-wrap: wrap;
  }

  .banner-actions {
    position: static;
    transform: none;
    width: 100%;
    margin-top: 20px;
    text-align: center;
  }

  .plan-list {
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
    font-size: 26px;
  }

  .banner-actions {
    margin-top: 15px;
  }

  .stat-card {
    margin-bottom: 16px;
  }

  .card-footer {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .check-btn {
    width: 100%;
  }
}
</style>
