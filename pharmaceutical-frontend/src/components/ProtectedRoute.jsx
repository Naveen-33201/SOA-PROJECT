import { Navigate, useLocation } from 'react-router-dom'
import useAuth from '../context/useAuth.js'
import Loading from './Loading.jsx'

export default function ProtectedRoute({ children, role }) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) return <Loading label="Restoring your session..." />
  if (!user) return <Navigate to="/login" replace state={{ from: location }} />
  if (role && user.role !== role) {
    return <Navigate to={user.role === 'PHARMACY' ? '/pharmacy' : '/customer'} replace />
  }
  return children
}
