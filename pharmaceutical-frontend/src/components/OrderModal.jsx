import { useState } from 'react'
import { X } from 'lucide-react'
import { getErrorMessage } from '../services/api.js'
import orderService from '../services/orderService.js'

export default function OrderModal({ medicine, onClose, onSuccess }) {
  const [quantity, setQuantity] = useState(1)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  if (!medicine) return null

  const submit = async (event) => {
    event.preventDefault()
    if (!Number.isInteger(Number(quantity)) || Number(quantity) < 1) {
      setError('Enter a quantity of at least 1.')
      return
    }
    if (Number(quantity) > Number(medicine.stock)) {
      setError(`Only ${medicine.stock} units are currently available.`)
      return
    }
    setLoading(true)
    setError('')
    try {
      const order = await orderService.place(Number(medicine.id), Number(quantity))
      onSuccess(order)
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Could not place your order.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="modal-backdrop-custom" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="order-modal" role="dialog" aria-modal="true" aria-labelledby="order-modal-title">
        <button className="icon-button modal-close" type="button" aria-label="Close dialog" onClick={onClose}><X size={20} /></button>
        <span className="eyebrow">PLACE AN ORDER</span>
        <h2 id="order-modal-title">{medicine.name}</h2>
        <p>{medicine.category} · ₹{Number(medicine.price).toFixed(2)} per unit</p>
        {error && <div className="alert alert-danger py-2 mt-3" role="alert">{error}</div>}
        <form onSubmit={submit}>
          <label className="form-label" htmlFor="order-quantity">Quantity</label>
          <input id="order-quantity" className="form-control" type="number" min="1" max={medicine.stock} value={quantity} onChange={(event) => setQuantity(event.target.value)} required />
          <div className="order-total"><span>Estimated total</span><strong>₹{(Number(medicine.price) * Number(quantity || 0)).toFixed(2)}</strong></div>
          <button className="btn btn-primary w-100 mt-3" type="submit" disabled={loading}>
            {loading ? 'Placing order...' : 'Confirm order'}
          </button>
        </form>
      </section>
    </div>
  )
}
