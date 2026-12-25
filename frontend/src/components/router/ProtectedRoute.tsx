import { useEffect } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { isTokenExpired } from '@/utils/token'
import { Navigate, Outlet } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'

export const ProtectedRoute = () => {
  const accessToken = useAuthStore((s) => s.accessToken)
  const refreshToken = useAuthStore((s) => s.refreshToken)
  const logout = useAuthStore((s) => s.logout)
  const queryClient = useQueryClient()

  useEffect(() => useAuthStore.subscribe((state, previous) => {
    if (state.accessToken !== previous.accessToken) {
      void queryClient.cancelQueries()
      queryClient.clear()
    }
  }), [queryClient])

  // Если нет access токена, но есть refresh — не логинимся сразу,
  // apiClient сам попробует обновить токен при первом запросе.
  // Если нет ни того ни другого — редирект на логин.
  const hasAnyToken = accessToken || refreshToken
  const isAuthenticated = hasAnyToken

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  return <Outlet />
}
