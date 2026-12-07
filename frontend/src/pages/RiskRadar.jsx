import React, { useState, useEffect, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getProjectRisks } from '../api/ai'
import { getProjectDashboard, getProjectWorkload } from '../api/dashboard'
import { getMilestones } from '../api/projects'
import { getTasks } from '../api/tasks'
import RiskRadarChart from '../components/charts/RiskRadarChart'
import RiskDetailPanel from '../components/RiskDetailPanel'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import {
  ArrowLeft,
  ShieldAlert,
  Activity,
  AlertCircle,
  RefreshCw,
  Sparkles,
  Info,
  LayoutDashboard,
  Network,
} from 'lucide-react'

const SEVERITY_ORDER = { CRITICAL: 4, HIGH: 3, MEDIUM: 2, LOW: 1 }

export default function RiskRadar() {
  const { id: projectId } = useParams()

  const [riskData, setRiskData] = useState(null)
  const [dashboardData, setDashboardData] = useState(null)
  const [workloadData, setWorkloadData] = useState(null)
  const [tasks, setTasks] = useState([])
  const [milestones, setMilestones] = useState([])
  const [selectedCategory, setSelectedCategory] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const loadRiskRadar = useCallback(async () => {
    if (!projectId) return
    try {
      setLoading(true)
      setError(null)

      const [risks, dash, wl, taskList, milestoneList] = await Promise.all([
        getProjectRisks(projectId),
        getProjectDashboard(projectId).catch(() => null),
        getProjectWorkload(projectId).catch(() => null),
        getTasks(projectId).catch(() => []),
        getMilestones(projectId).catch(() => []),
      ])

      setRiskData(risks)
      setDashboardData(dash)
      setWorkloadData(wl)
      setTasks(Array.isArray(taskList) ? taskList : [])
      setMilestones(Array.isArray(milestoneList) ? milestoneList : [])

      if (risks?.risks?.length > 0) {
        const sorted = [...risks.risks].sort(
          (a, b) =>
            (SEVERITY_ORDER[b.severity?.toUpperCase()] || 0) -
            (SEVERITY_ORDER[a.severity?.toUpperCase()] || 0)
        )
        setSelectedCategory((prev) =>
          prev && risks.risks.some((r) => r.category === prev) ? prev : sorted[0].category
        )
      }
    } catch (err) {
      setError(err.message || 'Failed to load risk radar analysis.')
    } finally {
      setLoading(false)
    }
  }, [projectId])

  useEffect(() => {
    loadRiskRadar()
  }, [loadRiskRadar])

  if (loading) {
    return <LoadingState message="Analyzing 5-dimension project risk telemetry..." />
  }

  if (error || !riskData) {
    return (
      <ErrorState
        title="Unable to Load Risk Radar"
        message={error || 'Risk insights could not be retrieved for this project.'}
        onRetry={loadRiskRadar}
        backTo={`/projects/${projectId}`}
        backLabel="Back to Project"
      />
    )
  }

  const selectedRisk =
    riskData.risks?.find((r) => r.category === selectedCategory) || riskData.risks?.[0] || null

  const healthBadgeColor =
    riskData.healthStatus === 'HEALTHY'
      ? 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30'
      : riskData.healthStatus === 'AT_RISK'
      ? 'bg-amber-500/15 text-amber-300 border-amber-500/30'
      : 'bg-rose-500/15 text-rose-300 border-rose-500/30'

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      {/* Header & Navigation */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <Link
            to={`/projects/${projectId}`}
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 transition-colors uppercase tracking-wider"
          >
            <ArrowLeft className="w-3.5 h-3.5" /> Back to {riskData.projectName}
          </Link>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <Link
            to={`/projects/${projectId}/dashboard`}
            className="px-3 py-1.5 rounded-xl bg-slate-900 hover:bg-slate-800 text-slate-300 border border-slate-800 text-xs font-medium inline-flex items-center gap-1.5 transition-colors"
          >
            <LayoutDashboard className="w-3.5 h-3.5 text-indigo-400" /> Dashboard
          </Link>
          <Link
            to={`/projects/${projectId}/graph`}
            className="px-3 py-1.5 rounded-xl bg-slate-900 hover:bg-slate-800 text-slate-300 border border-slate-800 text-xs font-medium inline-flex items-center gap-1.5 transition-colors"
          >
            <Network className="w-3.5 h-3.5 text-emerald-400" /> Dependency Graph
          </Link>
          <button
            type="button"
            onClick={loadRiskRadar}
            className="px-3 py-1.5 rounded-xl bg-indigo-600/20 hover:bg-indigo-600/30 text-indigo-300 border border-indigo-500/30 text-xs font-semibold inline-flex items-center gap-1.5 transition-colors cursor-pointer"
          >
            <RefreshCw className="w-3.5 h-3.5" /> Refresh Analysis
          </button>
        </div>
      </div>

      {/* Executive Health & AI Risk Summary Card */}
      <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-6 space-y-4">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-11 h-11 rounded-2xl bg-purple-500/15 border border-purple-500/30 flex items-center justify-center text-purple-400 shrink-0">
              <ShieldAlert className="w-6 h-6" />
            </div>
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <h1 className="text-xl sm:text-2xl font-extrabold text-white tracking-tight">
                  Risk Radar
                </h1>
                {riskData.aiAvailable ? (
                  <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-semibold bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 font-mono">
                    <Sparkles className="w-3 h-3" /> Gemini Active
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-semibold bg-slate-800 text-slate-400 border border-slate-700 font-mono">
                    Deterministic Fallback
                  </span>
                )}
              </div>
              <p className="text-xs text-slate-400 mt-0.5">
                Multi-dimensional risk profile for <span className="text-slate-200 font-semibold">{riskData.projectName}</span>
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div className="text-right">
              <span className="text-[10px] uppercase tracking-wider text-slate-500 block">
                Health Score
              </span>
              <span className="text-2xl font-black text-white font-mono">
                {riskData.healthScore}
                <span className="text-xs text-slate-500 font-normal"> / 100</span>
              </span>
            </div>
            <span className={`px-3 py-1 rounded-full text-xs font-bold border ${healthBadgeColor}`}>
              {riskData.healthStatus}
            </span>
          </div>
        </div>

        {riskData.overallAiSummary && (
          <div className="p-3.5 rounded-xl bg-slate-950/70 border border-slate-800 text-xs text-slate-300 flex items-start gap-2.5 leading-relaxed">
            <Info className="w-4 h-4 text-indigo-400 shrink-0 mt-0.5" />
            <div>
              <span className="font-semibold text-slate-100">Executive Summary: </span>
              <span>{riskData.overallAiSummary}</span>
            </div>
          </div>
        )}
      </div>

      {/* Main Split: Radar Chart + Drill-Down Detail Panel */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        <div className="lg:col-span-6 bg-slate-900/70 border border-slate-800 rounded-2xl p-6">
          <div className="flex items-center justify-between mb-2">
            <h2 className="text-sm font-bold text-slate-200">5-Dimension Severity Radar</h2>
            <span className="text-[11px] text-slate-500">Click any dimension to drill down</span>
          </div>
          <RiskRadarChart
            risks={riskData.risks || []}
            selectedCategory={selectedRisk?.category}
            onSelectCategory={setSelectedCategory}
          />
        </div>

        <div className="lg:col-span-6">
          <RiskDetailPanel
            risk={selectedRisk}
            aiAvailable={riskData.aiAvailable}
            projectId={projectId}
            dashboardData={dashboardData}
            workloadData={workloadData}
            tasks={tasks}
            milestones={milestones}
          />
        </div>
      </div>
    </div>
  )
}
