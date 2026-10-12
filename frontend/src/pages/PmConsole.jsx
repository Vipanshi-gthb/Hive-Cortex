import React, { useState } from 'react'
import { Link } from 'react-router-dom'
import { testPmOnlyEndpoint } from '../api/client'
import { Terminal, CheckCircle2, AlertCircle, ArrowLeft, Layers, Users, FolderKanban } from 'lucide-react'

export default function PmConsole() {
  const [probeResult, setProbeResult] = useState(null)
  const [loading, setLoading] = useState(false)

  const runVerificationProbe = async () => {
    setLoading(true)
    setProbeResult(null)
    try {
      const data = await testPmOnlyEndpoint()
      setProbeResult({ success: true, message: data.message })
    } catch (err) {
      setProbeResult({ success: false, message: err.message })
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-5xl mx-auto space-y-8">
        {/* Navigation Breadcrumb */}
        <div>
          <Link
            to="/dashboard"
            className="inline-flex items-center gap-1.5 text-xs text-slate-400 hover:text-white transition-colors"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            Back to Dashboard
          </Link>
        </div>

        {/* Header */}
        <div className="p-8 rounded-2xl bg-gradient-to-r from-purple-950/40 via-slate-900 to-slate-900 border border-purple-500/30 shadow-2xl space-y-3">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-purple-500/10 border border-purple-500/30 text-purple-300 text-xs font-semibold">
            <Terminal className="w-4 h-4 text-purple-400" />
            Project Manager Administration Console
          </div>
          <h1 className="text-3xl font-extrabold text-white">
            PM Executive Console
          </h1>
          <p className="text-slate-400 text-sm max-w-2xl leading-relaxed">
            This route is strictly guarded by <code className="text-purple-300">&lt;ProtectedRoute allowedRoles={['PROJECT_MANAGER']}&gt;</code> on the client, and verified by <code className="text-purple-300">@PreAuthorize("hasRole('PROJECT_MANAGER')")</code> on the server.
          </p>
        </div>

        {/* Live Server Authorization Verification */}
        <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-bold text-white uppercase tracking-wider">
                Direct Backend Method Security Verification
              </h2>
              <p className="text-xs text-slate-400 mt-0.5">
                Target endpoint: <code className="text-indigo-400 font-mono">GET /api/v1/debug/pm-only</code>
              </p>
            </div>
            <button
              type="button"
              onClick={runVerificationProbe}
              disabled={loading}
              className="px-4 py-2 rounded-xl bg-purple-600 hover:bg-purple-500 text-white font-semibold text-xs shadow-md shadow-purple-600/30 transition-all cursor-pointer flex items-center gap-2"
            >
              {loading ? 'Validating…' : 'Execute Method Verification'}
            </button>
          </div>

          {probeResult && (
            <div
              className={`p-4 rounded-xl border text-xs flex items-start gap-3 ${
                probeResult.success
                  ? 'bg-emerald-950/30 border-emerald-500/30 text-emerald-300'
                  : 'bg-red-950/30 border-red-500/30 text-red-300'
              }`}
            >
              {probeResult.success ? (
                <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
              ) : (
                <AlertCircle className="w-4 h-4 text-red-400 shrink-0 mt-0.5" />
              )}
              <div>
                <p className="font-bold">
                  {probeResult.success ? 'Authorization Verified (HTTP 200)' : 'Authorization Failure'}
                </p>
                <p className="mt-0.5 opacity-90">{probeResult.message}</p>
              </div>
            </div>
          )}
        </div>

        {/* Upcoming Modules Preview */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 space-y-3">
            <div className="w-9 h-9 rounded-xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center">
              <FolderKanban className="w-5 h-5" />
            </div>
            <h3 className="text-sm font-bold text-white">Project Governance</h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Create and manage enterprise projects and epic roadmaps (Prompt 012).
            </p>
          </div>

          <div className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 space-y-3">
            <div className="w-9 h-9 rounded-xl bg-purple-500/10 text-purple-400 flex items-center justify-center">
              <Users className="w-5 h-5" />
            </div>
            <h3 className="text-sm font-bold text-white">Team Rostering</h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Assign developers and stakeholders to project rosters with granular permissions.
            </p>
          </div>

          <div className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 space-y-3">
            <div className="w-9 h-9 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center">
              <Layers className="w-5 h-5" />
            </div>
            <h3 className="text-sm font-bold text-white">Sprint & AI Orchestration</h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Oversee sprints, velocity analysis, and trigger reviewable AI workflows.
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}
