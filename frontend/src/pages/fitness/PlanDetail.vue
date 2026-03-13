<template>
  <div class="container">
    <div class="detail-header mb-md">
      <el-button @click="() => router.push('/fitness/list')">返回列表</el-button>
      <h2>{{ planDetail.planName }}</h2>
      <el-tag>{{ planDetail.type }}</el-tag>
      <el-tag type="success">{{ planDetail.status }}</el-tag>
      
      <!-- 打卡按钮：仅当状态为进行中时显示 -->
      <el-button 
        type="success" 
        round 
        v-if="planDetail.status === 'DOING'"
        @click="handleCheckIn"
        class="mt-sm"
      >
        今日打卡
      </el-button>
    </div>

    <el-row :gutter="20">
      <!-- 左侧：动作计划 -->
      <el-col :span="14">
        <el-card title="训练动作计划" class="mb-lg">
          <div v-for="(action, index) in planDetail.actionList" :key="index" class="action-item mb-sm">
            <!-- 将动作名称改为可点击的链接 -->
            <h4 
              @click="toExerciseDetail(action.actionId)" 
              style="cursor: pointer; color: #409eff;"
            >
              {{ index + 1 }}. {{ action.actionName }}
            </h4>
            <p>组数：{{ action.sets }} | 次数：{{ action.reps }}</p>
            <p>备注：{{ action.notes || '无' }}</p>
            <el-divider />
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：饮食计划 -->
      <el-col :span="10">
        <el-card title="饮食计划" class="mb-lg">
          <div v-for="(diet, index) in planDetail.dietPlanList" :key="index" class="diet-item mb-sm">
            <!-- 将饮食计划名称改为可点击的链接 -->
            <h4 
              @click="toDietDetail(diet.dietId)" 
              style="cursor: pointer; color: #409eff;"
            >
              {{ diet.planName }}
            </h4>
            <p>食材：{{ diet.ingredients }}</p>
            <p>热量：{{ diet.calories }} kcal</p>
            <el-divider />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';
import { getPlanDetail, checkInPlan } from '@/api/fitness';

const route = useRoute();
const router = useRouter();
const planDetail = ref({});
const planId = route.params.planId;

// 获取计划详情
const fetchPlanDetail = async () => {
  try {
    const res = await getPlanDetail(planId);
    if (res.code === 200) {
      planDetail.value = res.data;
    }
  } catch (error) {
    console.error('获取详情失败：', error);
    ElMessage.error('获取计划详情失败，请返回列表重试');
  }
};

// 打卡功能
const handleCheckIn = async () => {
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      fetchPlanDetail();
    }
  } catch (error) {
    ElMessage.error('今日已打卡或打卡失败');
  }
};

/**
 * 跳转到健身动作详情页
 * @param {number} actionId - 动作ID
 */
const toExerciseDetail = (actionId) => {
  router.push(`/exercise/detail/${actionId}`);
};

/**
 * 跳转到饮食计划详情页
 * @param {number} dietId - 饮食计划ID
 */
const toDietDetail = (dietId) => {
  router.push(`/diet/detail/${dietId}`);
};

onMounted(() => {
  if (planId) {
    fetchPlanDetail();
  } else {
    ElMessage.error('参数错误');
    router.push('/fitness/list');
  }
});
</script>