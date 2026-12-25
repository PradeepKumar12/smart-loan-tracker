import api from './api'

export async function getPayments(params = {}) {
  const response = await api.get('/api/payments', { params })
  return response.data
}

export async function createPayment(payload) {
  const response = await api.post('/api/payments', payload)
  return response.data
}

export async function updatePayment(id, payload) {
  const response = await api.put(`/api/payments/${id}`, payload)
  return response.data
}

export async function deletePayment(id) {
  await api.delete(`/api/payments/${id}`)
}
