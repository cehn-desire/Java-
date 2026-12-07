import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// Axios 实例：统一请求封装
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：携带 JWT
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理业务码与登录失效
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 0) {
      return res
    }
    if (res.code === 401) {
      ElMessage.error(res.message || '登录已过期')
      localStorage.removeItem('token')
      router.push('/login')
      return Promise.reject(new Error(res.message))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message))
  },
  error => {
    ElMessage.error(error.message || '网络异常')
    return Promise.reject(error)
  }
)

export default request
