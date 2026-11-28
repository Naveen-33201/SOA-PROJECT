import { useEffect, useMemo, useState } from 'react'
import { Search, SlidersHorizontal } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import Loading from '../components/Loading.jsx'
import MedicineCard from '../components/MedicineCard.jsx'
import MedicineDetails from '../components/MedicineDetails.jsx'
import OrderModal from '../components/OrderModal.jsx'
import useAuth from '../context/useAuth.js'
import { getErrorMessage } from '../services/api.js'
import medicineService from '../services/medicineService.js'

export default function Medicines() {
  const [medicines, setMedicines] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [query, setQuery] = useState(() => new URLSearchParams(window.location.search).get('search') || '')
  const [category, setCategory] = useState('All categories')
  const [selected, setSelected] = useState(null)
  const [details, setDetails] = useState(null)
  const [notice, setNotice] = useState('')
  const { user } = useAuth()
  const navigate = useNavigate()

  const loadMedicines = () => {
    medicineService.getAll()
      .then((items) => {
        setMedicines(Array.isArray(items) ? items : [])
        setError('')
      })
      .catch((requestError) => setError(getErrorMessage(requestError, 'Could not load the medicine catalogue.')))
      .finally(() => setLoading(false))
  }

  useEffect(() => { loadMedicines() }, [])

  const categories = useMemo(() => ['All categories', ...new Set(medicines.map((item) => item.category).filter(Boolean))], [medicines])
  const filtered = medicines.filter((item) => {
    const matchesQuery = `${item.name || ''} ${item.category || ''}`.toLowerCase().includes(query.toLowerCase())
    return matchesQuery && (category === 'All categories' || item.category === category)
  })

  const startOrder = (medicine) => {
    if (!user) {
      navigate('/login', { state: { from: { pathname: '/medicines' } } })
    } else if (user.role !== 'CUSTOMER') {
      setNotice('Only customer accounts can place orders.')
    } else {
      setSelected(medicine)
    }
  }

  return (
    <div className="catalog-page">
      <section className="page-banner"><div className="container"><span className="eyebrow">THE MEDFLOW CATALOGUE</span><h1>Find your essentials.</h1><p>Browse medicines currently available from our catalogue.</p><div className="catalog-breadcrumb">Home <span>/</span> Medicines</div></div></section>
      <section className="container catalog-content">
        <div className="catalog-toolbar">
          <div><span className="eyebrow">AVAILABLE MEDICINES</span><h2>Our catalogue</h2><p>{loading ? 'Loading the latest selection...' : `${filtered.length} ${filtered.length === 1 ? 'item' : 'items'} available`}</p></div>
          <div className="catalog-filters">
            <label className="catalog-search"><Search size={17} /><input type="search" placeholder="Search medicines..." value={query} onChange={(event) => setQuery(event.target.value)} aria-label="Search medicines" /></label>
            <label className="catalog-category"><SlidersHorizontal size={16} /><select value={category} onChange={(event) => setCategory(event.target.value)} aria-label="Filter by category">{categories.map((item) => <option key={item}>{item}</option>)}</select></label>
          </div>
        </div>
        {error && <div className="alert alert-danger" role="alert">{error}<button className="btn btn-sm btn-outline-danger ms-3" onClick={loadMedicines} type="button">Try again</button></div>}
        {loading ? <Loading label="Fetching medicine catalogue..." /> : filtered.length > 0 ? (
          <div className="medicine-grid catalog-grid">{filtered.map((medicine) => <MedicineCard key={medicine.id} medicine={medicine} onOrder={startOrder} onView={setDetails} />)}</div>
        ) : !error ? (
          <div className="empty-state"><span className="empty-icon"><Search size={22} /></span><h3>No matching medicines found</h3><p>Try a different search or category, or check back later for new items.</p><button className="btn btn-outline-primary" type="button" onClick={() => { setQuery(''); setCategory('All categories') }}>Clear filters</button></div>
        ) : null}
      </section>
      {notice && <div className="toast-notice" role="status">{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dismiss">×</button></div>}
      <OrderModal medicine={selected} onClose={() => setSelected(null)} onSuccess={() => { setSelected(null); setNotice('Your order has been placed successfully.') }} />
      <MedicineDetails medicine={details} onClose={() => setDetails(null)} />
    </div>
  )
}
