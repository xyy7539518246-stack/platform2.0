<template>
  <div class="container">
    <div class="search-bar mb-md">
      <el-input v-model="searchQuery" placeholder="搜索动作名称" @keyup.enter="fetchExerciseList" />
      <el-select v-model="muscleFilter" placeholder="筛选目标肌群" @change="fetchExerciseList">
        <el-option label="全部" value="" />
        <el-option label="胸肌" value="胸肌" />
        <el-option label="背部" value="背部" />
        <el-option label="腿部" value="腿部" />
        <!-- 添加更多肌群选项 -->
      </el-select>
      <el-select v-model="difficultyFilter" placeholder="筛选难度" @change="fetchExerciseList">
        <el-option label="全部" value="" />
        <el-option label="简单" value="简单" />
        <el-option label="中等" value="中等" />
        <el-option label="困难" value="困难" />
      </el-select>
      <el-button type="primary" @click="fetchExerciseList">查询</el-button>
    </div>

    <el-table :data="exerciseList" border stripe style="width: 100%">
      <el-table-column prop="actionName" label="动作名称" />
      <el-table-column prop="muscle" label="目标肌群" />
      <el-table-column prop="difficulty" label="难度" />
      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button type="primary" size="small" @click="toDetail(scope.row.actionId)">
            查看详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      class="mt-md"
    >
    </el-pagination>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
// 假设你已经封装了动作相关的API
import { getExerciseList } from '@/api/exercise';

const router = useRouter();
const exerciseList = ref([]);
const searchQuery = ref('');
const muscleFilter = ref('');
const difficultyFilter = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

/**
 * 获取健身动作列表
 */
const fetchExerciseList = async () => {
  try {
    const res = await getExerciseList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      actionName: searchQuery.value,
      muscle: muscleFilter.value,
      difficulty: difficultyFilter.value
    });
    if (res.code === 200) {
      exerciseList.value = res.data.list;
      total.value = res.data.total;
    }
  } catch (error) {
    console.error('获取动作列表失败：', error);
    ElMessage.error('获取动作列表失败，请稍后重试');
  }
};

/**
 * 跳转到动作详情页
 * @param {number} actionId - 动作ID
 */
const toDetail = (actionId) => {
  router.push(`/exercise/detail/${actionId}`);
};

/**
 * 处理每页条数变化
 * @param {number} val - 新的每页条数
 */
const handleSizeChange = (val) => {
  pageSize.value = val;
  fetchExerciseList();
};

/**
 * 处理页码变化
 * @param {number} val - 新的页码
 */
const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchExerciseList();
};

// 页面加载时获取列表数据
onMounted(() => {
  fetchExerciseList();
});
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>