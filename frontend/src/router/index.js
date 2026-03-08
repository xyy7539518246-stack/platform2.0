// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'

// 1. 导入页面组件（先创建一个首页示例）
import Home from '../pages/Home.vue'

// 2. 定义路由规则
const routes = [
  {
    path: '/',          // 浏览器访问的路径
    name: 'Home',       // 路由名称（可选）
    component: Home     // 对应显示的页面组件
  }
  // 后续可以在这里添加更多页面，比如登录页、个人中心页
]

// 3. 创建路由实例
const router = createRouter({
  history: createWebHistory(), // 使用 HTML5 历史模式（推荐）
  routes                      // 传入路由规则
})

// 4. 导出路由实例，供 main.js 使用
export default router