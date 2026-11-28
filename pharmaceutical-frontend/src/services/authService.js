import api from './api.js'

const authService = {
  async login(credentials) {
    const { data } = await api.post('/auth/login', credentials)
    return data
  },
  async register(user) {
    const { data } = await api.post('/users/register', user)
    return data
  },
  async getProfile() {
    const { data } = await api.get('/users/me')
    return data
  },
}

export default authService
