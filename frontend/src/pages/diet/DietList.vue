<template>
  <div class="container">
    <div class="search-bar mb-md">
      <el-input v-model="searchQuery" placeholder="搜索计划名称" @keyup.enter="fetchDietList" />
      <el-select v-model="mealTypeFilter" placeholder="筛选餐型" @change="fetchDietList">
        <el-option label="全部" value="" />
        <el-option label="早餐" value="早餐" />
        <el-option label="午餐" value="午餐" />
        <el-option label="晚餐" value="晚餐" />
        <el-option label="加餐" value="加餐" />
      </el-select>
      <el-select v-model="fitnessPlanIdFilter" placeholder="筛选健身计划" @change="fetchDietList">
        <el-option label="全部" value="" />
        <!-- 这里需要从用户的健身计划列表中动态获取选项 -->
        <el-option 
          v-for="plan in userFitnessPlans" 
          :key="plan.planId" 
          :label="plan.planName" 
          :value="plan.planId" 
        />
      </el-select>
      <el-button type="primary" @click="fetchDietList">查询</el-button>
    </div>

    <el-table :data="dietList" border stripe style="width: 100%">
      <el-table-column prop="planName" label="计划名称" />
      <el-table-column prop="mealType" label="餐型" />
      <el-table-column prop="calories" label="热量值" />
      <el-table-column prop="fitnessPlanName" label="关联健身计划" />
      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button type="primary" size="small" @click="toDetail(scope.row.dietId)">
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
// 导入队友的API函数
import { getDietPlanList } from '@/api/diet';
// 健身计划相关API（假设已存在）
import { getMyPlanList } from '@/api/fitness';

const router = useRouter();
const dietList = ref([]);
const userFitnessPlans = ref([]); // 用户的健身计划列表，用于筛选
const searchQuery = ref('');
const mealTypeFilter = ref('');
const fitnessPlanIdFilter = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

/**
 * 获取用户的健身计划列表（用于筛选）
 */
const fetchUserFitnessPlans = async () => {
  try {
    const res = await getMyPlanList();
    if (res.code === 200) {
      userFitnessPlans.value = res.data || [];
    }
  } catch (error) {
    console.error('获取用户健身计划失败：', error);
  }
};

/**
 * 获取饮食计划列表
 */
const fetchDietList = async () => {
  try {
    const res = await getDietPlanList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      dietName: searchQuery.value, // 注意：参数名与队友API一致，为dietName
      mealType: mealTypeFilter.value,
      fitnessPlanId: fitnessPlanIdFilter.value
    });
    if (res.code === 200) {
      dietList.value = res.data.list;
      total.value = res.data.total;
    }
  } catch (error) {
    console.error('获取饮食计划列表失败：', error);
    ElMessage.error('获取饮食计划列表失败，请稍后重试');
  }
};

/**
 * 跳转到饮食计划详情页
 * @param {number} dietId - 饮食计划ID
 */
const toDetail = (dietId) => {
  router.push(`/diet/detail/${dietId}`);
};

/**
 * 处理每页条数变化
 * @param {number} val - 新的每页条数
 */
const handleSizeChange = (val) => {
  pageSize.value = val;
  fetchDietList();
};

/**
 * 处理页码变化
 * @param {number} val - 新的页码
 */
const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchDietList();
};

// 页面加载时获取数据
onMounted(() => {
  fetchUserFitnessPlans();
  fetchDietList();
});
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>