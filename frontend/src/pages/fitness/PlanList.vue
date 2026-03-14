<template>
  <div class="plan-list-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Trophy /></el-icon>
        </div>
        <div class="banner-text">
          <h1>我的健身计划</h1>
          <p>记录每一次训练，见证更好的自己</p>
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
      <el-card class="table-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="header-title">
              <el-icon><List /></el-icon>
              <span>计划列表</span>
            </div>
            <el-button type="primary" @click="toGenerate" class="add-btn">
              <el-icon><Plus /></el-icon>
              新建计划
            </el-button>
          </div>
        </template>

        <el-table
            :data="planList"            style="width: 100%"
            :header-cell-style="{ background: '#f0f8ff', color: '#333' }"
            :cell-style="{ padding: '12px 0' }"
            highlight-current-row
            v-loading="loading"
        >
          <el-table-column prop="planName" label="计划名称" min-width="180">
            <template #default="scope">
              <div class="plan-name-cell">
                <el-icon :size="18" color="#409EFF"><Document /></el-icon>
                <span class="plan-name">{{ scope.row.planName }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="type" label="计划类型" width="140">
            <template #default="scope">
              <el-tag
                  size="small"
                  :type="scope.row.type === '增肌' ? 'warning' : scope.row.type === '减脂' ? 'success' : 'info'"
                  effect="light"
                  round
              >
                <el-icon style="margin-right: 4px;"><Star /></el-icon>
                {{ scope.row.type }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag
                  size="small"
                  :type="scope.row.status === 'DOING' ? 'success' : 'info'"
                  effect="light"
                  round
              >
                {{ scope.row.status === 'DOING' ? '进行中' : scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="打卡进度" width="160">
            <template #default="scope">
              <div class="check-in-progress">
                <el-progress
                    :percentage="getCheckInPercentage(scope.row)"
                    :stroke-width="16"
                    :color="getProgressColor(scope.row)"
                    :format="(percentage) => getCheckInText(scope.row)"
                    class="progress-bar"
                />
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="scope">
              <div class="time-cell">
                <el-icon :size="16" color="#909399"><Clock /></el-icon>
                <span class="time-text">{{ formatTime(scope.row.createTime) }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="220" fixed="right" align="center">
            <template #default="scope">
              <div class="action-buttons">
                <el-button
                    type="primary"
                    size="small"
                    @click="toDetail(scope.row.planId)"
                    class="view-btn"
                    round
                >
                  <el-icon><View /></el-icon>
                  详情
                </el-button>
                <el-button
                    type="success"
                    size="small"
                    @click="handleCheckIn(scope.row.planId)"
                    v-if="scope.row.status === 'DOING'"
                    :loading="checkingInIds.includes(scope.row.planId)"
                    class="checkin-btn"
                    round
                >
                  <el-icon><Checked /></el-icon>
                  打卡
                </el-button>
                <el-button
                    type="danger"
                    size="small"
                    @click="handleDelete(scope.row.planId)"
                    class="delete-btn"
                    round
                >
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="planList.length === 0" description="暂无健身计划，快去创建一个吧" :image-size="200" />
        <!-- 分页组件 -->
        <div class="pagination-container">
          <el-pagination
              v-model:current-page="pagination.pageNum"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="pagination.total"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRouter } from 'vue-router';
import {
  Trophy,
  List,
  Plus,
  Document,
  Star,
  Clock,
  View,
  Checked,
  Delete,
  HomeFilled
} from '@element-plus/icons-vue';
import { getMyPlanList, deletePlan, checkInPlan } from '@/api/fitness';

const router = useRouter();
const planList = ref([]);
const checkingInIds = ref([]);
const loading = ref(false);

// 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
});

// 获取打卡百分比
const getCheckInPercentage = (row) => {
  const checkInTimes = row.checkInTimes || 0;
  const duration = row.duration || 30;
  return Math.min((checkInTimes / duration) * 100, 100);
};

// 获取进度条颜色
const getProgressColor = (row) => {
  const percentage = getCheckInPercentage(row);
  if (percentage < 30) return '#67c23a';
  if (percentage < 70) return '#e6a23c';
  return '#f56c6c';
};

// 获取打卡文本
const getCheckInText = (row) => {
  const checkInTimes = row.checkInTimes || 0;
  const duration = row.duration || 1;
  return `${checkInTimes}/${duration}周`;
};

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-';
  const date = new Date(time);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}`;
};

// 获取计划列表
const fetchPlanList = async () => {
  loading.value = true;
  try {
    const res = await getMyPlanList({
      current: pagination.pageNum,
      pageSize: pagination.pageSize,
      status: 'ON_GOING' // 只显示进行中的计划
    });
    if (res.code === 200) {
      planList.value = res.data?.records || [];
      pagination.total = res.data?.total || 0;
      console.log('计划列表:', planList.value);
    }
  } catch (error) {
    console.error('获取计划列表失败：', error);
    ElMessage.error('获取计划列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

// 分页变化处理
const handleSizeChange = (size) => {
  pagination.pageSize = size;
  pagination.pageNum = 1;
  fetchPlanList();
};

const handlePageChange = (page) => {
  pagination.pageNum = page;
  fetchPlanList();
};


// 删除计划
const handleDelete = async (planId) => {
  try {
    await ElMessageBox.confirm('确定要删除该计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    const res = await deletePlan(planId);
    if (res.code === 200) {
      ElMessage.success('删除成功');
      fetchPlanList();
    }
  } catch (error) {
    // 取消删除不提示
  }
};

// 为单个计划打卡
const handleCheckIn = async (planId) => {
  checkingInIds.value.push(planId);
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      fetchPlanList();
    }
  } catch (error) {
    ElMessage.error('今日已打卡或打卡失败，请稍后重试');
  } finally {
    checkingInIds.value = checkingInIds.value.filter(id => id !== planId);
  }
};

// 跳转生成页
const toGenerate = () => {
  router.push('/fitness/generate');
};

// 跳转详情页
const toDetail = (planId) => {
  router.push(`/fitness/detail/${planId}`);
};

// 返回首页
const goToHome = () => {
  router.push('/user/home');
};

onMounted(() => {
  fetchPlanList();
});
</script>

<style scoped>
/* 页面整体布局 */
.plan-list-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f2ff 100%);
  padding: 0;
}

/* 顶部横幅 - 蓝色主题 */
.page-banner {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  padding: 50px 20px;
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.3);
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

.table-card {
  border-radius: 16px;
  border: none;
  overflow: hidden;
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

.add-btn {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  border: none;
  padding: 10px 24px;
  font-weight: 600;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

/* 表格样式 */
:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  font-weight: 600;
  color: #333;
}

:deep(.el-table__row:hover) {
  background-color: #f0f8ff !important;
}

/* 计划名称单元格 */
.plan-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.plan-name {
  font-weight: 500;
  color: #333;
}

/* 时间单元格 */
.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-text {
  color: #666;
  font-size: 13px;
}

/* 打卡进度 */
.check-in-progress {
  padding: 4px 0;
}

.progress-bar {
  width: 100%;
}


/* 分页容器 */
.pagination-container {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: wrap;
}

.view-btn {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  border: none;
  padding: 6px 14px;
  font-size: 13px;
}

.view-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.checkin-btn {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
  padding: 6px 14px;
  font-size: 13px;
}

.checkin-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.3);
}

.delete-btn {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  border: none;
  padding: 6px 14px;
  font-size: 13px;
}

.delete-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.3);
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
