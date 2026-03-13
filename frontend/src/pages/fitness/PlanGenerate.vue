<template>
  <div class="container">
    <h2 class="mb-lg">个性化健身计划生成</h2>
    <el-card class="card">
      <el-form ref="formRef" :model="form" label-width="120px" class="generate-form">
        <el-form-item label="健身目标" prop="goal" required>
          <el-select v-model="form.goal" placeholder="请选择目标">
            <el-option label="减脂" value="FAT_LOSS" />
            <el-option label="增肌" value="MUSCLE_GAIN" />
            <el-option label="塑形" value="SHAPING" />
          </el-select>
        </el-form-item>
        <el-form-item label="偏好器械" prop="equipment">
          <el-select v-model="form.equipment" multiple placeholder="可选">
            <el-option label="哑铃" value="DUMBBELL" />
            <el-option label="杠铃" value="BARBELL" />
            <el-option label="自重" value="BODY_WEIGHT" />
          </el-select>
        </el-form-item>
        <el-form-item label="训练频率" prop="frequency" required>
          <el-select v-model="form.frequency" placeholder="请选择">
            <el-option label="3次/周" value="3" />
            <el-option label="4次/周" value="4" />
            <el-option label="5次/周" value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <!-- 修正：loading前加冒号（v-bind） -->
          <el-button type="primary" @click="handleGenerate" :loading="loading">
            立即生成计划
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { generateFitnessPlan } from '@/api/fitness';

const router = useRouter();
const formRef = ref(null);
const loading = ref(false);

// 表单数据
const form = ref({
  goal: '',
  equipment: [],
  frequency: ''
});

/**
 * 检查用户今日生成计划的次数是否已达上限
 * @returns {boolean} 是否可以生成
 */
const canGeneratePlan = () => {
  const today = new Date().toLocaleDateString(); // 获取今日日期（如 "2024/3/14"）
  const record = JSON.parse(localStorage.getItem('planGenerateRecord') || '{}');
  
  // 如果记录的日期不是今天，或者今日次数小于3，则可以生成
  if (record.date !== today || (record.count || 0) < 3) {
    return true;
  }
  return false;
};

/**
 * 更新用户今日生成计划的次数记录
 */
const updateGenerateRecord = () => {
  const today = new Date().toLocaleDateString();
  const record = JSON.parse(localStorage.getItem('planGenerateRecord') || '{}');
  
  if (record.date !== today) {
    // 如果是新的一天，重置计数
    record.date = today;
    record.count = 1;
  } else {
    // 否则计数加1
    record.count = (record.count || 0) + 1;
  }
  
  localStorage.setItem('planGenerateRecord', JSON.stringify(record));
};

// 生成计划
const handleGenerate = async () => {
  // 首先检查次数限制
  if (!canGeneratePlan()) {
    ElMessage.warning('今日生成计划次数已达上限（3次），请明天再试！');
    return;
  }

  try {
    await formRef.value.validate();
    loading.value = true;
    const res = await generateFitnessPlan(form.value);
    if (res.code === 200) {
      ElMessage.success('计划生成成功！');
      updateGenerateRecord(); // 更新生成次数记录
      router.push('/fitness/list');
    } else {
      ElMessage.error(res.message || '生成失败');
    }
  } catch (error) {
    console.error('生成计划出错：', error);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped lang="scss">
.generate-form {
  max-width: 600px;
  margin: 0 auto;
}
</style>