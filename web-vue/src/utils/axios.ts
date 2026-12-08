import axios, { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import { useAuthStore } from '@/stores/auth'
import { getToken } from '@/features/auth/lib/storage'
import router from '@/router'

export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}

export function isApiSuccess(response: ApiResponse): boolean {
  return (
    response.code === 200 ||
    response.success === true ||
    response.message?.toLowerCase() === 'success'
  )
}

const service: AxiosInstance = axios.create({
  baseURL: '/token-api', // 使用空字符串，与原项目保持一致
  timeout: 150*1000,
  withCredentials: true,
  headers: {
    'Cache-Control': 'no-store', // 与原项目保持一致
  },
})

function getUserId(): string | null {
  try {
    if (typeof window !== 'undefined') {
      return window.localStorage.getItem('uid')
    }
  } catch {
  }
  return null
}

service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const uid = getUserId()
    if (uid) {
      (config.headers as Record<string, string>)['New-Api-User'] = uid
    }
    // 添加 Authorization 头（如果已手动设置则不覆盖，例如操练场使用令牌认证）
    const existingAuth = (config.headers as Record<string, string>)['Authorization']
    if (!existingAuth) {
      const token = getToken()
      if (token) {
        (config.headers as Record<string, string>)['Authorization'] = `Bearer ${token}`
      }
    }
    return config
  },
  (error: AxiosError) => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response: AxiosResponse) => {
    // 直接返回原始响应数据，保持原始的 {code, message, data} 格式
    return response.data
  },
  (error: AxiosError) => {
    const skip = (error.config as any)?.skipErrorHandler
    if (!skip) {
      const status = error.response?.status
      console.error('API Error:', status)

      if (status === 401 || status === 403) {
        // Unauthorized or Forbidden: clear auth state and redirect to login
        try {
          const authStore = useAuthStore()
          authStore.reset()
          router.push('/sign-in')
        } catch {
          /* empty */
        }
      } else {
        // Other errors: log error message
        const msg = (error.response?.data as any)?.message || error.message || 'Request error'
        console.error('API Error:', msg)
      }
    }
    return Promise.reject(error)
  }
)

export default service
