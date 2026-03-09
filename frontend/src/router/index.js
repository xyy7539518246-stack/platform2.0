import { createRouter, createWebHistory } from 'vue-router'
// 严格匹配 pages 目录下的实际文件名（Home.vue，非 HomeView.vue）
import Home from '../pages/Home.vue'
import CourseListView from '../pages/CourseListView.vue'
import CourseDetailView from '../pages/CourseDetailView.vue'
import ProfileView from '../pages/ProfileView.vue'
import LoginView from '../pages/LoginView.vue'

const routes = [
  {
    path: '/',
    name: 'home',
    component: Home // 对应正确的 Home 组件
  },
  {
    path: '/courses',
    name: 'courses',
    component: CourseListView
  },
  {
    path: '/course/:id',
    name: 'course-detail',
    component: CourseDetailView
  },
  {
    path: '/profile',
    name: 'profile',
    component: ProfileView
  },
  {
    path: '/login',
    name: 'login',
    component: LoginView
  }
]

const router = createRouter({
  // 必须携带 BASE_URL，适配 Vite 环境
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 确保唯一导出，无重复定义
export default router