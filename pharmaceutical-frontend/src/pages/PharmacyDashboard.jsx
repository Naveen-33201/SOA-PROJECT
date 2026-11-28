import { useCallback, useEffect, useState } from 'react'
import { ArrowRight, ClipboardList, Package, Plus, Store, Trash2 } from 'lucide-react'
import Loading from '../components/Loading.jsx'
import MedicineDetails from '../components/MedicineDetails.jsx'
import OrderDetailsModal from '../components/OrderDetailsModal.jsx'
import useAuth from '../context/useAuth.js'
import { getErrorMessage } from '../services/api.js'
import medicineService from '../services/medicineService.js'
import orderService from '../services/orderService.js'

const emptyForm = { name: '', category: '', price: '', stock: '' }

export default function PharmacyDashboard() {
  const { user } = useAuth()
  const [medicines, setMedicines] = useState([])
  const [orders, setOrders] = useState([])
  const [medicineLoading, setMedicineLoading] = useState(true)
  const [ordersLoading, setOrdersLoading] = useState(true)
  const [medicineError, setMedicineError] = useState('')
  const [orderError, setOrderError] = useState('')
  const [form, setForm] = useState(emptyForm)
  const [editing, setEditing] = useState(null)
  const [saving, setSaving] = useState(false)
  const [notice, setNotice] = useState('')
  const [formError, setFormError] = useState('')
  const [details, setDetails] = useState(null)
  const [orderDetails, setOrderDetails] = useState(null)

  const loadMedicines = useCallback(async () => {
    try {
      const items = await medicineService.getAll()
      setMedicines(Array.isArray(items) ? items : [])
      setMedicineError('')
    } catch (error) {
      setMedicineError(getErrorMessage(error, 'Could not load inventory.'))
    } finally {
      setMedicineLoading(false)
    }
  }, [])
  const loadOrders = useCallback(async () => {
    try {
      const items = await orderService.getAll()
      setOrders(Array.isArray(items) ? items : [])
      setOrderError('')
    } catch (error) {
      setOrderError(getErrorMessage(error, 'Could not load all orders.'))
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
        if (active) setMedicineError(getErrorMessage(error, 'Could not load inventory.'))
      })
      .finally(() => {
        if (active) setMedicineLoading(false)
      })
    orderService.getAll()
      .then((items) => {
        if (active) setOrders(Array.isArray(items) ? items : [])
      })
      .catch((error) => {
        if (active) setOrderError(getErrorMessage(error, 'Could not load all orders.'))
      })
      .finally(() => {
        if (active) setOrdersLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const clearForm = () => {
    setForm(emptyForm)
    setEditing(null)
    setFormError('')
  }

  const startEdit = (medicine) => {
    setEditing(medicine.id)
    setForm({ name: medicine.name || '', category: medicine.category || '', price: String(medicine.price ?? ''), stock: String(medicine.stock ?? '') })
    setFormError('')
    document.getElementById('inventory-form')?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  }

  const submitMedicine = async (event) => {
    event.preventDefault()
    const price = Number(form.price)
    const stock = Number(form.stock)
    if (!form.name.trim() || !form.category.trim() || !Number.isFinite(price) || price < 0 || !Number.isInteger(stock) || stock < 0) {
      setFormError('Enter a name, category, non-negative price, and whole-number stock.')
      return
    }
    setSaving(true)
    setFormError('')
    try {
      const payload = { name: form.name.trim(), category: form.category.trim(), price, stock }
      if (editing) {
        await medicineService.update(editing, payload)
        setNotice('Medicine updated.')
      } else {
        await medicineService.create(payload)
        setNotice('Medicine added to inventory.')
      }
      clearForm()
      await loadMedicines()
    } catch (error) {
      setFormError(getErrorMessage(error, 'Could not save this medicine.'))
    } finally {
      setSaving(false)
    }
  }

  const deleteMedicine = async (medicine) => {
    if (!window.confirm(`Delete ${medicine.name} from the medicine catalogue?`)) return
    try {
      await medicineService.remove(medicine.id)
      setNotice(`${medicine.name} was deleted.`)
      await loadMedicines()
    } catch (error) {
      setMedicineError(getErrorMessage(error, 'Could not delete this medicine.'))
    }
  }

  const viewOrder = async (id) => {
    try {
      setOrderDetails(await orderService.getById(id))
    } catch (error) {
      setOrderError(getErrorMessage(error, `Could not load order #${id}.`))
    }
  }

  return (
    <div className="dashboard-page pharmacy-page">
      <section className="dashboard-welcome"><div className="container welcome-row"><div><span className="eyebrow">PHARMACY WORKSPACE</span><h1>Good to see you, {user?.name || 'team'}.</h1><p>Your inventory and order activity, at a glance.</p></div><span className="welcome-avatar"><Store size={23} /></span></div></section>
      <div className="container dashboard-content">
        <div className="dashboard-stats">
          <article className="stat-card"><span className="stat-icon blue"><Package size={20} /></span><div><span>Total medicines</span><strong>{medicineLoading ? '—' : medicines.length}</strong><small>catalogue items</small></div></article>
          <article className="stat-card"><span className="stat-icon teal"><ClipboardList size={20} /></span><div><span>Total orders</span><strong>{ordersLoading ? '—' : orders.length}</strong><small>all order records</small></div></article>
          <article className="stat-card stat-profile"><span className="stat-icon violet"><Store size={20} /></span><div><span>Signed in as</span><strong>PHARMACY</strong><small>{user?.email}</small></div></article>
        </div>

        <section className="inventory-section">
          <div className="dashboard-section-heading"><div><span className="eyebrow">CATALOGUE MANAGEMENT</span><h2>Inventory</h2><p>Add, update, and maintain medicine availability.</p></div><a className="section-link" href="#inventory-form"><Plus size={16} /> Add medicine</a></div>
          <form id="inventory-form" className="inventory-form" onSubmit={submitMedicine}>
            <div className="inventory-form-title"><span className="feature-icon blue"><Package size={19} /></span><div><strong>{editing ? 'Edit medicine' : 'Add a medicine'}</strong><small>{editing ? `Updating item #${editing}` : 'Enter the item details below.'}</small></div></div>
            <div className="inventory-fields">
              <div><label className="form-label" htmlFor="medicine-name">Medicine name</label><input id="medicine-name" className="form-control" value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} placeholder="e.g. Vitamin C" required /></div>
              <div><label className="form-label" htmlFor="medicine-category">Category</label><input id="medicine-category" className="form-control" value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })} placeholder="e.g. Supplements" required /></div>
              <div><label className="form-label" htmlFor="medicine-price">Price (₹)</label><input id="medicine-price" className="form-control" type="number" min="0" step="0.01" value={form.price} onChange={(event) => setForm({ ...form, price: event.target.value })} placeholder="0.00" required /></div>
              <div><label className="form-label" htmlFor="medicine-stock">Available stock</label><input id="medicine-stock" className="form-control" type="number" min="0" step="1" value={form.stock} onChange={(event) => setForm({ ...form, stock: event.target.value })} placeholder="0" required /></div>
            </div>
            {formError && <div className="alert alert-danger py-2 mt-3 mb-0" role="alert">{formError}</div>}
            <div className="inventory-form-actions"><button className="btn btn-primary" type="submit" disabled={saving}>{saving ? 'Saving...' : editing ? 'Save changes' : <><Plus size={16} /> Add medicine</>}</button>{editing && <button className="btn btn-outline-secondary" type="button" onClick={clearForm}>Cancel edit</button>}</div>
          </form>
          {medicineError && <div className="alert alert-danger mt-3" role="alert">{medicineError}<button type="button" className="btn btn-sm btn-outline-danger ms-2" onClick={loadMedicines}>Try again</button></div>}
          {medicineLoading ? <Loading label="Loading inventory..." /> : medicines.length ? <div className="table-responsive order-table-wrap inventory-table-wrap"><table className="table align-middle order-table"><thead><tr><th>Medicine</th><th>Category</th><th>Price</th><th>Stock</th><th>Actions</th></tr></thead><tbody>{medicines.map((item) => <tr key={item.id}><td><strong>{item.name}</strong><small className="table-subtext">ID #{item.id}</small></td><td>{item.category}</td><td>₹{Number(item.price || 0).toFixed(2)}</td><td><span className={Number(item.stock) ? 'inventory-stock' : 'inventory-stock empty'}>{item.stock} units</span></td><td><div className="table-actions"><button className="btn btn-sm btn-outline-primary" type="button" onClick={() => setDetails(item)}>View</button><button className="btn btn-sm btn-outline-secondary" type="button" onClick={() => startEdit(item)}>Edit</button><button className="icon-button delete-button" type="button" onClick={() => deleteMedicine(item)} aria-label={`Delete ${item.name}`}><Trash2 size={16} /></button></div></td></tr>)}</tbody></table></div> : !medicineError && <div className="empty-state compact-empty"><h3>Your inventory is empty</h3><p>Add your first medicine using the form above.</p></div>}
        </section>

        <section className="recent-orders pharmacy-orders">
          <div className="dashboard-section-heading"><div><span className="eyebrow">FULFILLMENT</span><h2>All orders</h2><p>Review orders placed across the platform.</p></div><span className="section-meta">Most recent records first</span></div>
          {orderError && <div className="alert alert-danger" role="alert">{orderError}<button type="button" className="btn btn-sm btn-outline-danger ms-2" onClick={loadOrders}>Try again</button></div>}
          {ordersLoading ? <Loading label="Loading orders..." /> : orders.length ? <div className="table-responsive order-table-wrap"><table className="table align-middle order-table"><thead><tr><th>Order</th><th>Customer</th><th>Medicine</th><th>Qty</th><th>Total</th><th>Status</th><th /></tr></thead><tbody>{orders.map((order) => <tr key={order.id}><td>#{order.id}</td><td>#{order.userId}</td><td>#{order.medicineId}</td><td>{order.quantity}</td><td>₹{Number(order.totalPrice || 0).toFixed(2)}</td><td><span className="status-pill">{order.status || '—'}</span></td><td><button className="btn btn-sm btn-outline-primary" type="button" onClick={() => viewOrder(order.id)}>Details <ArrowRight size={13} /></button></td></tr>)}</tbody></table></div> : !orderError && <div className="empty-orders"><span className="empty-icon"><ClipboardList size={21} /></span><div><strong>No orders yet</strong><p>Orders from customers will appear here.</p></div></div>}
        </section>
      </div>
      {notice && <div className="toast-notice" role="status">{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dismiss">×</button></div>}
      <MedicineDetails medicine={details} onClose={() => setDetails(null)} />
      <OrderDetailsModal order={orderDetails} onClose={() => setOrderDetails(null)} />
    </div>
  )
}
