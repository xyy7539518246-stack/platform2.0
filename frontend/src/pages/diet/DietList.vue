<template>
  <div class="diet-list-page">
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Food /></el-icon>
        </div>
        <div class="banner-text">
          <h1>饮食计划库</h1>
          <p>浏览所有饮食计划，找到适合你的营养方案</p>
        </div>
        <div class="banner-actions">
          <el-button @click="goToHome" class="home-btn" round>
            <el-icon><HomeFilled /></el-icon>
            返回首页
          </el-button>
        </div>
      </div>
    </div>

    <div class="main-content">
      <el-card class="search-card" shadow="hover">
        <div class="search-bar">
          <el-input
              v-model="searchQuery"
              placeholder="搜索饮食计划名称"
              clearable
              @keyup.enter="fetchDietList"
              class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select
              v-model="mealTypeFilter"
              placeholder="餐食类型"
              clearable
              @change="fetchDietList"
              class="filter-select"
          >
            <el-option label="全部" value="" />
            <el-option label="早餐" value="早餐" />
            <el-option label="午餐" value="午餐" />
            <el-option label="晚餐" value="晚餐" />
            <el-option label="加餐" value="加餐" />
          </el-select>

          <el-select
              v-model="fitnessPlanIdFilter"
              placeholder="关联健身计划"
              clearable
              @change="fetchDietList"
              class="filter-select"
          >
            <el-option label="全部" value="" />
            <el-option
                v-for="plan in userFitnessPlans"
                :key="plan.planId"
                :label="plan.planName"
                :value="plan.planId"
            />
          </el-select>

          <el-button type="primary" @click="fetchDietList" class="search-btn">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </el-card>

      <el-card class="table-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span class="header-title">
              <el-icon><List /></el-icon>
              饮食计划列表
            </span>
            <el-tag type="info" effect="plain">
              共 {{ total }} 个计划
            </el-tag>
          </div>
        </template>

        <el-table
            v-loading="loading"
            :data="dietList"
            style="width: 100%"
            :header-cell-style="{ background: '#fff5f3', color: '#333' }"
            :cell-style="{ padding: '12px 0' }"
            highlight-current-row
        >
          <el-table-column prop="planName" label="计划名称" min-width="180">
            <template #default="scope">
              <span class="diet-name">{{ scope.row.planName || scope.row.dietName }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="mealType" label="餐食类型" width="120">
            <template #default="scope">
              <el-tag size="small" effect="light" type="success">
                <el-icon style="margin-right: 4px;"><Clock /></el-icon>
                {{ scope.row.mealType }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="calories" label="热量值" width="120">
            <template #default="scope">
              <el-tag size="small" type="warning" effect="light">
                <el-icon style="margin-right: 4px;"><Food /></el-icon>
                {{ scope.row.calories }} 大卡
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="fitnessPlanName" label="关联健身计划" min-width="150">
            <template #default="scope">
              <span class="fitness-plan-name">
                {{ scope.row.fitnessPlanName || '未关联' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="scope">
              <el-button
                  type="primary"
                  size="small"
                  @click="toDetail(scope.row.dietId)"
                  class="view-btn"
                  round
              >
                <el-icon><View /></el-icon>
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="total > 0" class="pagination-container">
          <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="total"
              background
          />
        </div>

        <el-empty v-else description="暂无数据" :image-size="200" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import {
  Food,
  Search,
  List,
  Clock,
  View,
  HomeFilled
} from '@element-plus/icons-vue';
import { getDietPlanList } from '@/api/dietPlan';
import { getMyPlanList } from '@/api/fitness';

const router = useRouter();
const dietList = ref([]);
const userFitnessPlans = ref([]);
const searchQuery = ref('');
const mealTypeFilter = ref('');
const fitnessPlanIdFilter = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(false);

const fetchUserFitnessPlans = async () => {
  try {
    const res = await getMyPlanList();
    if (res.code === 200) {
      userFitnessPlans.value = res.data?.records || res.data?.list || [];
    }
  } catch (error) {
    console.error('获取用户健身计划失败：', error);
  }
};

const fetchDietList = async () => {
  loading.value = true;
  try {
    const res = await getDietPlanList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      dietName: searchQuery.value,
      mealType: mealTypeFilter.value,
      fitnessPlanId: fitnessPlanIdFilter.value
    });

    console.log('饮食列表响应:', res);

    if (res.code === 200) {
      dietList.value = res.data?.records || res.data?.list || [];
      total.value = res.data?.total || 0;

      console.log('饮食列表:', dietList.value);
      console.log('总数:', total.value);
    } else {
      ElMessage.error('获取饮食计划列表失败');
    }
  } catch (error) {
    console.error('获取饮食计划列表失败：', error);
    ElMessage.error('获取饮食计划列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const toDetail = (dietId) => {
  console.log('跳转饮食详情，ID:', dietId);
  router.push(`/diet/detail/${dietId}`);
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1;
  fetchDietList();
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchDietList();
};

// 返回首页
const goToHome = () => {
  router.push('/user/home');
};

onMounted(() => {
  fetchUserFitnessPlans();
  fetchDietList();
});
</script>

<style scoped>
.diet-list-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #fdf6f5 0%, #fff5f3 100%);
  padding: 0;
}

.page-banner {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  padding: 40px 20px;
  box-shadow: 0 4px 20px rgba(46, 204, 113, 0.3);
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
  width: 80px;
  height: 80px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  backdrop-filter: blur(10px);
}

.banner-text {
  flex: 1;
}

.banner-text h1 {
  font-size: 32px;
  color: white;
  margin: 0 0 8px 0;
  font-weight: 700;
  letter-spacing: 1px;
}

.banner-text p {
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
  font-size: 14px;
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

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

.search-bar {
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  flex: 1;
  min-width: 200px;
}

.filter-select {
  width: 150px;
}

.search-btn {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  border: none;
  padding: 10px 24px;
  font-weight: 600;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.4);
}

.table-card {
  border-radius: 12px;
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
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.header-title .el-icon {
  color: #2ecc71;
  font-size: 18px;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  font-weight: 600;
  color: #333;
}

:deep(.el-table__row:hover) {
  background-color: #f9fff9 !important;
}

.diet-name {
  font-weight: 500;
  color: #333;
}

.fitness-plan-name {
  color: #666;
  font-size: 13px;
}

.view-btn {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  border: none;
  padding: 6px 16px;
  font-size: 13px;
}

.view-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(46, 204, 113, 0.3);
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding-top: 20px;
}

:deep(.el-pagination) {
  --el-pagination-hover-color: #2ecc71;
  --el-pagination-button-color: #2ecc71;
}

:deep(.el-pagination.is-background .el-pager li:not(.disabled).active) {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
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
    width: 60px;
    height: 60px;
  }

  .banner-text h1 {
    font-size: 24px;
  }

  .banner-actions {
    margin-top: 15px;
  }
}
</style>
