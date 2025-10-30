import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    // 统一错误提示增强：网络错误、字符串消息、标准 message
    let message = '请求失败'
    const url = error?.config?.url || ''
    const isLoginRequest = typeof url === 'string' && url.includes('/users/login')

    if (!error.response) {
      // 后端未启动或网络不可达
      message = '网络错误：无法连接后端服务'
    } else {
      const data = error.response.data
      if (typeof data === 'string') {
        // 避免展示HTML整页内容
        const isHtml = /<!doctype html>|<html[\s>]/i.test(data)
        message = isHtml ? `请求错误（${error.response.status}）：服务返回HTML内容` : data
      } else if (data && data.message) {
        message = data.message
      } else if (error.message) {
        message = error.message
      }
    }

    if (error.response?.status === 401) {
      // 登录失败（401）时仅提示，不重定向、不清空输入，避免“重置账号密码”问题
      if (isLoginRequest) {
        const hint = message && typeof message === 'string' ? message : '账号或密码错误'
        ElMessage.error(hint)
        return Promise.reject(error)
      }
      const authStore = useAuthStore()
      authStore.logout()
      ElMessage.error(message || '登录状态异常，请重新登录')
      window.location.href = '/login'
      return Promise.reject(error)
    }

    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
