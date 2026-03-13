<template>
  <div class="container">
    <h2 class="mb-md">按肌群筛选动作</h2>
    
    <el-select v-model="selectedMuscle" placeholder="请选择目标肌群" @change="fetchExercisesByMuscle" class="mb-md" style="width: 300px;">
      <el-option label="胸肌" value="胸肌" />
      <el-option label="背部" value="背部" />
      <el-option label="腿部" value="腿部" />
      <el-option label="肩部" value="肩部" />
      <el-option label="手臂" value="手臂" />
      <!-- 添加更多肌群选项 -->
    </el-select>

    <el-card v-if="exerciseList.length > 0" class="mb-md">
      <el-table :data="exerciseList" border stripe style="width: 100%">
        <el-table-column prop="actionName" label="动作名称" />
        <el-table-column prop="difficulty" label="难度" />
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="primary" size="small" @click="toDetail(scope.row.actionId)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <p v-else class="no-data">请选择一个肌群查看相关动作</p>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
// 假设你已经封装了动作相关的API
import { getExerciseActionByMuscle } from '@/api/exerciseAction';

const router = useRouter();
const selectedMuscle = ref('');
const exerciseList = ref([]);

/**
 * 根据肌群获取动作列表
 */
const fetchExercisesByMuscle = async () => {
  if (!selectedMuscle.value) return;
  
  try {
    const res = await getExerciseActionByMuscle(selectedMuscle.value);
    if (res.code === 200) {
      exerciseList.value = res.data;
    }
  } catch (error) {
    console.error('按肌群获取动作失败：', error);
    ElMessage.error('获取动作失败，请稍后重试');
  }
};

/**
 * 跳转到动作详情页
 * @param {number} actionId - 动作ID
 */
const toDetail = (actionId) => {
  router.push(`/exercise/detail/${actionId}`);
};
</script>

<style scoped>
.no-data {
  text-align: center;
  padding: 40px;
  color: #999;
}
</style>