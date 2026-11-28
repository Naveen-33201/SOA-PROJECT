import { X } from 'lucide-react'

export default function OrderDetailsModal({ order, onClose }) {
  if (!order) return null

  return (
    <div className="modal-backdrop-custom" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="order-modal" role="dialog" aria-modal="true" aria-labelledby="order-details-title">
        <button className="icon-button modal-close" type="button" aria-label="Close dialog" onClick={onClose}><X size={20} /></button>
        <span className="eyebrow">ORDER DETAILS</span>
        <h2 id="order-details-title">Order #{order.id}</h2>
        <div className="details-list">
          <div><span>Customer ID</span><strong>#{order.userId}</strong></div>
          <div><span>Medicine ID</span><strong>#{order.medicineId}</strong></div>
          <div><span>Quantity</span><strong>{order.quantity}</strong></div>
          <div><span>Total price</span><strong>₹{Number(order.totalPrice || 0).toFixed(2)}</strong></div>
          <div><span>Status</span><strong>{order.status || '—'}</strong></div>
        </div>
      </section>
    </div>
  )
}
