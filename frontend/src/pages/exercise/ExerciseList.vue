<template>
  <div class="exercise-list-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-content">
        <div class="banner-icon">
          <el-icon :size="48"><Trophy /></el-icon>
        </div>
        <div class="banner-text">
          <h1>动作库</h1>
          <p>浏览所有健身动作，找到适合你的训练动作</p>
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
      <!-- 搜索筛选栏 -->
      <el-card class="search-card" shadow="hover">
        <div class="search-bar">
          <el-input
              v-model="searchQuery"
              placeholder="搜索动作名称"
              clearable
              @keyup.enter="fetchExerciseList"
              class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select
              v-model="muscleFilter"
              placeholder="目标肌群"
              clearable
              @change="fetchExerciseList"
              class="filter-select"
          >
            <el-option label="全部" value="" />
            <el-option label="胸肌" value="胸肌" />
            <el-option label="背部" value="背部" />
            <el-option label="腿部" value="腿部" />
            <el-option label="肩部" value="肩部" />
            <el-option label="手臂" value="手臂" />
            <el-option label="核心" value="核心" />
            <el-option label="臀部" value="臀部" />
          </el-select>

          <el-select
              v-model="difficultyFilter"
              placeholder="难度等级"
              clearable
              @change="fetchExerciseList"
              class="filter-select"
          >
            <el-option label="全部" value="" />
            <el-option label="入门" value="0" />
            <el-option label="简单" value="1" />
            <el-option label="中等" value="2" />
            <el-option label="困难" value="3" />
            <el-option label="专家" value="4" />
          </el-select>

          <el-button type="primary" @click="fetchExerciseList" class="search-btn">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </el-card>

      <!-- 数据表格 -->
      <el-card class="table-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span class="header-title">
              <el-icon><List /></el-icon>
              动作列表
            </span>
            <el-tag type="info" effect="plain">
              共 {{ total }} 个动作
            </el-tag>
          </div>
        </template>

        <el-table
            v-loading="loading"
            :data="exerciseList"
            style="width: 100%"
            :header-cell-style="{ background: '#fff5f3', color: '#333' }"
            :cell-style="{ padding: '12px 0' }"
            highlight-current-row
            @row-click="handleRowClick"
        >
          <el-table-column prop="actionName" label="动作名称" min-width="180">
            <template #default="scope">
              <div class="action-name-cell">
                <span class="action-name">{{ scope.row.actionName || scope.row.name }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="targetMuscle" label="目标肌群" width="140">
            <template #default="scope">
              <el-tag size="small" effect="light" type="success">
                <el-icon style="margin-right: 4px;"><Location /></el-icon>
                {{ scope.row.targetMuscle || scope.row.muscle || '-' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="difficulty" label="难度" width="120">
            <template #default="scope">
              <el-tag
                  size="small"
                  :type="getDifficultyType(scope.row.difficulty)"
                  effect="light"
                  round
              >
                {{ getDifficultyText(scope.row.difficulty) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="secondaryMuscle" label="次要肌群" width="160">
            <template #default="scope">
              <span class="secondary-muscle">
                {{ scope.row.secondaryMuscle || '-' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="equipment" label="所需器械" width="140">
            <template #default="scope">
              <div class="equipment-cell">
                <el-icon v-if="!scope.row.equipment" color="#67c23a"><CircleCheck /></el-icon>
                <el-icon v-else color="#909399"><Tools /></el-icon>
                <span>{{ scope.row.equipment || '无' }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="scope">
              <el-button
                  type="primary"
                  size="small"
                  @click.stop="toDetail(scope.row.actionId || scope.row.id)"
                  class="view-btn"
                  round
              >
                <el-icon><View /></el-icon>
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div v-if="total > 0" class="pagination-container">
          <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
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
  Trophy,
  Search,
  List,
  Location,
  CircleCheck,
  Tools,
  View,
  HomeFilled
} from '@element-plus/icons-vue';
import { getExerciseActionList } from '@/api/exerciseAction';

const router = useRouter();
const exerciseList = ref([]);
const searchQuery = ref('');
const muscleFilter = ref('');
const difficultyFilter = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(false);

/**
 * 获取难度文本
 */
const getDifficultyText = (difficulty) => {
  if (difficulty === undefined || difficulty === null) return '通用';
  const difficultyMap = {
    0: '入门',
    1: '简单',
    2: '中等',
    3: '困难',
    4: '专家'
  };
  return difficultyMap[difficulty] || difficulty;
};

/**
 * 获取难度标签类型
 */
const getDifficultyType = (difficulty) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger',
    4: 'danger'
  };
  return typeMap[difficulty] || 'info';
};

/**
 * 获取健身动作列表
 */
const fetchExerciseList = async () => {
  loading.value = true;
  try {
    const res = await getExerciseActionList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      name: searchQuery.value,
      targetMuscle: muscleFilter.value,
      difficulty: difficultyFilter.value ? Number(difficultyFilter.value) : undefined
    });

    console.log('动作列表响应:', res);
    console.log('动作列表数据:', res.data);

    if (res.code === 200) {
      exerciseList.value = res.data?.records || res.data?.list || [];
      total.value = res.data?.total || 0;

      console.log('动作列表:', exerciseList.value);
      console.log('总数:', total.value);
    } else {
      ElMessage.error('获取动作列表失败');
    }
  } catch (error) {
    console.error('获取动作列表失败：', error);
    ElMessage.error('获取动作列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

/**
 * 跳转到动作详情页
 * @param {number} actionId - 动作 ID
 */
const toDetail = (actionId) => {
  console.log('跳转动作详情，ID:', actionId);
  router.push(`/exercise/detail/${actionId}`);
};

/**
 * 处理行点击
 */
const handleRowClick = (row) => {
  // 可选：点击行也跳转详情
  // toDetail(row.actionId || row.id);
};

/**
 * 处理每页条数变化
 */
const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1;
  fetchExerciseList();
};

/**
 * 处理页码变化
 */
const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchExerciseList();
};

// 返回首页
const goToHome = () => {
  router.push('/user/home');
};

// 页面加载时获取列表数据
onMounted(() => {
  fetchExerciseList();
});
</script>

<style scoped>
/* 页面整体布局 */
.exercise-list-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #fdf6f5 0%, #fff5f3 100%);
  padding: 0;
}

/* 顶部横幅 */
.page-banner {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  padding: 40px 20px;
  box-shadow: 0 4px 20px rgba(255, 107, 107, 0.3);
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

/* 主要内容区 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

/* 搜索卡片 */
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
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  border: none;
  padding: 10px 24px;
  font-weight: 600;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.4);
}

/* 表格卡片 */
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
  color: #ff6b6b;
  font-size: 18px;
}

/* 表格样式优化 */
:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  font-weight: 600;
  color: #333;
}

:deep(.el-table__row:hover) {
  background-color: #fff9f8 !important;
}

.action-name-cell {
  font-weight: 500;
  color: #333;
}

.action-name {
  font-size: 14px;
}

.secondary-muscle {
  color: #666;
  font-size: 13px;
}

.equipment-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
}

.view-btn {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  border: none;
  padding: 6px 16px;
  font-size: 13px;
}

.view-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(255, 107, 107, 0.3);
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding-top: 20px;
}

:deep(.el-pagination) {
  --el-pagination-hover-color: #ff6b6b;
  --el-pagination-button-color: #ff6b6b;
}

:deep(.el-pagination.is-background .el-pager li:not(.disabled).active) {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
}

:deep(.el-pagination.is-background .el-pager li:not(.disabled):hover) {
  background: #fff5f3;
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
