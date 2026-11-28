import { useCallback, useEffect, useState } from 'react'
import { ArrowRight, ClipboardList, Package, Search, UserRound } from 'lucide-react'
import { Link } from 'react-router-dom'
import Loading from '../components/Loading.jsx'
import MedicineCard from '../components/MedicineCard.jsx'
import MedicineDetails from '../components/MedicineDetails.jsx'
import OrderModal from '../components/OrderModal.jsx'
import useAuth from '../context/useAuth.js'
import { getErrorMessage } from '../services/api.js'
import medicineService from '../services/medicineService.js'
import orderService from '../services/orderService.js'

export default function CustomerDashboard() {
  const { user } = useAuth()
  const [medicines, setMedicines] = useState([])
  const [orders, setOrders] = useState([])
  const [medicineLoading, setMedicineLoading] = useState(true)
  const [ordersLoading, setOrdersLoading] = useState(true)
  const [medicineError, setMedicineError] = useState('')
  const [orderError, setOrderError] = useState('')
  const [query, setQuery] = useState('')
  const [selected, setSelected] = useState(null)
  const [details, setDetails] = useState(null)
  const [notice, setNotice] = useState('')

  const loadMedicines = useCallback(async () => {
    try {
      const items = await medicineService.getAll()
      setMedicines(Array.isArray(items) ? items : [])
      setMedicineError('')
    } catch (error) {
      setMedicineError(getErrorMessage(error, 'Could not load medicines.'))
    } finally {
      setMedicineLoading(false)
    }
  }, [])
  const loadOrders = useCallback(async () => {
    try {
      const items = await orderService.getMine()
      setOrders(Array.isArray(items) ? items : [])
      setOrderError('')
    } catch (error) {
      setOrderError(getErrorMessage(error, 'Could not load your orders.'))
    } finally {
      setOrdersLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    medicineService.getAll()
      .then((items) => {
        if (active) setMedicines(Array.isArray(items) ? items : [])
      })
      .catch((error) => {
        if (active) setMedicineError(getErrorMessage(error, 'Could not load medicines.'))
      })
      .finally(() => {
        if (active) setMedicineLoading(false)
      })
    orderService.getMine()
      .then((items) => {
        if (active) setOrders(Array.isArray(items) ? items : [])
      })
      .catch((error) => {
        if (active) setOrderError(getErrorMessage(error, 'Could not load your orders.'))
      })
      .finally(() => {
        if (active) setOrdersLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const filtered = medicines.filter((item) => `${item.name || ''} ${item.category || ''}`.toLowerCase().includes(query.toLowerCase()))

  return (
    <div className="dashboard-page">
      <section className="dashboard-welcome"><div className="container welcome-row"><div><span className="eyebrow">YOUR MEDFLOW SPACE</span><h1>Welcome, {user?.name || 'there'}.</h1><p>Your healthcare essentials, all in one place.</p></div><div className="welcome-avatar"><UserRound size={23} /></div></div></section>
      <div className="container dashboard-content">
        <div className="dashboard-stats">
          <article className="stat-card"><span className="stat-icon blue"><Package size={20} /></span><div><span>Catalogue</span><strong>{medicineLoading ? '—' : medicines.length}</strong><small>medicines available</small></div></article>
          <article className="stat-card"><span className="stat-icon teal"><ClipboardList size={20} /></span><div><span>Your orders</span><strong>{ordersLoading ? '—' : orders.length}</strong><small>orders placed</small></div></article>
          <article className="stat-card stat-profile"><span className="stat-icon violet"><UserRound size={20} /></span><div><span>Account</span><strong>{user?.role || 'CUSTOMER'}</strong><small>{user?.email}</small></div></article>
        </div>
        <div className="dashboard-section-heading"><div><span className="eyebrow">FIND WHAT YOU NEED</span><h2>Available medicines</h2><p>Choose from what’s currently available in the catalogue.</p></div><label className="dashboard-search"><Search size={17} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search medicines..." aria-label="Search medicines" /></label></div>
        {medicineError && <div className="alert alert-danger" role="alert">{medicineError}<button type="button" className="btn btn-sm btn-outline-danger ms-2" onClick={loadMedicines}>Try again</button></div>}
        {medicineLoading ? <Loading label="Loading available medicines..." /> : filtered.length ? <div className="medicine-grid">{filtered.slice(0, 6).map((medicine) => <MedicineCard key={medicine.id} medicine={medicine} onOrder={setSelected} onView={setDetails} />)}</div> : !medicineError && <div className="empty-state compact-empty"><h3>No matching medicines</h3><p>Try a different search, or browse the full catalogue.</p><Link to="/medicines" className="btn btn-outline-primary">View catalogue</Link></div>}
        <section className="recent-orders">
          <div className="dashboard-section-heading"><div><span className="eyebrow">ORDER ACTIVITY</span><h2>Your recent orders</h2><p>Stay up to date with your latest purchases.</p></div><Link className="section-link" to="/my-orders">View all orders <ArrowRight size={16} /></Link></div>
          {orderError && <div className="alert alert-danger" role="alert">{orderError}<button type="button" className="btn btn-sm btn-outline-danger ms-2" onClick={loadOrders}>Try again</button></div>}
          {ordersLoading ? <Loading label="Loading your orders..." /> : orders.length ? (
            <div className="table-responsive order-table-wrap"><table className="table align-middle order-table"><thead><tr><th>Order</th><th>Medicine</th><th>Quantity</th><th>Total</th><th>Status</th></tr></thead><tbody>{orders.slice(0, 5).map((order) => <tr key={order.id}><td>#{order.id}</td><td>Medicine #{order.medicineId}</td><td>{order.quantity}</td><td>₹{Number(order.totalPrice || 0).toFixed(2)}</td><td><span className="status-pill">{order.status || '—'}</span></td></tr>)}</tbody></table></div>
          ) : !orderError && <div className="empty-orders"><span className="empty-icon"><ClipboardList size={21} /></span><div><strong>No orders just yet</strong><p>Your placed orders will appear here.</p></div><Link to="/medicines">Browse medicines <ArrowRight size={15} /></Link></div>}
        </section>
      </div>
      {notice && <div className="toast-notice" role="status">{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dismiss">×</button></div>}
      <OrderModal medicine={selected} onClose={() => setSelected(null)} onSuccess={() => { setSelected(null); setNotice('Your order has been placed successfully.'); loadMedicines(); loadOrders() }} />
      <MedicineDetails medicine={details} onClose={() => setDetails(null)} />
    </div>
  )
}
