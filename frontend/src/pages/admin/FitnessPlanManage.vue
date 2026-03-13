<template>
  <div class="fitness-plan-page">
    <!-- 管理员导航栏 -->
    <nav class="admin-navbar">
      <div class="nav-container">
        <div class="logo">健身平台 - 管理控制台</div>
        <div class="nav-links">
          <router-link to="/admin/dashboard">控制台首页</router-link>
          <router-link to="/admin/users">用户管理</router-link>
          <router-link to="/admin/fitness-plans">计划管理</router-link>
          <router-link to="/">用户首页</router-link>
          <a @click.prevent="handleLogout" class="logout-btn">退出登录</a>
        </div>
      </div>
    </nav>

    <!-- 主要内容区 -->
    <div class="main-content">
      <div class="page-header">
        <h1>📋 健身计划管理</h1>
        <p>查看和管理所有用户的健身计划</p>
      </div>

      <!-- 搜索和筛选区 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="计划类型">
            <el-select
              v-model="searchForm.planType"
              placeholder="请选择计划类型"
              clearable
              style="width: 150px"
            >
              <el-option label="减脂" value="减脂" />
              <el-option label="增肌" value="增肌" />
              <el-option label="塑形" value="塑形" />
              <el-option label="康复" value="康复" />
            </el-select>
          </el-form-item>

          <el-form-item label="状态">
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              style="width: 150px"
            >
              <el-option label="进行中" value="进行中" />
              <el-option label="已完成" value="已完成" />
              <el-option label="已取消" value="已取消" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 数据表格区 -->
      <div class="table-section">
        <el-table
          :data="tableData"
          v-loading="loading"
          border
          stripe
          style="width: 100%"
          :header-cell-style="{ background: '#f5f7fa', color: '#1e3a8a', fontWeight: 'bold' }"
        >
          <el-table-column prop="planId" label="计划 ID" width="80" align="center" />
          
          <el-table-column prop="planName" label="计划名称" min-width="180">
            <template #default="{ row }">
              <span class="plan-name">{{ row.planName }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="planType" label="计划类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getPlanTypeTagType(row.planType)">
                {{ row.planType }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="duration" label="周期 (周)" width="100" align="center" />

          <el-table-column prop="difficulty" label="难度" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="getDifficultyTagType(row.difficulty)" effect="plain">
                {{ getDifficultyText(row.difficulty) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="username" label="用户" width="120" align="center" />

          <el-table-column prop="fitnessGoal" label="健身目标" min-width="150" show-overflow-tooltip />

          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="warning"
                size="small"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
            </template>
          </el-table-column>
        </el-table>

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
      </div>
    </div>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="健身计划详情"
      width="1000px"
    >
      <el-descriptions :column="2" border size="large">
        <el-descriptions-item label="计划 ID">
          {{ viewData.planId }}
        </el-descriptions-item>
        <el-descriptions-item label="计划名称">
          {{ viewData.planName }}
        </el-descriptions-item>
        <el-descriptions-item label="计划类型">
          <el-tag :type="getPlanTypeTagType(viewData.planType)">
            {{ viewData.planType }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(viewData.status)">
            {{ viewData.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="周期 (周)">
          {{ viewData.duration }}
        </el-descriptions-item>
        <el-descriptions-item label="难度等级">
          <el-tag :type="getDifficultyTagType(viewData.difficulty)" effect="plain">
            {{ getDifficultyText(viewData.difficulty) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="用户">
          {{ viewData.username }}
        </el-descriptions-item>
        <el-descriptions-item label="健身目标" :span="2">
          {{ viewData.fitnessGoal || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="训练动作" :span="2">
          <el-table :data="viewData.exerciseActionsWithReps" border size="small">
            <el-table-column prop="action.actionName" label="动作名称" width="200" />
            <el-table-column prop="action.sets" label="组数" width="80" align="center" />
            <el-table-column prop="action.repsPerSet" label="次数/组" width="80" align="center" />
            <el-table-column prop="action.restTime" label="休息 (秒)" width="100" align="center" />
          </el-table>
        </el-descriptions-item>
        <el-descriptions-item label="饮食计划" :span="2">
          <el-table :data="viewData.dietPlans" border size="small">
            <el-table-column prop="dietName" label="计划名称" width="200" />
            <el-table-column prop="mealType" label="餐型" width="100" align="center" />
            <el-table-column prop="calorieKcal" label="热量 (千卡)" width="120" align="center" />
            <el-table-column prop="materials" label="食材" min-width="200" show-overflow-tooltip />
          </el-table>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDate(viewData.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDate(viewData.updateTime) }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEditFromView">编辑此计划</el-button>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑健身计划"
      width="800px"
      :close-on-click-modal="false"
      @closed="handleEditDialogClosed"
    >
      <el-form
        ref="editFormRef"
        :model="editFormData"
        :rules="editFormRules"
        label-width="120px"
        size="large"
      >
        <el-divider content-position="left">📝 基本信息</el-divider>

        <el-form-item label="计划名称" prop="planName">
          <el-input
            v-model="editFormData.planName"
            placeholder="请输入计划名称"
            clearable
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="计划类型" prop="planType">
          <el-select
            v-model="editFormData.planType"
            placeholder="请选择计划类型"
            style="width: 100%"
          >
            <el-option label="减脂" value="减脂" />
            <el-option label="增肌" value="增肌" />
            <el-option label="塑形" value="塑形" />
            <el-option label="康复" value="康复" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select
            v-model="editFormData.status"
            placeholder="请选择状态"
            style="width: 100%"
          >
            <el-option label="进行中" value="进行中" />
            <el-option label="已完成" value="已完成" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </el-form-item>

        <el-form-item label="周期 (周)" prop="duration">
          <el-input-number
            v-model="editFormData.duration"
            :min="1"
            :max="52"
            placeholder="请输入计划周期"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="难度等级" prop="difficulty">
          <el-select
            v-model="editFormData.difficulty"
            placeholder="请选择难度等级"
            style="width: 100%"
          >
            <el-option label="初级" :value="1" />
            <el-option label="中级" :value="2" />
            <el-option label="高级" :value="3" />
          </el-select>
        </el-form-item>

        <el-form-item label="健身目标" prop="fitnessGoal">
          <el-input
            v-model="editFormData.fitnessGoal"
            type="textarea"
            :rows="3"
            placeholder="请输入健身目标"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit" :loading="editLoading">
          {{ editLoading ? '提交中...' : '确定' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { el } from 'element-plus/es/locale/index.mjs'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  planType: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

// 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 对话框控制
const viewDialogVisible = ref(false)
const editDialogVisible = ref(false)
const editLoading = ref(false)

// 查看详情数据
const viewData = ref({})

// 编辑表单数据
const editFormData = reactive({
  planId: null,
  planName: '',
  planType: '',
  status: '',
  duration: 0,
  difficulty: 1,
  fitnessGoal: ''
})

// 表单验证规则
const editFormRules = {
  planName: [
    { required: true, message: '请输入计划名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  planType: [
    { required: true, message: '请选择计划类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请输入周期', trigger: 'blur' }
  ]
}

const editFormRef = ref(null)

// 初始化加载数据
onMounted(() => {
  loadData()
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.pageNum,
      pageSize: pagination.pageSize,
      planType: searchForm.planType,
      status: searchForm.status
    }
    const res = await request({
      url: '/admin/fitnessplan/list',
      method: 'GET',
      params
    })
    if (res.code === '200' || res.code === 200) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    } else {
      ElMessage.error(res.message || '加载数据失败')
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.planType = ''
  searchForm.status = ''
  pagination.pageNum = 1
  loadData()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadData()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.pageNum = page
  loadData()
}

// 查看
const handleView = async (row) => {
  try {
    const res = await request({
      url: `/fitnessplan/${row.planId}`,
      method: 'GET'
    })
    if (res.code === '200' || res.code === 200) {
      viewData.value = res.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 从查看详情页面编辑
const handleEditFromView = async () => {
  viewDialogVisible.value = false
  
  // 先从详情接口获取完整数据
  try {
    const res = await request({
      url: `/fitnessplan/${viewData.value.planId}`,
      method: 'GET'
    })
    
    if ((res.code === '200' || res.code === 200) && res.data) {
      loadEditData(res.data)
    } else {
      ElMessage.error('获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 编辑 - 先从详情接口获取完整数据
const handleEdit = async (row) => {
  try {
    const res = await request({
      url: `/fitnessplan/${row.planId}`,
      method: 'GET'
    })
    
    if ((res.code === '200' || res.code === 200) && res.data) {
      loadEditData(res.data)
    } else {
      ElMessage.error(res.message || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 加载编辑数据
const loadEditData = (data) => {
  editFormData.planId = data.planId
  editFormData.planName = data.planName || ''
  editFormData.planType = data.planType || ''
  editFormData.status = data.status || ''
  editFormData.duration = data.duration || 1
  editFormData.difficulty = data.difficulty || 1
  editFormData.fitnessGoal = data.fitnessGoal || ''
  editDialogVisible.value = true
}

// 提交编辑
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    editLoading.value = true
    try {
      const res = await request({
        url: '/fitnessplan/update',
        method: 'PUT',
        data: { ...editFormData }
      })
      
      if ((res.code === '200' || res.code === 200) && res.data) {
        ElMessage.success('更新成功')
        editDialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || '更新失败')
      }
    } catch (error) {
      console.error('更新失败:', error)
      ElMessage.error('更新失败')
    } finally {
      editLoading.value = false
    }
  })
}

// 编辑对话框关闭后重置
const handleEditDialogClosed = () => {
  editFormRef.value?.resetFields()
}

// 获取计划类型标签类型
const getPlanTypeTagType = (planType) => {
  const types = {
    '减脂': 'danger',
    '增肌': 'primary',
    '塑形': 'success',
    '康复': 'info'
  }
  return types[planType] || ''
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const types = {
    '进行中': 'success',
    '已完成': 'info',
    '已取消': 'danger'
  }
  return types[status] || ''
}

// 获取难度文本
const getDifficultyText = (difficulty) => {
  const texts = {
    1: '初级',
    2: '中级',
    3: '高级'
  }
  return texts[difficulty] || '未知'
}

// 获取难度标签类型
const getDifficultyTagType = (difficulty) => {
  const types = {
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return types[difficulty] || 'info'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '暂无'
  return new Date(dateStr).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('expirationTime')

    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userId')
    sessionStorage.removeItem('username')
    sessionStorage.removeItem('role')
    sessionStorage.removeItem('expirationTime')

    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}
</script>

<style scoped>
.fitness-plan-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 管理员导航栏 */
.admin-navbar {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 1rem 0;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: #fff;
}

.nav-links a {
  margin-left: 2rem;
  text-decoration: none;
  color: #fff;
  font-weight: 500;
  transition: all 0.3s ease;
  cursor: pointer;
}

.nav-links a:hover {
  opacity: 0.8;
  text-decoration: underline;
}

.logout-btn {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.5rem 1.5rem;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

/* 主要内容区 */
.main-content {
  max-width: 1400px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.page-header {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.page-header h1 {
  font-size: 2rem;
  color: #1e293b;
  margin-bottom: 0.5rem;
}

.page-header p {
  color: #64748b;
  font-size: 1rem;
}

/* 搜索区 */
.search-section {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

/* 表格区 */
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.plan-name {
  font-weight: 500;
  color: #1e3a8a;
}

.pagination-container {
  margin-top: 2rem;
  display: flex;
  justify-content: flex-end;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }

  .nav-links a {
    margin: 0.5rem;
  }

  .main-content {
    padding: 1rem;
  }

  .page-header,
  .search-section,
  .table-section {
    padding: 1rem;
  }
}
</style>
