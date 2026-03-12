import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

// 静态导入核心页面（首屏加载的核心页面）
import Home from '../pages/Home.vue'
import LoginView from '../pages/LoginView.vue'
import RegisterView from '../pages/RegisterView.vue'
// 新增：静态导入忘记密码页面
import ForgetPasswordView from '../pages/ForgetPasswordView.vue'
import ResetPasswordView from '../pages/ResetPasswordView.vue'
// 新增：静态导入管理员控制台页面
import AdminDashboard from '../pages/admin/AdminDashboard.vue'
// 新增：静态导入用户首页
import UserHome from '../pages/user/UserHome.vue'

// 动态导入其他页面（懒加载，优化首屏加载速度）
const CourseListView = () => import('../pages/CourseListView.vue')
const CourseDetailView = () => import('../pages/CourseDetailView.vue')
const ProfileView = () => import('../pages/ProfileView.vue') // 个人中心页面动态导入
// 后续新增404页面（先占位，后面创建即可）
const NotFoundView = () => import('../pages/error/NotFoundView.vue')

// 新增：健身计划模块页面懒加载导入（核心新增）
const PlanGenerate = () => import('../pages/fitness/PlanGenerate.vue')
const PlanList = () => import('../pages/fitness/PlanList.vue')
const PlanDetail = () => import('../pages/fitness/PlanDetail.vue')

const routes = [
  // 公开路由（无需登录）
  {
    path: '/',
    name: 'homePage',
    component: Home
  },
  {
    path: '/login',
    name: 'loginPage',
    component: LoginView,
    // 已登录用户访问登录页，自动跳对应首页
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (token) {
        ElMessage.info('您已登录，无需重复登录')
        const role = localStorage.getItem('role') || sessionStorage.getItem('role')
        if (role === 'ADMIN') {
          next('/admin/dashboard')
        } else {
          next('/user/home')
        }
      } else {
        next()
      }
    }
  },
  {
    path: '/register',
    name: 'registerPage',
    component: RegisterView,
    // 已登录用户访问注册页，根据角色跳转
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (token) {
        ElMessage.info('您已登录，无需注册')
        const role = localStorage.getItem('role') || sessionStorage.getItem('role')
        if (role === 'ADMIN') {
          next('/admin/dashboard')
        } else {
          next('/user/home')
        }
      } else {
        next()
      }
    }
  },
  // 忘记密码路由（无需登录）
  {
    path: '/forget-password',
    name: 'forgetPasswordPage',
    component: ForgetPasswordView,
    // 已登录用户访问忘记密码，根据角色跳转
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (token) {
        ElMessage.info('您已登录，无需找回密码')
        const role = localStorage.getItem('role') || sessionStorage.getItem('role')
        if (role === 'ADMIN') {
          next('/admin/dashboard')
        } else {
          next('/user/home')
        }
      } else {
        next()
      }
    }
  },
  // 重置密码路由（需要登录才能访问）
  {
    path: '/user/reset-password',
    name: 'resetPasswordPage',
    component: ResetPasswordView,
    meta: { requiresAuth: true }, // 标记需要登录
    beforeEnter: (to, from, next) => {
      // 同时检查两个存储位置的token
      const token = localStorage.getItem('token') || sessionStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录后再重置密码')
        next('/login')
      } else {
        next()
      }
    }
  },

  // 用户专属首页（需要登录）
  {
    path: '/user/home',
    name: 'userHomePage',
    component: UserHome,
    meta: { requiresAuth: true }
  },
  // 管理员控制台路由（需要管理员权限）
  {
    path: '/admin/dashboard',
    name: 'adminDashboard',
    component: AdminDashboard,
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
    // 路由参数校验：id必须是数字
    props: (route) => ({ id: Number(route.params.id) })
  },
  // 个人中心页面路由
  {
    path: '/profile',
    name: 'profilePage',
    component: ProfileView,
    meta: { requiresAuth: true } // 标记需要登录
  },

  // 新增：健身计划模块路由（核心新增，放在个人中心后、404前）
  {
    path: '/fitness/generate',
    name: 'PlanGenerate',
    component: PlanGenerate,
    meta: { requiresAuth: true, title: '生成健身计划' }
  },
  {
    path: '/fitness/list',
    name: 'PlanList',
    component: PlanList,
    meta: { requiresAuth: true, title: '我的健身计划' }
  },
  {
    path: '/fitness/detail/:planId', // 动态路由：planId为计划ID
    name: 'PlanDetail',
    component: PlanDetail,
    meta: { requiresAuth: true, title: '计划详情' },
    props: true // 接收路由参数
  },

  // 404错误路由（必须放在最后）
  {
    path: '/:pathMatch(.*)*',
    name: 'notFoundPage',
    component: NotFoundView
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  // 路由跳转后滚动到顶部
  scrollBehavior() {
    return { top: 0 }
  }
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
  // 同时检查 localStorage 和 sessionStorage 中的 token
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')

  // 如果是公开路由
  if (!to.meta.requiresAuth) {
    // 已登录用户访问登录/注册/忘记密码页，根据角色跳转
    if (token && (to.name === 'loginPage' || to.name === 'registerPage' || to.name === 'forgetPasswordPage')) {
      const role = localStorage.getItem('role') || sessionStorage.getItem('role')
      if (role === 'ADMIN') {
        next('/admin/dashboard')
        return
      } else {
        next('/user/home')
        return
      }
    }
    next()
    return
  }

  // 需要登录的路由
  if (!token) {
    ElMessage.warning('请先登录后再访问')
    next('/login')
    return
  }

  // 检查管理员权限
  if (to.meta.requiresAdmin) {
    const role = localStorage.getItem('role') || sessionStorage.getItem('role')
    if (role !== 'ADMIN') {
      ElMessage.error('无权访问，仅限管理员')
      next('/')
      return
    }
  }

  next()
})

export default router