import api from './api.js'

const orderService = {
  async place(medicineId, quantity) {
    const { data } = await api.post('/orders', { medicineId, quantity })
    return data
  },
  async getMine() {
    const { data } = await api.get('/orders/my-orders')
    return data
  },
  async getAll() {
    const { data } = await api.get('/orders')
    return data
  },
  async getById(id) {
    const { data } = await api.get(`/orders/${id}`)
    return data
  },
  async remove(id) {
    const { data } = await api.delete(`/orders/${id}`)
    return data
  },
}

export default orderService
