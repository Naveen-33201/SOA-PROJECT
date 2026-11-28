import { useState } from 'react'
import { Activity, Menu, X } from 'lucide-react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import useAuth from '../context/useAuth.js'

export default function Navbar() {
  const [open, setOpen] = useState(false)
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    setOpen(false)
    navigate('/')
  }
  const closeMenu = () => setOpen(false)

  return (
    <header className="site-header" id="top">
      <nav className="navbar navbar-expand-lg container site-nav" aria-label="Main navigation">
        <Link className="brand" to="/" onClick={closeMenu}>
          <span className="brand-mark"><Activity size={21} strokeWidth={2.5} /></span>
          <span>Med<span className="brand-accent">Flow</span><small>PHARMACY, MADE SIMPLE</small></span>
        </Link>
        <button className="nav-toggle" type="button" onClick={() => setOpen(!open)} aria-label="Toggle navigation" aria-expanded={open}>
          {open ? <X size={22} /> : <Menu size={22} />}
        </button>
        <div className={`nav-content ${open ? 'is-open' : ''}`}>
          <div className="nav-links">
            <NavLink to="/" end onClick={closeMenu}>Home</NavLink>
            <NavLink to="/medicines" onClick={closeMenu}>Medicines</NavLink>
            <a href="/#about" onClick={closeMenu}>About us</a>
            <a href="/#contact" onClick={closeMenu}>Contact</a>
          </div>
          <div className="nav-actions">
            {user ? (
              <>
                <Link className="nav-account" to={user.role === 'PHARMACY' ? '/pharmacy' : '/customer'} onClick={closeMenu}>
                  {user.name || 'My account'}
                </Link>
                <button className="btn btn-outline-primary btn-sm rounded-pill px-3" type="button" onClick={handleLogout}>Log out</button>
              </>
            ) : (
              <>
                <Link className="nav-login" to="/login" onClick={closeMenu}>Log in</Link>
                <Link className="btn btn-primary btn-sm rounded-pill px-3 py-2" to="/register" onClick={closeMenu}>Create account</Link>
              </>
            )}
          </div>
        </div>
      </nav>
    </header>
  )
}
