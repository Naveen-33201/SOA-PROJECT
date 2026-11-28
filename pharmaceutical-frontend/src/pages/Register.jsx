import { useState } from 'react'
import { ArrowLeft, ArrowRight, Eye, EyeOff, UserRoundPlus } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import authService from '../services/authService.js'
import { getErrorMessage } from '../services/api.js'

export default function Register() {
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'CUSTOMER' })
  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const update = (event) => setForm((current) => ({ ...current, [event.target.name]: event.target.value }))

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    if (form.name.trim().length < 2) {
      setError('Please enter your full name.')
      return
    }
    if (form.password.length < 6) {
      setError('Your password must be at least 6 characters.')
      return
    }
    setLoading(true)
    try {
      await authService.register({ ...form, name: form.name.trim(), email: form.email.trim() })
      navigate('/login', { replace: true, state: { message: 'Your account is ready. Sign in to continue.' } })
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Could not create your account.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-page">
      <div className="container auth-layout">
        <aside className="auth-aside register-aside">
          <Link to="/" className="back-home"><ArrowLeft size={16} /> Back to home</Link>
          <span className="eyebrow">A LITTLE MORE PEACE OF MIND</span>
          <h1>Welcome to<br /><span>better care.</span></h1>
          <p>Create your MedFlow account for a simpler way to manage your healthcare experience.</p>
          <div className="auth-aside-note"><UserRoundPlus size={20} /><span><strong>One account, made for you</strong><small>Choose the account type that fits your needs.</small></span></div>
          <div className="auth-art"><span className="auth-art-ring" /><span className="auth-art-cross"><UserRoundPlus size={64} /></span><span className="auth-art-dot" /></div>
        </aside>
        <div className="auth-form-side">
          <div className="auth-form-card">
            <span className="eyebrow">GET STARTED</span>
            <h2>Create your account</h2>
            <p className="auth-subtitle">A few details and you’re on your way.</p>
            {error && <div className="alert alert-danger" role="alert">{error}</div>}
            <form onSubmit={submit}>
              <label className="form-label" htmlFor="register-name">Full name</label>
              <input id="register-name" className="form-control" name="name" autoComplete="name" placeholder="Your full name" value={form.name} onChange={update} minLength="2" required />
              <label className="form-label mt-3" htmlFor="register-email">Email address</label>
              <input id="register-email" className="form-control" type="email" name="email" autoComplete="email" placeholder="you@example.com" value={form.email} onChange={update} required />
              <label className="form-label mt-3" htmlFor="register-password">Password</label>
              <div className="password-field"><input id="register-password" className="form-control" type={showPassword ? 'text' : 'password'} name="password" autoComplete="new-password" placeholder="At least 6 characters" value={form.password} onChange={update} minLength="6" required /><button type="button" className="password-toggle" onClick={() => setShowPassword(!showPassword)} aria-label={showPassword ? 'Hide password' : 'Show password'}>{showPassword ? <EyeOff size={18} /> : <Eye size={18} />}</button></div>
              <label className="form-label mt-3" htmlFor="register-role">I am registering as</label>
              <select id="register-role" className="form-select" name="role" value={form.role} onChange={update}>
                <option value="CUSTOMER">Customer</option><option value="PHARMACY">Pharmacy</option>
              </select>
              <button className="btn btn-primary w-100 mt-4" type="submit" disabled={loading}>{loading ? 'Creating account...' : <>Create account <ArrowRight size={16} /></>}</button>
            </form>
            <p className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></p>
            <div className="secure-caption">By creating an account, you agree to use MedFlow responsibly.</div>
          </div>
        </div>
      </div>
    </section>
  )
}
