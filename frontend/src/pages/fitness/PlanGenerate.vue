<template>
  <div class="plan-generate-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Trophy /></el-icon>
        </div>
        <div class="banner-text">
          <h1>个性化健身计划生成</h1>
          <p>AI 智能定制，打造专属你的训练方案</p>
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
      <el-row :gutter="20">
        <!-- 左侧：表单区域 -->
        <el-col :span="16">
          <el-card class="form-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <el-icon><Document /></el-icon>
                  <span>计划配置</span>
                </div>
                <el-tag type="primary" effect="dark" round>3 步完成</el-tag>
              </div>
            </template>

            <div class="steps-container">
              <div class="step-item" :class="{ active: form.goal }">
                <div class="step-number">1</div>
                <div class="step-text">选择目标</div>
              </div>
              <div class="step-line"></div>
              <div class="step-item" :class="{ active: form.equipment.length > 0 }">
                <div class="step-number">2</div>
                <div class="step-text">选择器械</div>
              </div>
              <div class="step-line"></div>
              <div class="step-item" :class="{ active: form.frequency }">
                <div class="step-number">3</div>
                <div class="step-text">设置频率</div>
              </div>
            </div>

            <el-form
                ref="formRef"
                :model="form"
                :rules="formRules"
                label-width="120px"
                class="generate-form"
            >
              <el-form-item label="健身目标" prop="goal">
                <el-radio-group v-model="form.goal" class="goal-radio">
                  <el-radio-button label="FAT_LOSS" value="FAT_LOSS">
                    <div class="radio-content">
                      <el-icon :size="24" color="#67c23a"><TrendCharts /></el-icon>
                      <div>
                        <div class="radio-title">减脂</div>
                        <div class="radio-desc">燃烧脂肪</div>
                      </div>
                    </div>
                  </el-radio-button>
                  <el-radio-button label="MUSCLE_GAIN" value="MUSCLE_GAIN">
                    <div class="radio-content">
                      <el-icon :size="24" color="#e6a23c"><Trophy /></el-icon>
                      <div>
                        <div class="radio-title">增肌</div>
                        <div class="radio-desc">增加肌肉</div>
                      </div>
                    </div>
                  </el-radio-button>
                  <el-radio-button label="SHAPING" value="SHAPING">
                    <div class="radio-content">
                      <el-icon :size="24" color="#409EFF"><Star /></el-icon>
                      <div>
                        <div class="radio-title">塑形</div>
                        <div class="radio-desc">雕刻线条</div>
                      </div>
                    </div>
                  </el-radio-button>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="偏好器械" prop="equipment">
                <div class="equipment-tags">
                  <el-tag
                      v-for="item in equipmentOptions"
                      :key="item.value"
                      :type="form.equipment.includes(item.value) ? 'primary' : 'info'"
                      :effect="form.equipment.includes(item.value) ? 'dark' : 'plain'"
                      size="large"
                      round
                      class="equipment-tag"
                      @click="toggleEquipment(item.value)"
                  >
                    <el-icon style="margin-right: 6px;"><Grid /></el-icon>
                    {{ item.label }}
                  </el-tag>
                </div>
              </el-form-item>

              <el-form-item label="训练频率" prop="frequency">
                <el-slider
                    v-model="frequencyValue"
                    :min="1"
                    :max="7"
                    :step="1"
                    :marks="frequencyMarks"
                    :format-tooltip="formatFrequency"
                    class="frequency-slider"
                    @change="onFrequencyChange"
                />
              </el-form-item>

              <el-form-item>
                <el-button
                    type="primary"
                    @click="handleGenerate"
                    :loading="loading"
                    size="large"
                    class="generate-btn"
                >
                  <el-icon v-if="!loading" class="btn-icon"><MagicStick /></el-icon>
                  <span>{{ loading ? '智能生成中...' : '立即生成专属计划' }}</span>
                </el-button>
                <div class="tips-text">
                  <el-icon><InfoFilled /></el-icon>
                  每日限生成 3 次，请合理使用
                </div>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <!-- 右侧：说明区域 -->
        <el-col :span="8">
          <el-card class="info-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon><Lightning /></el-icon>
                <span>快速指南</span>
              </div>
            </template>

            <div class="info-content">
              <div class="info-item">
                <div class="info-icon">
                  <el-icon :size="24"><TrendCharts /></el-icon>
                </div>
                <div class="info-text">
                  <h4>减脂目标</h4>
                  <p>适合体重较大、体脂较高的用户，以有氧运动为主</p>
                </div>
              </div>

              <div class="info-item">
                <div class="info-icon">
                  <el-icon :size="24"><Trophy /></el-icon>
                </div>
                <div class="info-text">
                  <h4>增肌目标</h4>
                  <p>适合偏瘦、想增加肌肉量的用户，以力量训练为主</p>
                </div>
              </div>

              <div class="info-item">
                <div class="info-icon">
                  <el-icon :size="24"><Star /></el-icon>
                </div>
                <div class="info-text">
                  <h4>塑形目标</h4>
                  <p>适合体重正常、想优化身体线条的用户</p>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="recommend-section">
              <h4><el-icon><StarFilled /></el-icon> 热门推荐</h4>
              <div class="recommend-tags">
                <el-tag size="small" type="warning" effect="light">新手入门</el-tag>
                <el-tag size="small" type="success" effect="light">高效燃脂</el-tag>
                <el-tag size="small" type="primary" effect="light">家庭训练</el-tag>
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
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import {
  Trophy,
  Document,
  TrendCharts,
  Star,
  StarFilled,
  Grid,
  MagicStick,
  InfoFilled,
  Lightning,
  Bell,
  Warning,
  CircleCheck,
  Food,
  Moon,
  HomeFilled
} from '@element-plus/icons-vue';
import { generateFitnessPlan } from '@/api/fitness';

const router = useRouter();
const formRef = ref(null);
const loading = ref(false);
const frequencyValue = ref(3);

// 表单数据
const form = ref({
  goal: '',
  equipment: [],
  frequency: ''
});

// 器械选项
const equipmentOptions = ref([
  { label: '哑铃', value: 'DUMBBELL' },
  { label: '杠铃', value: 'BARBELL' },
  { label: '自重', value: 'BODY_WEIGHT' }
]);

// 频率标记
const frequencyMarks = {
  1: '1 次',
  3: '3 次',
  5: '5 次',
  7: '每天'
};

// 表单验证规则
const formRules = ref({
  goal: [
    { required: true, message: '请选择健身目标', trigger: 'change' }
  ],
  frequency: [
    { required: true, message: '请选择训练频率', trigger: 'change' }
  ]
});

// 返回首页
const goToHome = () => {
  router.push('/user/home');
};
// 切换器械
const toggleEquipment = (value) => {
  const index = form.value.equipment.indexOf(value);
  if (index > -1) {
    form.value.equipment.splice(index, 1);
  } else {
    form.value.equipment.push(value);
  }
};

// 频率变化
const onFrequencyChange = (val) => {
  form.value.frequency = val.toString();
};

// 格式化频率提示
const formatFrequency = (val) => {
  return `${val}次/周`;
};

// 健身目标映射为计划类型
const goalToPlanTypeMap = {
  'FAT_LOSS': '减脂计划',
  'MUSCLE_GAIN': '增肌计划',
  'SHAPING': '塑形计划'
};

// 检查生成次数
const canGeneratePlan = () => {
  const today = new Date().toLocaleDateString();
  const record = JSON.parse(localStorage.getItem('planGenerateRecord') || '{}');

  if (record.date !== today || (record.count || 0) < 3) {
    return true;
  }
  return false;
};

// 更新生成记录
const updateGenerateRecord = () => {
  const today = new Date().toLocaleDateString();
  const record = JSON.parse(localStorage.getItem('planGenerateRecord') || '{}');

  if (record.date !== today) {
    record.date = today;
    record.count = 1;
  } else {
    record.count = (record.count || 0) + 1;
  }

  localStorage.setItem('planGenerateRecord', JSON.stringify(record));
};

// 生成计划
const handleGenerate = async () => {
  if (!canGeneratePlan()) {
    ElMessage.warning('今日生成计划次数已达上限（3 次），请明天再试！');
    return;
  }

  try {
    await formRef.value.validate();
    loading.value = true;

    const submitData = {
      planType: goalToPlanTypeMap[form.value.goal] || '通用计划',
      preferredEquipment: form.value.equipment && form.value.equipment.length > 0
          ? form.value.equipment.join(',')
          : '',
      trainingDaysPerWeek: form.value.frequency ? parseInt(form.value.frequency) : null
    };

    console.log('提交的数据:', submitData);

    const res = await generateFitnessPlan(submitData);
    if (res.code === 200) {
      ElMessage.success('计划生成成功！');
      updateGenerateRecord();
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

<style scoped>
/* 页面整体布局 */
.plan-generate-page {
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

/* 卡片通用样式 */
.form-card, .info-card, .tips-card {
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

/* 步骤条 */
.steps-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 0 30px;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f2ff 100%);
  border-radius: 12px;
  padding: 20px;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #dcdfe6;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 18px;
  transition: all 0.3s ease;
}

.step-text {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.step-item.active .step-number {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.step-item.active .step-text {
  color: #409EFF;
  font-weight: 600;
}

.step-line {
  flex: 1;
  height: 2px;
  background: #dcdfe6;
  margin: 0 10px;
}

/* 表单样式 */
.generate-form {
  padding: 10px 0;
}

:deep(.el-form-item__label) {
  font-weight: 600;
  color: #495057;
  font-size: 15px;
}

/* 目标单选 */
.goal-radio {
  width: 100%;
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

:deep(.el-radio-button) {
  flex: 1;
  margin: 0;
}

:deep(.el-radio-button__inner) {
  border-radius: 12px !important;
  border: 2px solid #e4e7ed !important;
  padding: 16px !important;
  width: 100% !important;
  text-align: left !important;
  transition: all 0.3s ease !important;
  background: #f5f7fa !important;
  display: flex;
  align-items: center;
}

:deep(.el-radio-button.is-active .el-radio-button__inner) {
  border-color: #409EFF !important;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%) !important;
}

.radio-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.radio-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.radio-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 器械标签 */
.equipment-tags {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.equipment-tag {
  padding: 12px 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 15px;
}

.equipment-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

/* 频率滑块 */
.frequency-slider {
  width: 100%;
  padding: 20px 0;
}

:deep(.el-slider__bar) {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
}

:deep(.el-slider__button) {
  border-color: #409EFF;
}

/* 生成按钮 */
.generate-btn {
  width: 100%;
  height: 56px;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  border: none;
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.generate-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.4);
}

.btn-icon {
  animation: rotate 2s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.tips-text {
  margin-top: 12px;
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 6px;
  justify-content: center;
}

/* 信息卡片 */
.info-content {
  padding: 10px 0;
}

.info-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f2ff 100%);
  border-radius: 12px;
  border-left: 4px solid #409EFF;
}

.info-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.info-text h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.info-text p {
  margin: 0;
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}

/* 推荐区域 */
.recommend-section h4 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.recommend-section h4 .el-icon {
  color: #e6a23c;
}

.recommend-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 提示列表 */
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

  .steps-container {
    flex-direction: column;
    gap: 20px;
  }

  .step-line {
    width: 2px;
    height: 30px;
    margin: 10px 0;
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

  :deep(.el-radio-button__inner) {
    width: 100% !important;
    margin: 8px 0 !important;
  }
}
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
}
</style>
