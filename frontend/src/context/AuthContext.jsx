import React, { createContext, useContext, useState, useCallback } from 'react'
import {
  getStoredToken,
  setStoredToken,
  getStoredUser,
  setStoredUser,
  clearStoredAuth,
  loginUser,
  registerUser,
} from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  // Initialize state directly from localStorage to prevent render flash and cascading setState
  const [token, setToken] = useState(() => {
    try {
      return getStoredToken()
    } catch {
      return null
    }
  })

  const [user, setUser] = useState(() => {
    try {
      return getStoredUser()
    } catch {
      return null
    }
  })

  const [loading] = useState(false)

  const login = useCallback(async (credentials) => {
    const data = await loginUser(credentials)
    if (data?.token && data?.user) {
      setStoredToken(data.token)
      setStoredUser(data.user)
      setToken(data.token)
      setUser(data.user)
      return data
    }
    throw new Error('Malformed response from authentication server.')
  }, [])

  const register = useCallback(async (registrationData) => {
    const data = await registerUser(registrationData)
    if (data?.token && data?.user) {
      setStoredToken(data.token)
      setStoredUser(data.user)
      setToken(data.token)
      setUser(data.user)
      return data
    }
    throw new Error('Malformed response from authentication server.')
  }, [])

  const logout = useCallback(() => {
    clearStoredAuth()
    setToken(null)
    setUser(null)
  }, [])

  const hasRole = useCallback((requiredRole) => {
    return user?.role === requiredRole
  }, [user])

  const hasAnyRole = useCallback((allowedRoles) => {
    if (!allowedRoles || allowedRoles.length === 0) return true
    return allowedRoles.includes(user?.role)
  }, [user])

  const value = {
    user,
    token,
    loading,
    isAuthenticated: !!token && !!user,
    role: user?.role ?? null,
    login,
    register,
    logout,
    hasRole,
    hasAnyRole,
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}

export default AuthContext
