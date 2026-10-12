import React from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

/**
 * Route wrapper that guards against unauthenticated access
 * and optionally enforces role-based authorization.
 *
 * @param {object} props
 * @param {string[]} [props.allowedRoles] - Optional list of required roles (e.g. ['PROJECT_MANAGER'])
 * @param {React.ReactNode} [props.children]
 */
export default function ProtectedRoute({ allowedRoles, children }) {
  const { isAuthenticated, loading, role } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex flex-col items-center justify-center p-6 text-slate-300">
        <div className="w-8 h-8 rounded-full border-2 border-indigo-500 border-t-transparent animate-spin mb-4" />
        <p className="text-sm font-medium text-slate-400">Verifying authentication…</p>
      </div>
    )
  }

  if (!isAuthenticated) {
    // Preserve intended target route in location state for seamless redirect after login
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (allowedRoles && allowedRoles.length > 0 && !allowedRoles.includes(role)) {
    return <Navigate to="/unauthorized" state={{ attemptedPath: location.pathname, requiredRoles: allowedRoles }} replace />
  }

  return children
}
