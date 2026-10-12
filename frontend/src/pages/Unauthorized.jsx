import React from 'react'
import { Link, useLocation } from 'react-router-dom'
import { ShieldAlert, Home, LayoutDashboard } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function Unauthorized() {
  const { role } = useAuth()
  const location = useLocation()
  const attemptedPath = location.state?.attemptedPath || 'a restricted route'
  const requiredRoles = location.state?.requiredRoles?.join(', ') || 'Authorized roles only'

  return (
    <div className="min-h-[calc(100vh-4rem)] bg-slate-950 flex flex-col justify-center items-center py-12 px-4 sm:px-6 lg:px-8 text-center">
      <div className="max-w-md w-full bg-slate-900 border border-slate-800 rounded-2xl p-8 shadow-2xl space-y-6">
        <div className="w-14 h-14 rounded-2xl bg-amber-500/10 border border-amber-500/20 text-amber-400 flex items-center justify-center mx-auto">
          <ShieldAlert className="w-7 h-7" />
        </div>

        <div className="space-y-2">
          <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-red-500/10 border border-red-500/20 text-red-400 text-xs font-semibold">
            HTTP 403 Forbidden
          </div>
          <h1 className="text-2xl font-extrabold text-white">Access Restricted</h1>
          <p className="text-sm text-slate-400">
            Your current role <span className="text-indigo-400 font-semibold">{role}</span> does not have authorization to view <code className="text-slate-300 font-mono text-xs">{attemptedPath}</code>.
          </p>
          <p className="text-xs text-slate-500">
            Required Role: <span className="font-mono text-amber-400">{requiredRoles}</span>
          </p>
        </div>

        <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-2">
          <Link
            to="/dashboard"
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs shadow-md transition-all cursor-pointer"
          >
            <LayoutDashboard className="w-4 h-4" />
            Go to Dashboard
          </Link>
          <Link
            to="/"
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold text-xs transition-colors cursor-pointer"
          >
            <Home className="w-4 h-4" />
            Back to Home
          </Link>
        </div>
      </div>
    </div>
  )
}
