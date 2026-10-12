import React, { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { healthCheck } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { ArrowRight, Sparkles, LayoutDashboard, LogIn } from 'lucide-react'

// Status badge config — maps backend status string to visual treatment
const STATUS_CONFIG = {
  UP: {
    dot: 'bg-emerald-400',
    badge: 'bg-emerald-500/10 border-emerald-500/20 text-emerald-400',
    label: 'Backend Connected',
    icon: '✓',
  },
  DOWN: {
    dot: 'bg-red-400',
    badge: 'bg-red-500/10 border-red-500/20 text-red-400',
    label: 'Backend Unreachable',
    icon: '✕',
  },
  LOADING: {
    dot: 'bg-amber-400 animate-pulse',
    badge: 'bg-amber-500/10 border-amber-500/20 text-amber-400',
    label: 'Connecting…',
    icon: '○',
  },
}

export default function HomePage() {
  const { isAuthenticated } = useAuth()
  const [healthStatus, setHealthStatus] = useState('LOADING')
  const [errorMessage, setErrorMessage] = useState(null)
  const [lastChecked, setLastChecked] = useState(null)

  useEffect(() => {
    let cancelled = false

    async function fetchHealth() {
      setHealthStatus('LOADING')
      setErrorMessage(null)
      try {
        const data = await healthCheck()
        if (!cancelled) {
          setHealthStatus(data?.status === 'UP' ? 'UP' : 'DOWN')
          setLastChecked(new Date())
        }
      } catch (err) {
        if (!cancelled) {
          setHealthStatus('DOWN')
          setErrorMessage(err.message)
          setLastChecked(new Date())
        }
      }
    }

    fetchHealth()
    return () => {
      cancelled = true
    }
  }, [])

  const cfg = STATUS_CONFIG[healthStatus]

  return (
    <div className="min-h-[calc(100vh-4rem)] bg-slate-950 text-slate-100 flex flex-col items-center justify-center p-6">
      <div className="max-w-2xl w-full bg-slate-900/80 border border-slate-800 rounded-2xl p-8 shadow-2xl backdrop-blur-sm text-center space-y-6">
        {/* Status badge */}
        <div
          className={`inline-flex items-center gap-2 px-3 py-1 rounded-full border text-xs font-semibold uppercase tracking-wider ${cfg.badge}`}
        >
          <span className={`w-2 h-2 rounded-full ${cfg.dot}`} />
          {cfg.label}
        </div>

        {/* Title */}
        <h1 className="text-4xl md:text-5xl font-extrabold tracking-tight bg-gradient-to-r from-white via-slate-200 to-indigo-300 bg-clip-text text-transparent">
          Project Intelligence Platform
        </h1>

        <p className="text-slate-400 text-base md:text-lg leading-relaxed">
          AI-augmented project management with deterministic core intelligence, role-based governance, and reviewable AI pipelines.
        </p>

        {/* Authentication Action CTAs */}
        <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-2">
          {isAuthenticated ? (
            <Link
              to="/dashboard"
              className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white font-semibold text-sm shadow-lg shadow-indigo-500/25 transition-all hover:scale-105"
            >
              <LayoutDashboard className="w-4 h-4" />
              Go to Workspace Dashboard
              <ArrowRight className="w-4 h-4" />
            </Link>
          ) : (
            <>
              <Link
                to="/login"
                className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-sm shadow-md shadow-indigo-600/30 transition-all hover:scale-105"
              >
                <LogIn className="w-4 h-4" />
                Sign In
              </Link>
              <Link
                to="/register"
                className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 border border-slate-700 text-slate-200 font-semibold text-sm transition-all hover:scale-105"
              >
                <Sparkles className="w-4 h-4 text-indigo-400" />
                Register New User
              </Link>
            </>
          )}
        </div>

        {/* Health card */}
        <div className="rounded-xl bg-slate-800/60 border border-slate-700/50 p-5 text-left space-y-3">
          <p className="text-xs font-semibold text-slate-400 uppercase tracking-wider">
            Backend Health Check — <code className="text-indigo-400">GET /api/v1/health</code>
          </p>

          {healthStatus === 'LOADING' && (
            <div className="flex items-center gap-3 text-amber-400">
              <span className="w-4 h-4 rounded-full border-2 border-amber-400 border-t-transparent animate-spin" />
              <span className="text-sm">Calling backend…</span>
            </div>
          )}

          {healthStatus === 'UP' && (
            <div className="flex items-center gap-3">
              <span className="text-2xl text-emerald-400">✓</span>
              <div>
                <p className="text-sm font-semibold text-emerald-400">Status: UP</p>
                <p className="text-xs text-slate-500 mt-0.5">
                  Response received from backend — CORS and endpoints online.
                </p>
              </div>
            </div>
          )}

          {healthStatus === 'DOWN' && (
            <div className="flex items-start gap-3">
              <span className="text-2xl text-red-400 mt-0.5">✕</span>
              <div className="space-y-1">
                <p className="text-sm font-semibold text-red-400">Backend unreachable</p>
                {errorMessage && (
                  <p className="text-xs text-slate-400 break-words">{errorMessage}</p>
                )}
                <p className="text-xs text-slate-500">
                  Ensure the Spring Boot backend is running on{' '}
                  <code className="text-slate-300">
                    {import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'}
                  </code>
                </p>
              </div>
            </div>
          )}

          {lastChecked && (
            <p className="text-xs text-slate-600 pt-1">
              Last checked: {lastChecked.toLocaleTimeString()}
            </p>
          )}
        </div>

        {/* Tech stack pills */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-left">
          {[
            { label: 'Security', value: 'JWT + BCrypt', color: 'text-indigo-400' },
            { label: 'Roles', value: 'PM / Dev / Stakeholder', color: 'text-purple-400' },
            { label: 'Auth UI', value: 'React Context Guard', color: 'text-emerald-400' },
            { label: 'Backend', value: 'Spring Boot 4.1', color: 'text-sky-400' },
          ].map(({ label, value, color }) => (
            <div key={label} className="p-3 rounded-xl bg-slate-800/60 border border-slate-700/50">
              <p className="text-xs text-slate-400 font-medium">{label}</p>
              <p className={`text-sm font-semibold mt-1 ${color}`}>{value}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
