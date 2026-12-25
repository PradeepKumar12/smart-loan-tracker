import api from './api'

export async function getLoans(params = {}) {
  const response = await api.get('/api/loans', { params })
  return response.data
}

export async function getLoan(id) {
  const response = await api.get(`/api/loans/${id}`)
  return response.data
}

export async function createLoan(payload) {
  const response = await api.post('/api/loans', payload)
  return response.data
}

export async function updateLoan(id, payload) {
  const response = await api.put(`/api/loans/${id}`, payload)
  return response.data
}

export async function deleteLoan(id) {
  await api.delete(`/api/loans/${id}`)
}
