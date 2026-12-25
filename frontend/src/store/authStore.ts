import { create } from 'zustand'
import { isTokenExpired } from '@/utils/token'
import type { UserInfoResponse } from '@/types/api.types'

interface AuthState {
  accessToken: string | null
  refreshToken: string | null
  user: UserInfoResponse | null
  setTokens: (accessToken: string, refreshToken: string) => void
  setUser: (user: UserInfoResponse) => void
  logout: () => void
  isAuthenticated: () => boolean
  hasValidRefreshToken: () => boolean
}

const storedAccessToken = localStorage.getItem('auth_access_token')
const storedRefreshToken = localStorage.getItem('auth_refresh_token')

const initialAccessToken = storedAccessToken && !isTokenExpired(storedAccessToken) ? storedAccessToken : null
const initialRefreshToken = initialAccessToken ? storedRefreshToken : null

if (storedAccessToken && !initialAccessToken) localStorage.removeItem('auth_access_token')
if (storedRefreshToken && !initialRefreshToken) localStorage.removeItem('auth_refresh_token')

export const useAuthStore = create<AuthState>()((set, get) => ({
  accessToken: initialAccessToken,
  refreshToken: initialRefreshToken,
  user: null,

  setTokens: (accessToken, refreshToken) => {
    localStorage.setItem('auth_access_token', accessToken)
    localStorage.setItem('auth_refresh_token', refreshToken)
    set({ accessToken, refreshToken, user: null })
  },

  setUser: (user) => set({ user }),

  logout: () => {
    localStorage.removeItem('auth_access_token')
    localStorage.removeItem('auth_refresh_token')
    set({ accessToken: null, refreshToken: null, user: null })
  },

  hasValidRefreshToken: () => Boolean(get().refreshToken),

  isAuthenticated: () => Boolean(get().accessToken),
}))
