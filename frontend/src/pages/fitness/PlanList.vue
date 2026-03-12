<template>
  <div class="container">
    <div class="page-header mb-md">
      <h2>我的健身计划</h2>
      <el-button type="primary" @click="toGenerate">
        <i class="el-icon-plus"></i> 新建计划
      </el-button>
    </div>

    <el-table :data="planList" border stripe style="width: 100%">
      <el-table-column prop="planName" label="计划名称" />
      <el-table-column prop="type" label="计划类型" />
      <el-table-column prop="status" label="计划状态" />
      <el-table-column prop="createTime" label="创建时间" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="toDetail(scope.row.planId)">
            查看详情
          </el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row.planId)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
// 修正：补充导入ElMessageBox（confirm属于ElMessageBox）
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRouter } from 'vue-router';
import { getMyPlanList, deletePlan } from '@/api/fitness';

const router = useRouter();
const planList = ref([]);

// 获取计划列表
const fetchPlanList = async () => {
  try {
    const res = await getMyPlanList();
    if (res.code === 200) {
      planList.value = res.data || [];
    }
  } catch (error) {
    console.error('获取计划列表失败：', error);
  }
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

// 跳转生成页
const toGenerate = () => {
  router.push('/fitness/generate');
};

// 跳转详情页
const toDetail = (planId) => {
  router.push(`/fitness/detail/${planId}`);
};

onMounted(() => {
  fetchPlanList();
});
</script>