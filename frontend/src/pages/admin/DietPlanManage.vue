<template>
  <div class="diet-plan-page">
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
        <h1>🍽️ 饮食计划管理</h1>
        <p>管理系统所有饮食方案</p>
      </div>

      <!-- 搜索和筛选区 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="计划名称">
            <el-input
              v-model="searchForm.dietName"
              placeholder="请输入计划名称"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>

          <el-form-item label="餐型">
            <el-select
              v-model="searchForm.mealType"
              placeholder="请选择餐型"
              clearable
              style="width: 150px"
            >
              <el-option label="早餐" value="早餐" />
              <el-option label="午餐" value="午餐" />
              <el-option label="晚餐" value="晚餐" />
              <el-option label="加餐" value="加餐" />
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
            <el-button type="success" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增计划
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
          <el-table-column prop="dietId" label="ID" width="80" align="center" />
          
          <el-table-column prop="dietName" label="计划名称" min-width="180">
            <template #default="{ row }">
              <span class="plan-name">{{ row.dietName }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="mealType" label="餐型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getMealTypeTagType(row.mealType)">
                {{ row.mealType }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="calorieKcal" label="热量 (千卡)" width="100" align="center">
            <template #default="{ row }">
              {{ row.calorieKcal ? parseFloat(row.calorieKcal).toFixed(1) : '0' }} kcal
            </template>
          </el-table-column>

          <el-table-column prop="fitnessPlanId" label="关联健身计划" width="120" align="center">
            <template #default="{ row }">
              {{ row.fitnessPlanId ? `ID: ${row.fitnessPlanId}` : '无' }}
            </template>
          </el-table-column>

          <el-table-column prop="materials" label="食材" min-width="200" show-overflow-tooltip />

          <el-table-column label="操作" width="280" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="primary"
                size="small"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleDelete(row)"
              >
                删除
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑饮食计划' : '新增饮食计划'"
      width="800px"
      :close-on-click-modal="false"
      @closed="handleDialogClosed"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        size="large"
      >
        <el-divider content-position="left">📝 基本信息</el-divider>

        <el-form-item label="计划名称" prop="dietName">
          <el-input
            v-model="formData.dietName"
            placeholder="请输入计划名称（如：增肌期早餐、减脂期晚餐）"
            clearable
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="餐型" prop="mealType">
          <el-select
            v-model="formData.mealType"
            placeholder="请选择餐型"
            style="width: 100%"
          >
            <el-option label="早餐" value="早餐" />
            <el-option label="午餐" value="午餐" />
            <el-option label="晚餐" value="晚餐" />
            <el-option label="加餐" value="加餐" />
          </el-select>
        </el-form-item>

        <el-form-item label="热量 (千卡)" prop="calorieKcal">
          <el-input-number
            v-model="formData.calorieKcal"
            :min="0"
            :max="10000"
            :precision="1"
            :step="50"
            placeholder="请输入总热量"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="关联健身计划 ID" prop="fitnessPlanId">
          <el-input-number
            v-model="formData.fitnessPlanId"
            :min="1"
            placeholder="请输入关联的健身计划 ID（可选）"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="食材描述" prop="materials">
          <el-input
            v-model="formData.materials"
            type="textarea"
            :rows="4"
            placeholder="请输入食材及用量（如：全麦面包 2 片、鸡蛋 1 个、牛奶 250ml）"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          {{ submitLoading ? '提交中...' : '确定' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="饮食计划详情"
      width="900px"
    >
      <el-descriptions :column="2" border size="large">
        <el-descriptions-item label="计划 ID">
          {{ viewData.dietId }}
        </el-descriptions-item>
        <el-descriptions-item label="计划名称">
          {{ viewData.dietName }}
        </el-descriptions-item>
        <el-descriptions-item label="餐型">
          <el-tag :type="getMealTypeTagType(viewData.mealType)">
            {{ viewData.mealType }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="热量">
          {{ viewData.calorieKcal ? parseFloat(viewData.calorieKcal).toFixed(1) : '0' }} kcal
        </el-descriptions-item>
        <el-descriptions-item label="关联健身计划">
          {{ viewData.fitnessPlanId ? `ID: ${viewData.fitnessPlanId}` : '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="食材描述" :span="2">
          <div class="description-content">{{ viewData.materials || '暂无描述' }}</div>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getDietPlanList,
  createDietPlan,
  updateDietPlan,
  deleteDietPlan,
  getDietPlanDetail
} from '@/api/dietPlan'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  dietName: '',
  mealType: '',
  fitnessPlanId: ''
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
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  dietId: null,
  dietName: '',
  mealType: '',
  calorieKcal: 0,
  fitnessPlanId: null,
  materials: ''
})

// 查看详情数据
const viewData = ref({})

// 表单验证规则
const formRules = {
  dietName: [
    { required: true, message: '请输入计划名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  mealType: [
    { required: true, message: '请选择餐型', trigger: 'change' }
  ]
}

const formRef = ref(null)

// 初始化加载数据
onMounted(() => {
  loadData()
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getDietPlanList(params)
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
  searchForm.dietName = ''
  searchForm.mealType = ''
  searchForm.fitnessPlanId = ''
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

// 新增
const handleAdd = () => {
  isEdit.value = false
  resetFormData()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  formData.dietId = row.dietId
  formData.dietName = row.dietName
  formData.mealType = row.mealType
  formData.calorieKcal = row.calorieKcal
  formData.fitnessPlanId = row.fitnessPlanId
  formData.materials = row.materials
  dialogVisible.value = true
}

// 从查看详情页面编辑
const handleEditFromView = () => {
  viewDialogVisible.value = false
  handleEdit(viewData.value)
}

// 查看
const handleView = async (row) => {
  try {
    const res = await getDietPlanDetail(row.dietId)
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

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除饮食计划"${row.dietName}"吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteDietPlan(row.dietId)
      if ((res.code === '200' || res.code === 200) && res.data) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      const api = isEdit.value ? updateDietPlan : createDietPlan
      const res = await api(formData)
      
      if ((res.code === '200' || res.code === 200) && res.data) {
        ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.message || (isEdit.value ? '更新失败' : '添加失败'))
      }
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 对话框关闭后重置
const handleDialogClosed = () => {
  formRef.value?.resetFields()
  resetFormData()
}

// 重置表单数据
const resetFormData = () => {
  formData.dietId = null
  formData.dietName = ''
  formData.mealType = ''
  formData.calorieKcal = 0
  formData.fitnessPlanId = null
  formData.materials = ''
}

// 获取餐型标签类型
const getMealTypeTagType = (mealType) => {
  const types = {
    '早餐': 'success',
    '午餐': 'primary',
    '晚餐': 'warning',
    '加餐': 'info'
  }
  return types[mealType] || ''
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
.diet-plan-page {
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

/* 描述内容样式 */
.description-content {
  white-space: pre-wrap;
  line-height: 1.8;
  color: #475569;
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
