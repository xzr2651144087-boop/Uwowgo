import axios from 'axios'
import type { AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { API_BASE_URL, USER_STORAGE_KEY } from '@/constants'

type ApiEnvelope<T> = {
  code: number
  message: string
  data: T
}

const client = axios.create({
  baseURL: API_BASE_URL,
  timeout: 12000,
})

client.interceptors.request.use((config) => {
  const rawUser = localStorage.getItem(USER_STORAGE_KEY)
  if (rawUser) {
    const user = JSON.parse(rawUser)
    config.headers = config.headers || {}
    config.headers['X-User-Id'] = String(user.userId)
    config.headers['X-User-Role'] = user.role
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiEnvelope<unknown>
    if (payload.code !== 200) {
      ElMessage.error(payload.message || '请求失败')
      return Promise.reject(new Error(payload.message || '请求失败'))
    }
    return response
  },
  (error) => {
    ElMessage.error(error.response?.data?.message || error.message || '网络请求失败')
    return Promise.reject(error)
  },
)

const request = {
  get<T>(url: string, config?: AxiosRequestConfig) {
    return client.get<ApiEnvelope<T>>(url, config).then((response) => response.data.data)
  },
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return client.post<ApiEnvelope<T>>(url, data, config).then((response) => response.data.data)
  },
  put<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return client.put<ApiEnvelope<T>>(url, data, config).then((response) => response.data.data)
  },
  delete<T>(url: string, config?: AxiosRequestConfig) {
    return client.delete<ApiEnvelope<T>>(url, config).then((response) => response.data.data)
  },
}

export default request
