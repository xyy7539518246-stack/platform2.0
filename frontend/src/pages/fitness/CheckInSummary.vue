<template>
  <div class="container">
    <h2 class="page-title">今日打卡</h2>

    <div v-if="ongoingPlans.length === 0" class="empty-tip">
      <p>暂无进行中的健身计划，快去创建一个吧！</p>
      <el-button type="primary" @click="$router.push('/fitness/generate')">
        创建新计划
      </el-button>
    </div>

    <div v-else>
      <el-button
          type="primary"
          @click="checkInAllPlans"
          :loading="isCheckingInAll"
          class="mb-md"
      >
        一键全部打卡
      </el-button>

      <div class="plan-list">
        <div
            class="plan-card"
            v-for="plan in ongoingPlans"
            :key="plan.planId"
        >
          <div class="plan-info">
            <h3>{{ plan.planName }}</h3>
            <p>类型：{{ plan.type }}</p>
          </div>
          <el-button
              type="success"
              @click="checkInSinglePlan(plan.planId)"
              :loading="checkingInIds.includes(plan.planId)"
          >
            打卡
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { getMyPlanList, checkInPlan } from '@/api/fitness';

const router = useRouter();
const ongoingPlans = ref([]);
const isCheckingInAll = ref(false);
const checkingInIds = ref([]);

/**
 * 获取用户进行中的健身计划
 */
const fetchOngoingPlans = async () => {
  try {
    const res = await getMyPlanList({ status: 'ON_GOING' }); // 修复：使用正确的状态值 'ON_GOING'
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

.container {
  max-width: 1400px;
  margin: 24px auto;
  padding: 0 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 24px;
}

.mb-md {
  margin-bottom: 16px;
}

// 空状态样式
.empty-tip {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

  p {
    font-size: 16px;
    color: #6c757d;
    margin-bottom: 20px;
  }
}

// 计划列表样式
.plan-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.plan-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }

  .plan-info h3 {
    font-size: 18px;
    font-weight: 600;
    color: #2c3e50;
    margin-bottom: 4px;
  }

  .plan-info p {
    font-size: 14px;
    color: #6c757d;
  }

  :deep(.el-button--success) {
    border-radius: 6px;
    padding: 8px 20px;
    font-weight: 500;
  }
}

// 按钮样式
:deep(.el-button--primary) {
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 500;
  background: linear-gradient(135deg, #646cff 0%, #7a83ff 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.3);
}
</style>