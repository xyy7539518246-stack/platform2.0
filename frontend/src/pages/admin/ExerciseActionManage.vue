NEW_FILE_CODE
<template>
  <div class="exercise-action-page">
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
        <h1>🏋️ 动作管理</h1>
        <p>管理系统所有训练动作</p>
      </div>

      <!-- 搜索和筛选区 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="动作名称">
            <el-input
              v-model="searchForm.name"
              placeholder="请输入动作名称"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>

          <el-form-item label="目标肌群">
            <el-input
              v-model="searchForm.targetMuscle"
              placeholder="请输入目标肌群"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>

          <el-form-item label="难度等级">
            <el-select
              v-model="searchForm.difficulty"
              placeholder="请选择难度"
              clearable
              style="width: 150px"
            >
              <el-option label="初级" :value="1" />
              <el-option label="中级" :value="2" />
              <el-option label="高级" :value="3" />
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
              新增动作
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
          <el-table-column prop="actionId" label="ID" width="80" align="center" />
          
          <el-table-column prop="name" label="动作名称" min-width="150">
            <template #default="{ row }">
              <span class="action-name">{{ row.name }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="targetMuscle" label="目标肌群" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getMuscleTagType(row.targetMuscle)">
                {{ row.targetMuscle }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="difficulty" label="难度" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="getDifficultyTagType(row.difficulty)" effect="plain">
                {{ getDifficultyText(row.difficulty) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="equipment" label="器械" width="120" align="center" />

          <el-table-column prop="caloriesPerHour" label="卡路里/小时" width="100" align="center">
            <template #default="{ row }">
              {{ row.caloriesPerHour ? row.caloriesPerHour.toFixed(0) : '0' }} kcal
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>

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
      :title="isEdit ? '编辑动作' : '新增动作'"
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

        <el-form-item label="动作名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入动作名称（如：深蹲、卧推）"
            clearable
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="目标肌群" prop="targetMuscle">
          <el-select
            v-model="formData.targetMuscle"
            placeholder="请选择目标肌群"
            style="width: 100%"
          >
            <el-option label="胸部" value="胸部" />
            <el-option label="背部" value="背部" />
            <el-option label="腿部" value="腿部" />
            <el-option label="肩部" value="肩部" />
            <el-option label="手臂" value="手臂" />
            <el-option label="核心" value="核心" />
            <el-option label="臀部" value="臀部" />
          </el-select>
        </el-form-item>

        <el-form-item label="辅助肌群" prop="secondaryMuscle">
          <el-input
            v-model="formData.secondaryMuscle"
            placeholder="请输入辅助肌群（可选）"
            clearable
            maxlength="100"
          />
        </el-form-item>

        <el-form-item label="难度等级" prop="difficulty">
          <el-select
            v-model="formData.difficulty"
            placeholder="请选择难度等级"
            style="width: 100%"
          >
            <el-option label="初级" :value="1" />
            <el-option label="中级" :value="2" />
            <el-option label="高级" :value="3" />
          </el-select>
        </el-form-item>

        <el-form-item label="所需器械" prop="equipment">
          <el-input
            v-model="formData.equipment"
            placeholder="请输入所需器械（如：杠铃、哑铃，无器械填'无'）"
            clearable
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="每小时卡路里" prop="caloriesPerHour">
          <el-input-number
            v-model="formData.caloriesPerHour"
            :min="0"
            :max="10000"
            :precision="1"
            :step="10"
            placeholder="请输入每小时消耗卡路里"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="动作描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入动作详细描述（执行步骤、技术要点、注意事项等）"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="图片 URL" prop="imageUrl">
          <el-input
            v-model="formData.imageUrl"
            placeholder="请输入动作演示图片 URL（可选）"
            clearable
            maxlength="500"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
      title="动作详情"
      width="900px"
    >
      <el-descriptions :column="2" border size="large">
        <el-descriptions-item label="动作 ID">
          {{ viewData.actionId }}
        </el-descriptions-item>
        <el-descriptions-item label="动作名称">
          {{ viewData.name }}
        </el-descriptions-item>
        <el-descriptions-item label="目标肌群">
          <el-tag :type="getMuscleTagType(viewData.targetMuscle)">
            {{ viewData.targetMuscle }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="辅助肌群">
          {{ viewData.secondaryMuscle || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="难度等级">
          <el-tag :type="getDifficultyTagType(viewData.difficulty)" effect="plain">
            {{ getDifficultyText(viewData.difficulty) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="所需器械">
          {{ viewData.equipment || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="卡路里/小时">
          {{ viewData.caloriesPerHour ? viewData.caloriesPerHour.toFixed(1) : '0' }} kcal
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewData.status === 1 ? 'success' : 'info'">
            {{ viewData.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="动作描述" :span="2">
          <div class="description-content">{{ viewData.description || '暂无描述' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="图片预览" :span="2" v-if="viewData.imageUrl">
          <el-image
            :src="viewData.imageUrl"
            fit="cover"
            style="width: 300px; height: 200px"
            :preview-src-list="[viewData.imageUrl]"
          />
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
        <el-button type="primary" @click="handleEditFromView">编辑此动作</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
// 导入动作管理 API（独立文件）
import {
  getExerciseActionList,
  createExerciseAction,
  updateExerciseAction,
  deleteExerciseAction,
  getExerciseActionDetail
} from '@/api/exerciseAction'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  name: '',
  targetMuscle: '',
  difficulty: ''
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
  actionId: null,
  name: '',
  targetMuscle: '',
  secondaryMuscle: '',
  difficulty: 1,
  equipment: '',
  caloriesPerHour: 0,
  description: '',
  imageUrl: '',
  status: 1
})

// 查看详情数据
const viewData = ref({})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入动作名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  targetMuscle: [
    { required: true, message: '请选择目标肌群', trigger: 'change' }
  ],
  difficulty: [
    { required: true, message: '请选择难度等级', trigger: 'change' }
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
    const res = await getExerciseActionList(params)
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
  searchForm.name = ''
  searchForm.targetMuscle = ''
  searchForm.difficulty = ''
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
  formData.actionId = row.actionId
  formData.name = row.name
  formData.targetMuscle = row.targetMuscle
  formData.secondaryMuscle = row.secondaryMuscle
  formData.difficulty = row.difficulty
  formData.equipment = row.equipment
  formData.caloriesPerHour = row.caloriesPerHour
  formData.description = row.description
  formData.imageUrl = row.imageUrl
  formData.status = row.status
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
    const res = await getExerciseActionDetail(row.actionId)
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
    `确定要删除动作"${row.name}"吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteExerciseAction(row.actionId)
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
      const api = isEdit.value ? updateExerciseAction : createExerciseAction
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
  formData.actionId = null
  formData.name = ''
  formData.targetMuscle = ''
  formData.secondaryMuscle = ''
  formData.difficulty = 1
  formData.equipment = ''
  formData.caloriesPerHour = 0
  formData.description = ''
  formData.imageUrl = ''
  formData.status = 1
}

// 获取肌群标签类型
const getMuscleTagType = (muscle) => {
  const types = {
    '胸部': 'danger',
    '背部': 'primary',
    '腿部': 'success',
    '肩部': 'warning',
    '手臂': 'info',
    '核心': '',
    '臀部': 'danger'
  }
  return types[muscle] || ''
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
.exercise-action-page {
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

.action-name {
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
