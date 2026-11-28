import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || (import.meta.env.DEV ? '' : 'http://localhost:8090'),
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('ps007_token')
  const tokenType = sessionStorage.getItem('ps007_token_type') || 'Bearer'

  if (token) {
    config.headers.Authorization = `${tokenType} ${token}`
  }

  return config
})

export function getErrorMessage(error, fallback = 'Something went wrong. Please try again.') {
  const data = error?.response?.data
  if (typeof data === 'string' && data.trim()) return data
  if (typeof data?.message === 'string') return data.message
  if (typeof data?.error === 'string') return data.error
  if (error?.message === 'Network Error') {
    return 'Unable to reach the API Gateway. Check that the backend is running on port 8090.'
  }
  return fallback
}

export default api
