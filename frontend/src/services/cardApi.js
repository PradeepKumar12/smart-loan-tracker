import api from './api'

export async function getCards() {
  const response = await api.get('/api/cards')
  return response.data
}

export async function createCard(payload) {
  const response = await api.post('/api/cards', payload)
  return response.data
}

export async function updateCard(id, payload) {
  const response = await api.put(`/api/cards/${id}`, payload)
  return response.data
}

export async function deleteCard(id) {
  await api.delete(`/api/cards/${id}`)
}
