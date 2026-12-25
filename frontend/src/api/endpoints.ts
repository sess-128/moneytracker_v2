const V1 = '/api/v1'

export const API_ENDPOINTS = {
  auth: {
    login: `${V1}/users/login`,
    register: `${V1}/users/registration`,
     refresh: `${V1}/users/refresh`,
    me: `${V1}/users/me`,
  },
  categories: {
    root: `${V1}/categories`,
    byId: (id: string) => `${V1}/categories/${id}`,
  },
  transactions: {
    root: `${V1}/transactions`,
    byId: (id: string) => `${V1}/transactions/${id}`,
    byFilter: `${V1}/transactions/by-filter`,
  },
  analytics: {
    byFilter: `${V1}/analytics/summary/by-filter`,
    summary: `${V1}/analytics/summary`,
    summaryByType: `${V1}/analytics/summary/by-type`,
  },
} as const