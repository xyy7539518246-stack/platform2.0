import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

import Home from '../pages/Home.vue'
import LoginView from '../pages/LoginView.vue'
import RegisterView from '../pages/RegisterView.vue'
import ForgetPasswordView from '../pages/ForgetPasswordView.vue'
import ResetPasswordView from '../pages/ResetPasswordView.vue'
import AdminDashboard from '../pages/admin/AdminDashboard.vue'
import AddAdmin from '../pages/admin/AdminAddView.vue'
import UserHome from '../pages/user/UserHome.vue'

// 新增：导入打卡汇总页组件（路径需与实际文件存放路径一致）
import CheckInSummary from '../pages/fitness/CheckInSummary.vue'

const CourseListView = () => import('../pages/CourseListView.vue')
const CourseDetailView = () => import('../pages/CourseDetailView.vue')
const ProfileView = () => import('../pages/ProfileView.vue')
const NotFoundView = () => import('../pages/error/NotFoundView.vue')

const PlanGenerate = () => import('../pages/fitness/PlanGenerate.vue')
const PlanList = () => import('../pages/fitness/PlanList.vue')
const PlanDetail = () => import('../pages/fitness/PlanDetail.vue')
// 动作管理页面
const ExerciseActionManage = () => import('../pages/admin/ExerciseActionManage.vue')
// 饮食计划管理页面
const DietPlanManage = () => import('../pages/admin/DietPlanManage.vue')
// 健身计划管理页面
const FitnessPlanManage = () => import('../pages/admin/FitnessPlanManage.vue')
// 用户列表管理页面
const AdminUserList = () => import('../pages/admin/AdminUserList.vue')

// --- 新增：用户端健身动作库组件引入 ---
const ExerciseList = () => import('../pages/exercise/ExerciseList.vue')
const ExerciseDetail = () => import('../pages/exercise/ExerciseDetail.vue')
const ExerciseByMuscle = () => import('../pages/exercise/ExerciseByMuscle.vue')

// --- 新增：用户端饮食计划组件引入 ---
const DietList = () => import('../pages/diet/DietList.vue')
const DietDetail = () => import('../pages/diet/DietDetail.vue')

const routes = [
  {
    path: '/',
    name: 'homePage',
    component: Home
  },
  {
    path: '/login',
    name: 'loginPage',
    component: LoginView,
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (token) {
        const role = localStorage.getItem('role') || sessionStorage.getItem('role')
        next(role === 'ADMIN' ? '/admin/dashboard' : '/user/home')
      } else {
        next()
      }
    }
  },
  {
    path: '/register',
    name: 'registerPage',
    component: RegisterView,
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (token) {
        const role = localStorage.getItem('role') || sessionStorage.getItem('role')
        next(role === 'ADMIN' ? '/admin/dashboard' : '/user/home')
      } else {
        next()
      }
    }
  },
  {
    path: '/forget-password',
    name: 'forgetPasswordPage',
    component: ForgetPasswordView,
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (token) {
        const role = localStorage.getItem('role') || sessionStorage.getItem('role')
        next(role === 'ADMIN' ? '/admin/dashboard' : '/user/home')
      } else {
        next()
      }
    }
  },
  {
    path: '/user/reset-password',
    name: 'resetPasswordPage',
    component: ResetPasswordView,
    meta: { requiresAuth: true }
  },
  {
    path: '/user/home',
    name: 'userHomePage',
    component: UserHome,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin/dashboard',
    name: 'adminDashboard',
    component: AdminDashboard,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/add-admin',
    name: 'adminAddPage',
    component: AddAdmin,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/courses',
    name: 'courseListPage',
    component: CourseListView
  },
  {
    path: '/course/:id',
    name: 'courseDetailPage',
    component: CourseDetailView,
    props: route => ({ id: Number(route.params.id) })
  },
  {
    path: '/profile',
    name: 'profilePage',
    component: ProfileView,
    meta: { requiresAuth: true }
  },
  {
    path: '/fitness/generate',
    name: 'PlanGenerate',
    component: PlanGenerate,
    meta: { requiresAuth: true }
  },
  {
    path: '/fitness/list',
    name: 'PlanList',
    component: PlanList,
    meta: { requiresAuth: true }
  },
  {
    path: '/fitness/detail/:planId',
    name: 'PlanDetail',
    component: PlanDetail,
    meta: { requiresAuth: true },
    props: true
  },

  // --- 新增：打卡汇总页路由（核心修复）---
  {
    path: '/fitness/check-in-summary',
    name: 'CheckInSummary',
    component: CheckInSummary,
    meta: { requiresAuth: true } // 需要登录才能访问
  },

  // --- 新增：用户端健身动作库路由 ---
  {
    path: '/exercise/list',
    name: 'exerciseListPage',
    component: ExerciseList
  },
  {
    path: '/exercise/detail/:actionId',
    name: 'exerciseDetailPage',
    component: ExerciseDetail,
    props: true
  },
  {
    path: '/exercise/by-muscle',
    name: 'exerciseByMusclePage',
    component: ExerciseByMuscle
  },

  // --- 新增：用户端饮食计划路由 ---
  {
    path: '/diet/list',
    name: 'dietListPage',
    component: DietList
  },
  {
    path: '/diet/detail/:dietId',
    name: 'dietDetailPage',
    component: DietDetail,
    props: true
  },

  {
    path: '/admin/exercise-actions',
    name: 'exerciseActionManage',
    component: ExerciseActionManage,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/diet-plans',
    name: 'dietPlanManage',
    component: DietPlanManage,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/fitness-plans',
    name: 'fitnessPlanManage',
    component: FitnessPlanManage,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/users',
    name: 'adminUserList',
    component: AdminUserList,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'notFoundPage',
    component: NotFoundView
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token') || sessionStorage.getItem('token')
    const role = localStorage.getItem('role') || sessionStorage.getItem('role')

    if (to.meta.requiresAuth && !token) {
        ElMessage.warning('请先登录')
        return next('/login')
    }

    if (to.meta.requiresAdmin && role !== 'ADMIN') {
        ElMessage.error('无管理员权限')
        return next('/')
    }

    // 如果访问的是根路径且有 token，根据角色自动跳转
    if (to.path === '/' && token && role) {
        if (role === 'ADMIN') {
            return next('/admin/dashboard')
        } else {
            return next('/user/home')
        }
    }

    next()
})

export default router