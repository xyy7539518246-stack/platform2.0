import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

// 静态导入核心页面（首屏加载的核心页面）
import Home from '../pages/Home.vue'
import LoginView from '../pages/LoginView.vue'
import RegisterView from '../pages/RegisterView.vue'
// 新增：静态导入忘记密码页面
import ResetPasswordView from '../pages/ResetPasswordView.vue'
// 新增：静态导入个人中心页面（补充静态导入，也可保留动态导入，二选一，这里保持和你原有动态导入逻辑一致）
// import ProfileView from '../pages/ProfileView.vue'

// 动态导入其他页面（懒加载，优化首屏加载速度）
const CourseListView = () => import('../pages/CourseListView.vue')
const CourseDetailView = () => import('../pages/CourseDetailView.vue')
const ProfileView = () => import('../pages/ProfileView.vue') // 个人中心页面动态导入（原有已存在，保留）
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
    // 已登录用户访问登录页，自动跳首页
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token')
      if (token) {
        ElMessage.info('您已登录，无需重复登录')
        next('/')
      } else {
        next()
      }
    }
  },
  {
    path: '/register',
    name: 'registerPage',
    component: RegisterView,
    // 已登录用户访问注册页，自动跳首页
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token')
      if (token) {
        ElMessage.info('您已登录，无需注册')
        next('/')
      } else {
        next()
      }
    }
  },
  // 新增：忘记密码路由（需要登录才能访问）
  {
    path: '/user/reset-password',
    name: 'resetPasswordPage',
    component: ResetPasswordView,
    meta: { requiresAuth: true }, // 标记需要登录
    // 已登录拦截不需要（重置密码本身需要登录状态）
    beforeEnter: (to, from, next) => {
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录后再重置密码')
        next('/login')
      } else {
        next()
      }
    }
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
  // 个人中心页面路由（已按要求保留，仅确认配置完整性）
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

// 全局路由守卫：验证需要登录的页面
router.beforeEach((to, from, next) => {
  // 判断当前路由是否需要登录
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.warning('请先登录后再访问')
      next('/login') // 未登录跳登录页
    } else {
      next() // 已登录正常访问
    }
  } else {
    next() // 无需登录的路由直接放行
  }
})

export default router