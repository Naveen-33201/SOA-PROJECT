import api from './api.js'

const medicineService = {
  async getAll() {
    const { data } = await api.get('/medicines')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/medicines/${id}`)
    return data
  },
  async create(medicine) {
    const { data } = await api.post('/medicines', medicine)
    return data
  },
  async update(id, medicine) {
    const { data } = await api.put(`/medicines/${id}`, medicine)
    return data
  },
  async remove(id) {
    const { data } = await api.delete(`/medicines/${id}`)
    return data
  },
}

export default medicineService
