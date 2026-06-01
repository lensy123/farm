import axios from 'axios'
import type { AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { getStoredToken } from '@/utils/auth'

/** 后端鉴权相关错误码：401 未登录，1013 Token 无效/过期 */
const AUTH_ERROR_CODES = [401, 1013]

let authRedirecting = false

function redirectToLogin(message: string) {
  if (authRedirecting) return
  authRedirecting = true
  localStorage.removeItem('token')
  if (!window.location.pathname.startsWith('/login')) {
    ElMessage.error(message)
    window.location.href = '/login'
  }
}

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
})

// ==========================================
// 请求拦截器
// ==========================================
service.interceptors.request.use(
  (config) => {
    const token = getStoredToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

// ==========================================
// 响应拦截器
// ==========================================
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (AUTH_ERROR_CODES.includes(res.code)) {
      redirectToLogin(res.message || '登录已过期，请重新登录')
      return Promise.reject(new Error(res.message || '登录已过期'))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        redirectToLogin('登录已过期，请重新登录')
      }
    }
    ElMessage.error('网络异常，请稍后重试')
    return Promise.reject(error)
  },
)

export function get<T = any>(url: string, params?: Record<string, any>, config?: AxiosRequestConfig): Promise<T> {
  return service.get(url, { params, ...config })
}

export function post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
  return service.post(url, data, config)
}

export function put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
  return service.put(url, data, config)
}

export function del<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
  return service.delete(url, config)
}

export default service
