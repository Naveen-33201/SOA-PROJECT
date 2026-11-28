import { useState } from 'react'
import { ArrowLeft, ArrowRight, Eye, EyeOff, ShieldCheck } from 'lucide-react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import useAuth from '../context/useAuth.js'
import { getErrorMessage } from '../services/api.js'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const successMessage = location.state?.message

  const submit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      const profile = await login({ email: email.trim(), password })
      const destination = location.state?.from?.pathname || location.state?.from
      navigate(destination || (profile.role === 'PHARMACY' ? '/pharmacy' : '/customer'), { replace: true })
    } catch (requestError) {
      setError(getErrorMessage(requestError, requestError.message || 'Unable to sign in. Please check your details.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-page">
      <div className="container auth-layout">
        <aside className="auth-aside">
          <Link to="/" className="back-home"><ArrowLeft size={16} /> Back to home</Link>
          <span className="eyebrow">WELCOME BACK</span>
          <h1>Your care,<br /><span>all in one place.</span></h1>
          <p>Sign in to browse medicines, place orders, and keep your healthcare journey organized.</p>
          <div className="auth-aside-note"><ShieldCheck size={20} /><span><strong>Private by design</strong><small>Your account information stays yours.</small></span></div>
          <div className="auth-art"><span className="auth-art-ring" /><span className="auth-art-cross"><ShieldCheck size={64} /></span><span className="auth-art-dot" /></div>
        </aside>
        <div className="auth-form-side">
          <div className="auth-form-card">
            <span className="eyebrow">ACCOUNT ACCESS</span>
            <h2>Sign in to MedFlow</h2>
            <p className="auth-subtitle">Enter your details to continue.</p>
            {successMessage && <div className="alert alert-success py-2" role="status">{successMessage}</div>}
            {error && <div className="alert alert-danger" role="alert">{error}</div>}
            <form onSubmit={submit}>
              <label className="form-label" htmlFor="login-email">Email address</label>
              <input id="login-email" className="form-control form-control-lg" type="email" autoComplete="email" placeholder="you@example.com" value={email} onChange={(event) => setEmail(event.target.value)} required />
              <label className="form-label mt-3" htmlFor="login-password">Password</label>
              <div className="password-field"><input id="login-password" className="form-control form-control-lg" type={showPassword ? 'text' : 'password'} autoComplete="current-password" placeholder="Enter your password" value={password} onChange={(event) => setPassword(event.target.value)} required /><button type="button" className="password-toggle" onClick={() => setShowPassword(!showPassword)} aria-label={showPassword ? 'Hide password' : 'Show password'}>{showPassword ? <EyeOff size={18} /> : <Eye size={18} />}</button></div>
              <button className="btn btn-primary btn-lg w-100 mt-4" type="submit" disabled={loading}>{loading ? 'Signing in...' : <>Sign in <ArrowRight size={17} /></>}</button>
            </form>
            <p className="auth-switch">New to MedFlow? <Link to="/register">Create an account</Link></p>
            <div className="secure-caption"><ShieldCheck size={14} /> Secure access to your MedFlow account</div>
          </div>
        </div>
      </div>
    </section>
  )
}
