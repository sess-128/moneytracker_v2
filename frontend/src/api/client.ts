import axios from 'axios'
import { useAuthStore } from '@/store/authStore'
import { isTokenExpired } from '@/utils/token'
import { API_ENDPOINTS } from './endpoints'

export const apiClient = axios.create({
  baseURL: '/',
  headers: { 'Content-Type': 'application/json' },
  paramsSerializer: {
    indexes: null,
  },
})

let isRefreshing = false
let failedQueue: Array<{
  resolve: (token: string) => void
  reject: (error: unknown) => void
}> = []

function processQueue(error: unknown, token: string | null = null) {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error)
    } else {
      prom.resolve(token!)
    }
  })
  failedQueue = []
}

apiClient.interceptors.request.use(async (config) => {
  const isPublic = config.url === API_ENDPOINTS.auth.login || config.url === API_ENDPOINTS.auth.register
  if (isPublic) return config

  const { accessToken } = useAuthStore.getState()

  if (!accessToken || isTokenExpired(accessToken)) {
    console.log('[apiClient] Token expired/expiring, accessToken:', !!accessToken, 'hasRefresh:', useAuthStore.getState().hasValidRefreshToken(), 'isRefreshing:', isRefreshing)
    if (useAuthStore.getState().hasValidRefreshToken() && !isRefreshing) {
      isRefreshing = true
      try {
        const { refreshToken } = useAuthStore.getState()
        console.log('[apiClient] Refreshing token...')
        const response = await axios.post(API_ENDPOINTS.auth.refresh, { refreshToken }, { baseURL: '/' })
        console.log('[apiClient] Refresh success')
        const { accessToken: newAccessToken, refreshToken: newRefreshToken } = response.data
        useAuthStore.getState().setTokens(newAccessToken, newRefreshToken)
        processQueue(null, newAccessToken)
        config.headers.Authorization = `Bearer ${newAccessToken}`
        return config
      } catch (error) {
        console.error('[apiClient] Refresh failed:', error)
        processQueue(error, null)
        useAuthStore.getState().logout()
        return Promise.reject(error)
      } finally {
        isRefreshing = false
      }
    }
    console.log('[apiClient] No refresh token or already refreshing, logging out')
    useAuthStore.getState().logout()
    return Promise.reject(new axios.CanceledError('Срок сессии истёк'))
  }

  config.headers.Authorization = `Bearer ${accessToken}`
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const { accessToken, refreshToken } = useAuthStore.getState()

    if (error.response?.status === 401 && accessToken && refreshToken && !originalRequest._retry) {
      originalRequest._retry = true

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject })
        })
          .then((token) => {
            originalRequest.headers.Authorization = `Bearer ${token}`
            return apiClient(originalRequest)
          })
          .catch((err) => Promise.reject(err))
      }

      isRefreshing = true
      try {
        const response = await axios.post(API_ENDPOINTS.auth.refresh, { refreshToken }, { baseURL: '/' })
        const { accessToken: newAccessToken, refreshToken: newRefreshToken } = response.data
        useAuthStore.getState().setTokens(newAccessToken, newRefreshToken)
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
        processQueue(null, newAccessToken)
        return apiClient(originalRequest)
      } catch (refreshError) {
        processQueue(refreshError, null)
        useAuthStore.getState().logout()
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }

    return Promise.reject(error)
  },
)
