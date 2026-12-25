import api from './api'

export async function getCardPayments(params = {}) {
  const response = await api.get('/api/card-payments', { params })
  return response.data
}

export async function createCardPayment(payload) {
  const response = await api.post('/api/card-payments', payload)
  return response.data
}

export async function updateCardPayment(id, payload) {
  const response = await api.put(`/api/card-payments/${id}`, payload)
  return response.data
}

export async function deleteCardPayment(id) {
  await api.delete(`/api/card-payments/${id}`)
}
