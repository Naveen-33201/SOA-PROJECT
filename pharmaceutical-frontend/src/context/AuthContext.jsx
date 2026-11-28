import { useCallback, useEffect, useMemo, useState } from 'react'
import authService from '../services/authService.js'
import AuthContext from './authContext.js'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(() => Boolean(sessionStorage.getItem('ps007_token')))

  const logout = useCallback(() => {
    sessionStorage.removeItem('ps007_token')
    sessionStorage.removeItem('ps007_token_type')
    setUser(null)
  }, [])

  const refreshProfile = useCallback(async () => {
    const profile = await authService.getProfile()
    setUser(profile)
    return profile
  }, [])

  useEffect(() => {
    let active = true
    const token = sessionStorage.getItem('ps007_token')

    if (!token) {
      return () => {
        active = false
      }
    }

    authService.getProfile()
      .then((profile) => {
        if (active) setUser(profile)
      })
      .catch(() => {
        if (active) logout()
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [logout])

  const login = useCallback(async (credentials) => {
    const result = await authService.login(credentials)
    if (!result?.token || !result?.tokenType) {
      throw new Error('The login response did not include a valid token.')
    }

    sessionStorage.setItem('ps007_token', result.token)
    sessionStorage.setItem('ps007_token_type', result.tokenType)
    try {
      const profile = await authService.getProfile()
      setUser(profile)
      return profile
    } catch (error) {
      logout()
      throw error
    }
  }, [logout])

  const value = useMemo(
    () => ({ user, loading, login, logout, refreshProfile }),
    [user, loading, login, logout, refreshProfile],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
