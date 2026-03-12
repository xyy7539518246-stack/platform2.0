import axios from 'axios'
import { ElMessage } from 'element-plus'

// 1. 创建 axios 实例（统一用 request 变量名，与导出保持一致）
const request = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 2. 请求拦截器（修复：把 service 改成 request）
request.interceptors.request.use(
  (config) => {
    // 优先读sessionStorage（登录默认存储位置），兼容localStorage
    const token = sessionStorage.getItem('token') || localStorage.getItem('token')
    if (token) {
      // 拼接Bearer格式，与后端解析逻辑对齐
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 3. 响应拦截器（补充ElMessage提示，逻辑保留）
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    const { response } = error
    let errorMsg = '请求失败'
    
    if (response) {
      switch (response.status) {
        case 401:
          // 清除所有Token存储（兼容sessionStorage）
          localStorage.removeItem('token')
          sessionStorage.removeItem('token')
          window.location.href = '/login'
          errorMsg = '登录状态已过期，请重新登录'
          break
        case 403:
          errorMsg = '没有权限访问该资源'
          console.error('没有权限访问该资源')
          break
        case 404:
          errorMsg = '请求的资源不存在'
          console.error('请求的资源不存在')
          break
        case 500:
          errorMsg = '服务器内部错误'
          console.error('服务器内部错误')
          break
        default:
          errorMsg = response.data?.message || response.data?.msg || '未知错误'
          console.error('请求失败:', errorMsg)
      }
    } else {
      errorMsg = '网络连接失败，请检查网络'
      console.error('网络连接失败，请检查网络')
    }

    ElMessage.error(errorMsg)
    return Promise.reject(error)
  }
)

export default request // 保持原有导出名称，确保其他文件导入后可用