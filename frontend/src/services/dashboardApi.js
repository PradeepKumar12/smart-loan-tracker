import api from './api'

export async function getDashboard(month) {
  const response = await api.get('/api/dashboard', {
    params: month ? { month } : {},
  })
  return response.data
}
