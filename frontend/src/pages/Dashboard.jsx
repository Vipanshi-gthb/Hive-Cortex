import React, { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getAuthenticatedUser, testPmOnlyEndpoint } from '../api/client'
import {
  ShieldCheck,
  User,
  Terminal,
  Lock,
  CheckCircle,
  AlertTriangle,
  ArrowRight,
  Layers,
  Activity,
} from 'lucide-react'

export default function Dashboard() {
  const { user, role, token } = useAuth()

  // State for live backend endpoint tests
  const [identityTestResult, setIdentityTestResult] = useState(null)
  const [identityTesting, setIdentityTesting] = useState(false)

  const [pmTestResult, setPmTestResult] = useState(null)
  const [pmTesting, setPmTesting] = useState(false)

  const handleTestIdentity = async () => {
    setIdentityTesting(true)
    setIdentityTestResult(null)
    try {
      const data = await getAuthenticatedUser()
      setIdentityTestResult({ success: true, data })
    } catch (err) {
      setIdentityTestResult({
        success: false,
        error: err.message,
        status: err.status,
      })
    } finally {
      setIdentityTesting(false)
    }
  }

  const handleTestPmOnly = async () => {
    setPmTesting(true)
    setPmTestResult(null)
    try {
      const data = await testPmOnlyEndpoint()
      setPmTestResult({
        success: true,
        status: 200,
        message: data.message || 'Access granted.',
      })
    } catch (err) {
      setPmTestResult({
        success: false,
        status: err.status || 403,
        message:
          err.body?.error?.message ||
          err.message ||
          'Forbidden: You do not have permission to access this resource.',
      })
    } finally {
      setPmTesting(false)
    }
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-6xl mx-auto space-y-8">
        {/* Welcome Banner */}
        <div className="p-8 rounded-2xl bg-gradient-to-r from-slate-900 via-indigo-950/40 to-slate-900 border border-slate-800 shadow-2xl relative overflow-hidden">
          <div className="absolute top-0 right-0 w-96 h-96 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none" />
          <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
            <div className="space-y-2">
              <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-400 text-xs font-semibold">
                <ShieldCheck className="w-4 h-4" />
                Session Active & Authenticated
              </div>
              <h1 className="text-3xl font-extrabold text-white tracking-tight">
                Welcome back, {user?.fullName || 'User'}
              </h1>
              <p className="text-slate-400 text-sm max-w-xl">
                Authenticated as <code className="text-indigo-300 font-mono text-xs">{user?.email}</code> with role{' '}
                <span className="font-semibold text-white">{role}</span>.
              </p>
            </div>

            {role === 'PROJECT_MANAGER' && (
              <Link
                to="/pm-console"
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-purple-600 hover:bg-purple-500 text-white font-semibold text-sm shadow-lg shadow-purple-600/30 transition-all hover:scale-105 shrink-0"
              >
                <Terminal className="w-4 h-4" />
                Launch PM Console
                <ArrowRight className="w-4 h-4" />
              </Link>
            )}
          </div>
        </div>

        {/* User Profile & Token Claims Grid */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="p-6 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-4">
            <div className="flex items-center gap-3">
              <div className="p-2.5 rounded-xl bg-indigo-500/10 text-indigo-400">
                <User className="w-5 h-5" />
              </div>
              <h3 className="text-sm font-bold text-white uppercase tracking-wider">
                Identity Profile
              </h3>
            </div>
            <div className="space-y-2 text-xs">
              <div>
                <span className="text-slate-500 block">Full Name</span>
                <span className="font-semibold text-slate-200">{user?.fullName}</span>
              </div>
              <div>
                <span className="text-slate-500 block">Email Address</span>
                <span className="font-semibold text-slate-200">{user?.email}</span>
              </div>
              <div>
                <span className="text-slate-500 block">Assigned Role</span>
                <span className="inline-block mt-0.5 px-2 py-0.5 rounded font-mono font-bold text-indigo-300 bg-indigo-950/60 border border-indigo-500/30">
                  {role}
                </span>
              </div>
              <div>
                <span className="text-slate-500 block">User ID (UUID)</span>
                <span className="font-mono text-[11px] text-slate-400 break-all">{user?.id}</span>
              </div>
            </div>
          </div>

          <div className="p-6 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-4">
            <div className="flex items-center gap-3">
              <div className="p-2.5 rounded-xl bg-purple-500/10 text-purple-400">
                <Lock className="w-5 h-5" />
              </div>
              <h3 className="text-sm font-bold text-white uppercase tracking-wider">
                Security & JWT
              </h3>
            </div>
            <div className="space-y-2 text-xs">
              <div>
                <span className="text-slate-500 block">Token Storage</span>
                <span className="text-slate-200 font-semibold">localStorage (hivecortex_token)</span>
              </div>
              <div>
                <span className="text-slate-500 block">Auth Header</span>
                <span className="font-mono text-emerald-400">Authorization: Bearer &lt;JWT&gt;</span>
              </div>
              <div>
                <span className="text-slate-500 block">JWT Preview</span>
                <span className="font-mono text-[10px] text-slate-400 break-all block truncate">
                  {token ? `${token.substring(0, 36)}...` : 'None'}
                </span>
              </div>
            </div>
          </div>

          <div className="p-6 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-4">
            <div className="flex items-center gap-3">
              <div className="p-2.5 rounded-xl bg-emerald-500/10 text-emerald-400">
                <Layers className="w-5 h-5" />
              </div>
              <h3 className="text-sm font-bold text-white uppercase tracking-wider">
                Role Permissions
              </h3>
            </div>
            <div className="text-xs text-slate-400 space-y-2">
              {role === 'PROJECT_MANAGER' && (
                <>
                  <p className="text-emerald-400 font-semibold">Full Administrative Access:</p>
                  <ul className="list-disc list-inside space-y-1 text-slate-300">
                    <li>Create & manage Projects (Prompt 012)</li>
                    <li>Assign team members & manage Epics</li>
                    <li>Access PM Console & restricted APIs</li>
                  </ul>
                </>
              )}
              {role === 'DEVELOPER' && (
                <>
                  <p className="text-emerald-400 font-semibold">Engineering Collaboration:</p>
                  <ul className="list-disc list-inside space-y-1 text-slate-300">
                    <li>View assigned projects & epics</li>
                    <li>Create & execute tasks (Prompt 013)</li>
                    <li>Add comments & trigger AI review</li>
                  </ul>
                </>
              )}
              {role === 'STAKEHOLDER' && (
                <>
                  <p className="text-amber-400 font-semibold">Oversight & Reporting:</p>
                  <ul className="list-disc list-inside space-y-1 text-slate-300">
                    <li>View assigned milestone progress</li>
                    <li>Access executive analytics & reports</li>
                    <li>Read-only access to deliverables</li>
                  </ul>
                </>
              )}
            </div>
          </div>
        </div>

        {/* Live Security & Authorization Verification Center */}
        <div className="p-8 rounded-2xl bg-slate-900/90 border border-slate-800 space-y-6">
          <div className="border-b border-slate-800 pb-4">
            <div className="flex items-center gap-2 text-indigo-400 text-xs font-semibold uppercase tracking-wider mb-1">
              <Activity className="w-4 h-4" />
              Live Server-Side Verification
            </div>
            <h2 className="text-xl font-bold text-white">
              Role-Based Authorization Probe
            </h2>
            <p className="text-slate-400 text-xs mt-1">
              Verify that Spring Security's <code className="text-indigo-300">@PreAuthorize</code> and JWT filter
              are actively validating requests server-side.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {/* Probe 1: GET /api/v1/debug/me */}
            <div className="p-5 rounded-xl bg-slate-950 border border-slate-800 space-y-4">
              <div>
                <p className="text-xs font-bold text-white">1. Authenticated Identity Probe</p>
                <p className="text-[11px] text-slate-400 font-mono mt-0.5">
                  GET /api/v1/debug/me
                </p>
                <p className="text-xs text-slate-400 mt-2">
                  Tests that the bearer token is decoded by the backend and principal authority is established.
                </p>
              </div>

              <button
                type="button"
                onClick={handleTestIdentity}
                disabled={identityTesting}
                className="px-4 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-white font-semibold text-xs transition-colors cursor-pointer flex items-center gap-2"
              >
                {identityTesting ? 'Probing…' : 'Probe Principal Identity'}
              </button>

              {identityTestResult && (
                <div
                  className={`p-3 rounded-lg border text-xs font-mono ${
                    identityTestResult.success
                      ? 'bg-emerald-950/30 border-emerald-500/30 text-emerald-300'
                      : 'bg-red-950/30 border-red-500/30 text-red-300'
                  }`}
                >
                  <p className="font-bold">
                    {identityTestResult.success ? 'HTTP 200 OK' : `HTTP ${identityTestResult.status} Error`}
                  </p>
                  <pre className="mt-1 text-[11px] overflow-x-auto">
                    {JSON.stringify(identityTestResult.data || identityTestResult.error, null, 2)}
                  </pre>
                </div>
              )}
            </div>

            {/* Probe 2: GET /api/v1/debug/pm-only */}
            <div className="p-5 rounded-xl bg-slate-950 border border-slate-800 space-y-4">
              <div>
                <p className="text-xs font-bold text-white">2. Method-Level Role Probe</p>
                <p className="text-[11px] text-purple-400 font-mono mt-0.5">
                  GET /api/v1/debug/pm-only (@PreAuthorize: PROJECT_MANAGER)
                </p>
                <p className="text-xs text-slate-400 mt-2">
                  Attempts to invoke a restricted endpoint. Should succeed (200) only for <code className="text-purple-300">PROJECT_MANAGER</code>, and fail with 403 Forbidden for <code className="text-emerald-300">DEVELOPER</code> or <code className="text-amber-300">STAKEHOLDER</code>.
                </p>
              </div>

              <button
                type="button"
                onClick={handleTestPmOnly}
                disabled={pmTesting}
                className="px-4 py-2 rounded-lg bg-purple-900/60 hover:bg-purple-800 border border-purple-500/40 text-purple-200 font-semibold text-xs transition-colors cursor-pointer flex items-center gap-2"
              >
                {pmTesting ? 'Executing Call…' : 'Test Restricted PM Endpoint'}
              </button>

              {pmTestResult && (
                <div
                  className={`p-3 rounded-lg border text-xs ${
                    pmTestResult.success
                      ? 'bg-emerald-950/30 border-emerald-500/30 text-emerald-300'
                      : 'bg-amber-950/30 border-amber-500/30 text-amber-300'
                  }`}
                >
                  <div className="flex items-center gap-2 font-bold mb-1">
                    {pmTestResult.success ? (
                      <CheckCircle className="w-4 h-4 text-emerald-400" />
                    ) : (
                      <AlertTriangle className="w-4 h-4 text-amber-400" />
                    )}
                    <span>
                      HTTP {pmTestResult.status} {pmTestResult.success ? 'Success' : 'Access Denied (Expected for non-PM)'}
                    </span>
                  </div>
                  <p className="text-xs opacity-90">{pmTestResult.message}</p>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
