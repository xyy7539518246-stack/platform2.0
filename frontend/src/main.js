// src/main.js
// 1. 导入Vue核心创建方法
import { createApp } from 'vue'
// 2. 导入根组件
import App from './App.vue'

// 3. 导入Element Plus及样式（全局注册核心）
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css' // 必须引入样式，否则组件无样式

// 4. 导入路由配置（原有代码保留）
import router from './router'

// 5. 创建Vue应用实例
const app = createApp(App)

// 6. 全局挂载插件（顺序不影响，建议路由在前、UI库在后）
app.use(router) // 挂载路由（原有逻辑保留）
app.use(ElementPlus) // 全局注册Element Plus，ElMessage等组件可直接使用

// 7. 挂载应用到DOM节点
app.mount('#app')