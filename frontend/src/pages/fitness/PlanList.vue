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
      <el-table-column label="打卡进度">
        <template #default="scope">
          <!-- 这里展示打卡进度，需要后端提供数据，如已打卡次数/总次数 -->
          <!-- 示例：假设后端返回了 checkedInCount 和 totalDays 字段 -->
          <span v-if="scope.row.checkedInCount !== undefined && scope.row.totalDays !== undefined">
            {{ scope.row.checkedInCount }} / {{ scope.row.totalDays }}
          </span>
          <span v-else>
            数据加载中...
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" />
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button type="primary" size="small" @click="toDetail(scope.row.planId)">
            查看详情
          </el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row.planId)">
            删除
          </el-button>
          <!-- 为“进行中”的计划添加打卡按钮 -->
          <el-button 
            type="success" 
            size="small" 
            @click="handleCheckIn(scope.row.planId)"
            v-if="scope.row.status === 'DOING'"
            :loading="checkingInIds.includes(scope.row.planId)"
          >
            打卡
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRouter } from 'vue-router';
import { getMyPlanList, deletePlan, checkInPlan } from '@/api/fitness';

const router = useRouter();
const planList = ref([]);
const checkingInIds = ref([]); // 用于记录正在打卡的计划ID，防止重复提交

// 获取计划列表
const fetchPlanList = async () => {
  try {
    const res = await getMyPlanList();
    if (res.code === 200) {
      planList.value = res.data || [];
    }
  } catch (error) {
    console.error('获取计划列表失败：', error);
    ElMessage.error('获取计划列表失败，请稍后重试');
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

// 为单个计划打卡
const handleCheckIn = async (planId) => {
  checkingInIds.value.push(planId);
  try {
    const res = await checkInPlan(planId);
    if (res.code === 200) {
      ElMessage.success('打卡成功！');
      fetchPlanList(); // 打卡成功后刷新列表，更新进度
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

onMounted(() => {
  fetchPlanList();
});
</script>