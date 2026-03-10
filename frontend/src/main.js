import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 新增：导入路由配置
import router from './router'

const app = createApp(App)

app.use(ElementPlus)
app.use(router) // 挂载路由

app.mount('#app')