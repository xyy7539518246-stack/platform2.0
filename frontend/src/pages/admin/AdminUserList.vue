<template>
  <div class="user-list-page">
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
        <h1>👥 用户列表管理</h1>
        <p>查看和管理系统所有用户</p>
      </div>

      <!-- 搜索和筛选区 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="用户名">
            <el-input
              v-model="searchForm.username"
              placeholder="请输入用户名"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>

          <el-form-item label="手机号">
            <el-input
              v-model="searchForm.phone"
              placeholder="请输入手机号"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>

          <el-form-item label="性别">
            <el-select
              v-model="searchForm.gender"
              placeholder="请选择性别"
              clearable
              style="width: 120px"
            >
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
              <el-option label="未知" value="未知" />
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
          <el-table-column prop="userId" label="ID" width="80" align="center" />
          
          <el-table-column prop="username" label="用户名" min-width="120" />

          <el-table-column prop="phone" label="手机号" width="130" />

          <el-table-column prop="email" label="邮箱" min-width="180" />

          <el-table-column prop="gender" label="性别" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="getGenderTagType(row.gender)">
                {{ getGenderText(row.gender) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="age" label="年龄" width="80" align="center" />

          <el-table-column prop="height" label="身高 (m)" width="80" align="center">
            <template #default="{ row }">
              {{ row.height ? row.height.toFixed(2) : '-' }}
            </template>
          </el-table-column>

          <el-table-column prop="weight" label="体重 (kg)" width="80" align="center">
            <template #default="{ row }">
              {{ row.weight ? row.weight.toFixed(1) : '-' }}
            </template>
          </el-table-column>

          <el-table-column prop="grade" label="健身等级" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getGradeTagType(row.grade)" effect="plain">
                {{ getGradeText(row.grade) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="fitnessGoal" label="健身目标" min-width="150" show-overflow-tooltip />

          <el-table-column prop="role" label="角色" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'success'">
                {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
              </el-tag>
            </template>
          </el-table-column>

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
      title="用户详情"
      width="900px"
    >
      <el-descriptions :column="2" border size="large">
        <el-descriptions-item label="用户 ID">
          {{ viewData.userId }}
        </el-descriptions-item>
        <el-descriptions-item label="用户名">
          {{ viewData.username }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ viewData.phone || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">
          {{ viewData.email || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="性别">
          <el-tag :type="getGenderTagType(viewData.gender)">
            {{ getGenderText(viewData.gender) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="年龄">
          {{ viewData.age || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="生日">
          {{ viewData.birthday || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="身高 (m)">
          {{ viewData.height ? viewData.height.toFixed(2) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="体重 (kg)">
          {{ viewData.weight ? viewData.weight.toFixed(1) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="健身等级">
          <el-tag :type="getGradeTagType(viewData.grade)" effect="plain">
            {{ getGradeText(viewData.grade) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="viewData.role === 'ADMIN' ? 'danger' : 'success'">
            {{ viewData.role === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="健身目标" :span="2">
          {{ viewData.fitnessGoal || '无' }}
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
        <el-button type="primary" @click="handleEditFromView">编辑此用户</el-button>
      </template>

    </el-dialog>


    <!-- 编辑对话框 -->
    <el-dialog
        v-model="editDialogVisible"
        title="编辑用户信息"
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

        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="editFormData.username"
              placeholder="请输入用户名"
              clearable
              maxlength="50"
              show-word-limit
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
              v-model="editFormData.phone"
              placeholder="请输入手机号"
              clearable
              maxlength="11"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
              v-model="editFormData.email"
              placeholder="请输入邮箱"
              clearable
          />
        </el-form-item>

        <el-form-item label="性别" prop="gender">
          <el-select
              v-model="editFormData.gender"
              placeholder="请选择性别"            style="width: 100%"
          >
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
            <el-option label="未知" value="未知" />
          </el-select>
        </el-form-item>

        <el-form-item label="年龄" prop="age">
          <el-input-number
              v-model="editFormData.age"
              :min="1"
              :max="150"
              placeholder="请输入年龄"            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="生日" prop="birthday">
          <el-date-picker
              v-model="editFormData.birthday"
              type="date"
              placeholder="请选择生日"            style="width: 100%"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="身高 (m)" prop="height">
          <el-input-number
              v-model="editFormData.height"
              :min="0.5"
              :max="3.0"
              :step="0.01"
              placeholder="请输入身高"            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="体重 (kg)" prop="weight">
          <el-input-number
              v-model="editFormData.weight"
              :min="1"
              :max="500"
              :step="0.1"
              placeholder="请输入体重"            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="健身等级" prop="grade">
          <el-select
              v-model="editFormData.grade"
              placeholder="请选择健身等级"            style="width: 100%"
          >
            <el-option label="初学者" value="BEGINNER" />
            <el-option label="中级" value="INTERMEDIATE" />
            <el-option label="高级" value="ADVANCED" />
            <el-option label="专家级" value="EXPERT" />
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

        <el-form-item label="角色" prop="role">
          <el-select
              v-model="editFormData.role"
              placeholder="请选择角色"            style="width: 100%"
          >
            <el-option label="用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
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

const router = useRouter()

const searchForm = reactive({
  username: '',
  phone: '',
  gender: '',
  role: '',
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
  userId: null,
  username: '',
  phone: '',
  email: '',
  gender: '',
  age: null,
  birthday: '',
  height: null,
  weight: null,
  grade: '',
  fitnessGoal: '',
  role: ''
})

// 表单验证规则
const editFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}
const editFormRef = ref(null)

// 初始化加载数据
onMounted(() => {
  loadData()
})

// 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.username = ''
  searchForm.phone = ''
  searchForm.gender = ''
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
// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      username: searchForm.username,
      phone: searchForm.phone,
      gender: searchForm.gender || undefined,  // 直接使用英文值
      role: searchForm.role || undefined
    }
    
    console.log('请求参数:', params)  // 添加调试日志
    
    const res = await request({
      url: '/admin/user/list',
      method: 'GET',
      params
    })
    console.log('响应数据:', res)  // 添加调试日志
    if (res.code === '200' || res.code === 200) {
      tableData.value = res.data.records
      pagination.total = res.data.total
      console.log('表格数据:', tableData.value)  // 添加调试日志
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
// 查看
const handleView = async (row) => {
  try {
    const res = await request({
      url: `/admin/user/${row.userId}`,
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
const handleEditFromView = () => {
  viewDialogVisible.value = false
  handleEdit(viewData.value)
}

// 编辑
const handleEdit = (row) => {
  editFormData.userId = row.userId
  editFormData.username = row.username
  editFormData.phone = row.phone || ''
  editFormData.email = row.email || ''
  editFormData.gender = row.gender || ''
  editFormData.age = row.age || null
  editFormData.birthday = row.birthday || ''
  editFormData.height = row.height || null
  editFormData.weight = row.weight || null
  editFormData.grade = row.grade || ''
  editFormData.fitnessGoal = row.fitnessGoal || ''
  editFormData.role = row.role || ''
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
        url: '/user/update',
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

// 获取性别文本
const getGenderText = (gender) => {
  // 如果是英文，转换为中文
  const texts = {
    'MALE': '男',
    'FEMALE': '女',
    'UNKNOWN': '未知'
  }
  return texts[gender] || gender || '未知'
}

// 获取性别标签类型
const getGenderTagType = (gender) => {
  const types = {
    'MALE': 'primary',
    'FEMALE': 'danger',
    'UNKNOWN': 'info'
  }
  return types[gender] || 'info'
}

// 获取健身等级文本
const getGradeText = (grade) => {
  const texts = {
    'BEGINNER': '初学者',
    'INTERMEDIATE': '中级',
    'ADVANCED': '高级',
    'EXPERT': '专家级'
  }
  return texts[grade] || '未知'
}

// 获取健身等级标签类型
const getGradeTagType = (grade) => {
  const types = {
    'BEGINNER': 'success',
    'INTERMEDIATE': 'primary',
    'ADVANCED': 'warning',
    'EXPERT': 'danger'
  }
  return types[grade] || 'info'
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
.user-list-page {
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
