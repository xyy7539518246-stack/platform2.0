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

// 生成计划
const handleGenerate = async () => {
  try {
    await formRef.value.validate();
    loading.value = true;
    const res = await generateFitnessPlan(form.value);
    if (res.code === 200) {
      ElMessage.success('计划生成成功！');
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