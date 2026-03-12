import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: 'http://localhost:8080', // 后端地址
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器：强制携带 Token（核心修复）
service.interceptors.request.use(
  config => {
    // 优先读 sessionStorage（你当前的存储位置），再读 localStorage
    const token = sessionStorage.getItem('token') || localStorage.getItem('token')
    console.log('🔍 读取到的 Token:', token) // 调试日志

    if (token) {
      // 统一拼接成 Bearer 格式（和后端解析逻辑对齐）
      config.headers['Authorization'] = `Bearer ${token}`
      console.log('✅ 请求头 Authorization:', config.headers.Authorization)
    } else {
      console.warn('❌ 未读取到 Token')
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
service.interceptors.response.use(
  response => response.data,
  error => {
    const msg = error.response?.data?.message || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default service