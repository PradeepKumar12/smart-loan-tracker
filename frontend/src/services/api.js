import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  withCredentials: true,
  withXSRFToken: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401
        && !error.config?.url?.includes('/api/auth/login')) {
      window.dispatchEvent(new CustomEvent('loantracker:unauthorized'))
    }
    return Promise.reject(error)
  },
)

export async function getHealth() {
  const response = await api.get('/api/health')
  return response.data
}

export default api
