<template>
  <div class="container">
    <el-button @click="() => router.push('/diet/list')" class="mb-md">返回列表</el-button>
    
    <el-card v-if="dietDetail" class="detail-card">
      <div class="detail-header">
        <h2>{{ dietDetail.planName }}</h2>
        <div class="tags">
          <el-tag>{{ dietDetail.mealType }}</el-tag>
          <el-tag type="info">{{ dietDetail.calories }} kcal</el-tag>
        </div>
      </div>
      
      <div class="detail-content">
        <h3>食材详情</h3>
        <p>{{ dietDetail.ingredients }}</p>
        <h3>关联健身计划</h3>
        <p>{{ dietDetail.fitnessPlanName || '无' }}</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';
// 导入队友的API函数
import { getDietPlanDetail } from '@/api/diet';

const route = useRoute();
const router = useRouter();
const dietDetail = ref(null);
const dietId = route.params.dietId;

/**
 * 获取饮食计划详情
 */
const fetchDietDetail = async () => {
  try {
    const res = await getDietPlanDetail(dietId);
    if (res.code === 200) {
      dietDetail.value = res.data;
    }
  } catch (error) {
    console.error('获取饮食计划详情失败：', error);
    ElMessage.error('获取饮食计划详情失败，请返回列表重试');
    router.push('/diet/list');
  }
};

// 页面加载时获取详情数据
onMounted(() => {
  if (dietId) {
    fetchDietDetail();
  } else {
    ElMessage.error('参数错误，缺少饮食计划ID');
    router.push('/diet/list');
  }
});
</script>

<style scoped>
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.tags {
  display: flex;
  gap: 10px;
}
.detail-content {
  margin-top: 20px;
}
</style>