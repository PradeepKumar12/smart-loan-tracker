import api from './api'

export async function getCsrf() {
  const response = await api.get('/api/auth/csrf')
  return response.data
}

export async function login(username, password) {
  await getCsrf()
  const response = await api.post('/api/auth/login', { username, password })
  return response.data
}

export async function getMe() {
  const response = await api.get('/api/auth/me')
  return response.data
}

export async function logout() {
  await getCsrf()
  await api.post('/api/auth/logout')
}
