import { useCallback, useEffect, useState } from 'react'
import { ClipboardList, PackageCheck } from 'lucide-react'
import useAuth from '../context/useAuth.js'
import Loading from '../components/Loading.jsx'
import { getErrorMessage } from '../services/api.js'
import orderService from '../services/orderService.js'

export default function MyOrders() {
  const { user } = useAuth()
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const loadOrders = useCallback(async () => {
    try {
      const data = await orderService.getMine()
      setOrders(Array.isArray(data) ? data : [])
      setError('')
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Could not load your orders.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    orderService.getMine()
      .then((data) => {
        if (active) setOrders(Array.isArray(data) ? data : [])
      })
      .catch((requestError) => {
        if (active) setError(getErrorMessage(requestError, 'Could not load your orders.'))
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  return (
    <div className="dashboard-page">
      <section className="dashboard-welcome"><div className="container welcome-row"><div><span className="eyebrow">ORDER HISTORY</span><h1>Your orders.</h1><p>Order updates for {user?.name || 'your account'}.</p></div><span className="welcome-avatar"><ClipboardList size={23} /></span></div></section>
      <section className="container dashboard-content order-history-content">
        <div className="dashboard-section-heading"><div><span className="eyebrow">YOUR ACTIVITY</span><h2>All orders</h2><p>Orders placed from your account are listed below.</p></div></div>
        {error && <div className="alert alert-danger" role="alert">{error}<button type="button" className="btn btn-sm btn-outline-danger ms-2" onClick={loadOrders}>Try again</button></div>}
        {loading ? <Loading label="Loading your order history..." /> : orders.length ? (
          <div className="order-history-list">{orders.map((order) => <article className="history-card" key={order.id}><span className="history-icon"><PackageCheck size={21} /></span><div className="history-main"><span className="eyebrow">ORDER #{order.id}</span><h3>Medicine #{order.medicineId}</h3><p>Quantity: {order.quantity} <span>·</span> Customer #{order.userId}</p></div><div className="history-total"><span>Total</span><strong>₹{Number(order.totalPrice || 0).toFixed(2)}</strong></div><span className="status-pill">{order.status || '—'}</span></article>)}</div>
        ) : !error && <div className="empty-state"><span className="empty-icon"><ClipboardList size={22} /></span><h3>No orders found</h3><p>Your order history will appear here after you place an order.</p></div>}
      </section>
    </div>
  )
}
