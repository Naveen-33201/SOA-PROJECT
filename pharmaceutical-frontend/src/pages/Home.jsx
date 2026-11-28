import { useEffect, useState } from 'react'
import { ArrowRight, BadgeCheck, ClipboardList, HeartPulse, Search, ShieldCheck, Truck } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import Loading from '../components/Loading.jsx'
import MedicineCard from '../components/MedicineCard.jsx'
import MedicineDetails from '../components/MedicineDetails.jsx'
import OrderModal from '../components/OrderModal.jsx'
import useAuth from '../context/useAuth.js'
import { getErrorMessage } from '../services/api.js'
import medicineService from '../services/medicineService.js'

export default function Home() {
  const [medicines, setMedicines] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [query, setQuery] = useState('')
  const [selected, setSelected] = useState(null)
  const [details, setDetails] = useState(null)
  const [notice, setNotice] = useState('')
  const { user } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    medicineService.getAll()
      .then((items) => setMedicines(Array.isArray(items) ? items : []))
      .catch((requestError) => setError(getErrorMessage(requestError, 'Could not load medicines.')))
      .finally(() => setLoading(false))
  }, [])

  const handleOrder = (medicine) => {
    if (!user) {
      navigate('/login', { state: { from: '/medicines' } })
      return
    }
    if (user.role !== 'CUSTOMER') {
      setNotice('Ordering is available to customer accounts. Your pharmacy account can manage inventory.')
      return
    }
    setSelected(medicine)
  }

  const filtered = medicines.filter((medicine) => medicine.name?.toLowerCase().includes(query.toLowerCase()))

  return (
    <>
      <section className="hero-section">
        <div className="container hero-grid">
          <div className="hero-copy">
            <span className="eyebrow"><span className="eyebrow-dot" /> YOUR HEALTH, IN GOOD HANDS</span>
            <h1>Wellness that<br />moves <span>with you.</span></h1>
            <p className="hero-description">A thoughtful, reliable way to find the healthcare essentials you need — with trusted service at every step.</p>
            <div className="hero-buttons">
              <Link to="/medicines" className="btn btn-primary btn-lg">Explore medicines <ArrowRight size={17} /></Link>
              <a className="hero-text-link" href="#about">Discover MedFlow <ArrowRight size={15} /></a>
            </div>
            <div className="hero-trust"><div className="trust-avatars"><span>+</span><span>✓</span><span>♡</span></div><div><strong>Here for your wellbeing</strong><small>Care that puts people first</small></div></div>
          </div>
          <div className="hero-visual" aria-label="Illustration of trusted health and medicine">
            <div className="hero-orbit orbit-one" /><div className="hero-orbit orbit-two" />
            <div className="hero-glow" />
            <div className="hero-cross"><HeartPulse size={118} strokeWidth={1.2} /></div>
            <div className="hero-pill pill-one"><span className="pill-half" /><span className="pill-shine" /></div>
            <div className="hero-pill pill-two"><span className="pill-half" /><span className="pill-shine" /></div>
            <div className="hero-card hero-card-top"><span className="hero-card-icon"><ShieldCheck size={18} /></span><span><strong>Trusted care</strong><small>Quality matters</small></span><BadgeCheck size={17} className="hero-check" /></div>
            <div className="hero-card hero-card-bottom"><span className="hero-card-icon teal"><Truck size={18} /></span><span><strong>Care, delivered</strong><small>Simple & dependable</small></span></div>
            <span className="floating-dot dot-a" /><span className="floating-dot dot-b" /><span className="floating-dot dot-c" />
          </div>
        </div>
        <div className="hero-bottom-line"><div className="container"><span>Care, clarity, and confidence.</span><span>HEALTHCARE, REIMAGINED <i /></span></div></div>
      </section>

      <section className="container home-search-wrap" aria-label="Search medicines">
        <div className="search-panel">
          <div><span className="eyebrow">FIND WHAT YOU NEED</span><h2>Search our medicines</h2><p>Browse the available selection from your pharmacy.</p></div>
          <form className="search-input-wrap" onSubmit={(event) => { event.preventDefault(); navigate(`/medicines${query ? `?search=${encodeURIComponent(query)}` : ''}`) }}>
            <Search size={19} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search by medicine name..." aria-label="Search by medicine name" /><button className="btn btn-primary" type="submit">Search</button>
          </form>
        </div>
      </section>

      <section className="section-space container" id="medicines">
        <div className="section-heading">
          <div><span className="eyebrow">A LITTLE CARE, EVERY DAY</span><h2>Popular medicines</h2><p>Explore what’s currently available in our catalogue.</p></div>
          <Link className="section-link" to="/medicines">View all medicines <ArrowRight size={16} /></Link>
        </div>
        {error && <div className="alert alert-warning" role="alert">{error}</div>}
        {loading ? <Loading label="Loading available medicines..." /> : (
          filtered.length ? <div className="medicine-grid">{filtered.slice(0, 3).map((medicine) => <MedicineCard key={medicine.id} medicine={medicine} onOrder={handleOrder} onView={setDetails} />)}</div>
            : !error && <div className="empty-state"><span className="empty-icon"><Search size={22} /></span><h3>No medicines to show yet</h3><p>When medicines are available in the catalogue, you’ll find them here.</p><Link to="/medicines" className="btn btn-outline-primary">Browse catalogue</Link></div>
        )}
      </section>

      <section className="why-section" id="about">
        <div className="container why-grid">
          <div className="why-copy"><span className="eyebrow">A BETTER WAY TO CARE</span><h2>Health essentials,<br /><span>with heart.</span></h2><p>We believe getting the things you need for your health should feel clear, convenient, and cared for. MedFlow brings your medicine catalogue and order experience together in one simple place.</p><Link to="/register" className="btn btn-primary">Get started <ArrowRight size={16} /></Link></div>
          <div className="why-features">
            <article><span className="feature-icon blue"><ShieldCheck size={21} /></span><div><h3>Confidence in every choice</h3><p>Browse a clear catalogue with straightforward availability and pricing.</p></div></article>
            <article><span className="feature-icon teal"><ClipboardList size={21} /></span><div><h3>Your care, organized</h3><p>Keep track of your orders and find your account information in one place.</p></div></article>
            <article><span className="feature-icon violet"><HeartPulse size={21} /></span><div><h3>Designed around you</h3><p>A calmer, more approachable experience for everyday healthcare needs.</p></div></article>
          </div>
        </div>
      </section>

      <section className="container section-space services-section">
        <div className="section-heading centered"><span className="eyebrow">MADE FOR YOUR EVERYDAY</span><h2>Care that fits your life</h2><p>From finding what you need to keeping track of every order.</p></div>
        <div className="service-grid">
          <article className="service-card"><span className="service-number">01</span><span className="feature-icon blue"><Search size={20} /></span><h3>Browse simply</h3><p>Search and filter the medicine catalogue to find available products.</p></article>
          <article className="service-card"><span className="service-number">02</span><span className="feature-icon teal"><ClipboardList size={20} /></span><h3>Order confidently</h3><p>Place an order securely through your customer account.</p></article>
          <article className="service-card"><span className="service-number">03</span><span className="feature-icon violet"><HeartPulse size={20} /></span><h3>Stay in the know</h3><p>Review your order history and see the latest order status.</p></article>
        </div>
      </section>

      <section className="container callout-wrap"><div className="callout-banner"><div><span className="eyebrow">YOUR WELLBEING COMES FIRST</span><h2>A healthier routine starts here.</h2><p>Join MedFlow and make your healthcare experience a little simpler.</p></div><Link to="/register" className="btn btn-light">Create your account <ArrowRight size={16} /></Link><span className="callout-deco deco-one" /><span className="callout-deco deco-two" /></div></section>

      {notice && <div className="toast-notice" role="status">{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dismiss">×</button></div>}
      <OrderModal medicine={selected} onClose={() => setSelected(null)} onSuccess={() => { setSelected(null); setNotice('Your order has been placed successfully.') }} />
      <MedicineDetails medicine={details} onClose={() => setDetails(null)} />
    </>
  )
}
