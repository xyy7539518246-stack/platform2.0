import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 2. 请求拦截器（修复：去除可能存在的 Bearer 前缀）
request.interceptors.request.use(
  config => {
    let token = localStorage.getItem('token')
    if (token) {
      // 如果 token 已经包含 Bearer 前缀，去掉它
      if (token.startsWith('Bearer ')) {
        token = token.substring(7)
      }
      // 统一添加 Bearer 前缀
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截
service.interceptors.response.use(
  response => response.data,
  error => {
    const msg = error.response?.data?.message || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default service