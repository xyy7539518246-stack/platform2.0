<template>
  <div class="container">
    <el-button @click="() => router.push('/exercise/list')" class="mb-md">返回列表</el-button>
    
    <el-card v-if="exerciseDetail" class="detail-card">
      <div class="detail-header">
        <h2>{{ exerciseDetail.actionName }}</h2>
        <div class="tags">
          <el-tag>{{ exerciseDetail.difficulty }}</el-tag>
          <el-tag type="info">{{ exerciseDetail.muscle }}</el-tag>
        </div>
      </div>
      
      <el-row :gutter="20" class="detail-content">
        <el-col :span="12">
          <img :src="exerciseDetail.imgUrl" alt="动作图片" class="action-image" />
        </el-col>
        <el-col :span="12">
          <h3>所需器械</h3>
          <p>{{ exerciseDetail.equipment || '无' }}</p>
          <h3>动作描述</h3>
          <p>{{ exerciseDetail.description }}</p>
          <h3>每小时卡路里消耗</h3>
          <p>{{ exerciseDetail.caloriesPerHour }} kcal</p>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';
// 假设你已经封装了动作相关的API
import { getExerciseDetail } from '@/api/exercise';

const route = useRoute();
const router = useRouter();
const exerciseDetail = ref(null);
const actionId = route.params.actionId;

/**
 * 获取动作详情
 */
const fetchExerciseDetail = async () => {
  try {
    const res = await getExerciseDetail(actionId);
    if (res.code === 200) {
      exerciseDetail.value = res.data;
    }
  } catch (error) {
    console.error('获取动作详情失败：', error);
    ElMessage.error('获取动作详情失败，请返回列表重试');
    router.push('/exercise/list');
  }
};

// 页面加载时获取详情数据
onMounted(() => {
  if (actionId) {
    fetchExerciseDetail();
  } else {
    ElMessage.error('参数错误，缺少动作ID');
    router.push('/exercise/list');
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
.action-image {
  width: 100%;
  border-radius: 8px;
}
.detail-content {
  margin-top: 20px;
}
</style>