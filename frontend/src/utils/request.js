// src/utils/request.js
import axios from 'axios'

// 1. 创建 axios 实例
const request = axios.create({
  // 基础接口地址，根据你的项目修改
  baseURL: '/api',
  // 请求超时时间
  timeout: 10000,
  // 默认请求头
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 2. 请求拦截器
request.interceptors.request.use(
  config => {
    // 从本地存储获取 token（如果有）
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 3. 响应拦截器
request.interceptors.response.use(
  response => {
    // 直接返回后端返回的数据
    return response.data
  },
  error => {
    // 统一错误处理
    const { response } = error
    if (response) {
      switch (response.status) {
        case 401:
          // 未登录或 token 过期，跳转到登录页
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          console.error('没有权限访问该资源')
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器内部错误')
          break
        default:
          console.error('请求失败:', response.data?.message || '未知错误')
      }
    } else {
      console.error('网络连接失败，请检查网络')
    }
    return Promise.reject(error)
  }
)

export default request