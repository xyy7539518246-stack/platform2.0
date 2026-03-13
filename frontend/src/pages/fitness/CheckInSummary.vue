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
    const res = await getMyPlanList({ status: 'DOING' }); // 假设接口支持按状态筛选
    if (res.code === 200) {
      ongoingPlans.value = res.data.list || [];
    }
  } catch (error) {
    console.error('获取进行中的计划失败：', error);
    ElMessage.error('获取计划失败，请稍后重试');
  }
};

/**
 * 为单个计划打卡
 * @param {number} planId - 计划ID
 */
const checkInSinglePlan = async (planId) => {
  checkingInIds.value.push(planId);
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      // 从列表中移除已打卡的计划，或更新其状态
      ongoingPlans.value = ongoingPlans.value.filter(plan => plan.planId !== planId);
    }
  } catch (error) {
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
    const promises = ongoingPlans.value.map(plan => checkInPlan(plan.planId));
    await Promise.all(promises);
    ElMessage.success('所有计划打卡成功！');
    ongoingPlans.value = []; // 清空列表
  } catch (error) {
    ElMessage.error('部分计划打卡失败，请检查后重试');
  } finally {
    isCheckingInAll.value = false;
  }
};

onMounted(() => {
  fetchOngoingPlans();
});
</script>

<style scoped>
.page-title {
  margin-bottom: 20px;
}
.empty-tip {
  text-align: center;
  padding: 40px 0;
}
.plan-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}
.plan-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>