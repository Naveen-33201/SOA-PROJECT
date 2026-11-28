import { ArrowUpRight, PackageCheck } from 'lucide-react'

const categoryColors = ['mint', 'blue', 'peach', 'lavender']

export default function MedicineCard({ medicine, onOrder, onView }) {
  const color = categoryColors[(Number(medicine.id) || 0) % categoryColors.length]

  return (
    <article className="medicine-card">
      <div className={`medicine-art ${color}`}>
        <span className="medicine-category">{medicine.category || 'General'}</span>
        <div className="medicine-pack"><PackageCheck size={34} strokeWidth={1.5} /></div>
        <span className="medicine-art-label">MEDFLOW<br />HEALTH</span>
      </div>
      <div className="medicine-card-body">
        <div className="medicine-stock">{Number(medicine.stock) > 0 ? 'In stock' : 'Out of stock'}</div>
        <h3>{medicine.name}</h3>
        <div className="medicine-card-bottom">
          <div>
            <span className="price-label">Price</span>
            <strong>₹{Number(medicine.price || 0).toFixed(2)}</strong>
          </div>
          <span className="stock-count">{Number(medicine.stock) || 0} available</span>
        </div>
        <div className="medicine-card-actions">
          <button type="button" className="btn btn-outline-primary" onClick={() => onView?.(medicine)}>Details</button>
          <button type="button" className="btn btn-primary" onClick={() => onOrder?.(medicine)} disabled={!Number(medicine.stock)}>
            Add to order <ArrowUpRight size={15} />
          </button>
        </div>
      </div>
    </article>
  )
}
