import { X } from 'lucide-react'

export default function MedicineDetails({ medicine, onClose }) {
  if (!medicine) return null
  return (
    <div className="modal-backdrop-custom" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="order-modal" role="dialog" aria-modal="true" aria-labelledby="medicine-details-title">
        <button className="icon-button modal-close" type="button" aria-label="Close dialog" onClick={onClose}><X size={20} /></button>
        <span className="eyebrow">MEDICINE DETAILS</span>
        <h2 id="medicine-details-title">{medicine.name}</h2>
        <div className="details-list">
          <div><span>Category</span><strong>{medicine.category || '—'}</strong></div>
          <div><span>Price</span><strong>₹{Number(medicine.price || 0).toFixed(2)}</strong></div>
          <div><span>Available stock</span><strong>{medicine.stock ?? 0} units</strong></div>
          <div><span>Medicine ID</span><strong>#{medicine.id}</strong></div>
        </div>
        <p className="details-disclaimer">Please consult a healthcare professional before using any medicine.</p>
      </section>
    </div>
  )
}
