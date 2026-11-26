import React, { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getProjectDashboard, getProjectWorkload } from '../api/dashboard'
import { getProjectRisks } from '../api/ai'
import HealthScoreWidget from '../components/charts/HealthScoreWidget'
import TaskStatusChart from '../components/charts/TaskStatusChart'
import WorkloadChart from '../components/charts/WorkloadChart'
import RiskRadarWidget from '../components/RiskRadarWidget'
import {
  ArrowLeft,
  Calendar,
  AlertCircle,
  Clock,
  CheckCircle2,
  Users,
  CheckSquare,
  Activity,
  Layers
} from 'lucide-react'

export default function ProjectDashboard() {
  const { id: projectId } = useParams()

  const [dashboardData, setDashboardData] = useState(null)
  const [workloadData, setWorkloadData] = useState(null)
  const [riskData, setRiskData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true)
        setError(null)
        const [dash, wl, risks] = await Promise.all([
          getProjectDashboard(projectId),
          getProjectWorkload(projectId),
          getProjectRisks(projectId).catch(() => null),
        ])
        setDashboardData(dash)
        setWorkloadData(wl)
        setRiskData(risks)
      } catch (err) {
        setError(err.message || 'Failed to load dashboard data.')
      } finally {
        setLoading(false)
      }
    }

    if (projectId) {
      loadData()
    }
  }, [projectId])

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-16 flex flex-col items-center justify-center text-slate-400">
        <Activity className="w-8 h-8 animate-spin text-indigo-500 mb-3" />
        <p className="text-sm">Calculating metrics and health score...</p>
      </div>
    )
  }

  if (error || !dashboardData) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-16 text-center">
        <AlertCircle className="w-12 h-12 text-rose-500 mx-auto mb-3" />
        <h2 className="text-lg font-bold text-white mb-2">Error Loading Dashboard</h2>
        <p className="text-sm text-slate-400">{error || 'Project data could not be retrieved.'}</p>
        <Link
          to={`/projects/${projectId}`}
          className="mt-6 inline-flex items-center gap-2 text-indigo-400 hover:text-indigo-300 font-medium text-sm"
        >
          <ArrowLeft className="w-4 h-4" /> Back to Project
        </Link>
      </div>
    )
  }

  const {
    projectName,
    taskCountsByStatus = {},
    totalTasks = 0,
    overdueTasksCount = 0,
    overdueTasks = [],
    tasksDueNext7DaysCount = 0,
    tasksDueNext7Days = [],
    totalMilestones = 0,
    completedMilestones = 0,
    milestoneCompletionPercentage = 0,
    healthScore,
  } = dashboardData

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header breadcrumb */}
      <div className="flex items-center justify-between gap-4">
        <Link
          to={`/projects/${projectId}`}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 transition-colors uppercase tracking-wider"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to {projectName}
        </Link>
        <div className="flex items-center gap-2">
          <span className="text-xs px-2.5 py-1 rounded-full bg-indigo-500/10 text-indigo-300 border border-indigo-500/20 font-medium">
            Project Analytics & Health
          </span>
        </div>
      </div>

      {/* Top Banner Stats Row */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {/* Total Tasks */}
        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-5">
          <div className="flex items-center justify-between text-slate-400 mb-2">
            <span className="text-xs font-medium">Total Tasks</span>
            <CheckSquare className="w-4 h-4 text-indigo-400" />
          </div>
          <div className="text-2xl font-black text-white">{totalTasks}</div>
          <p className="text-[11px] text-slate-500 mt-1">
            {taskCountsByStatus.DONE || 0} completed
          </p>
        </div>

        {/* Overdue */}
        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-5">
          <div className="flex items-center justify-between text-slate-400 mb-2">
            <span className="text-xs font-medium">Overdue Tasks</span>
            <AlertCircle className="w-4 h-4 text-rose-400" />
          </div>
          <div className={`text-2xl font-black ${overdueTasksCount > 0 ? 'text-rose-400' : 'text-slate-200'}`}>
            {overdueTasksCount}
          </div>
          <p className="text-[11px] text-slate-500 mt-1">Requiring immediate attention</p>
        </div>

        {/* Due in 7 Days */}
        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-5">
          <div className="flex items-center justify-between text-slate-400 mb-2">
            <span className="text-xs font-medium">Due in 7 Days</span>
            <Clock className="w-4 h-4 text-amber-400" />
          </div>
          <div className="text-2xl font-black text-amber-400">{tasksDueNext7DaysCount}</div>
          <p className="text-[11px] text-slate-500 mt-1">Upcoming milestones & tasks</p>
        </div>

        {/* Milestones Progress */}
        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-5">
          <div className="flex items-center justify-between text-slate-400 mb-2">
            <span className="text-xs font-medium">Milestone Progress</span>
            <CheckCircle2 className="w-4 h-4 text-emerald-400" />
          </div>
          <div className="text-2xl font-black text-emerald-400">
            {milestoneCompletionPercentage}%
          </div>
          <p className="text-[11px] text-slate-500 mt-1">
            {completedMilestones} of {totalMilestones} done
          </p>
        </div>
      </div>

      {/* Health Score and Task Status Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <HealthScoreWidget healthScore={healthScore} />

        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6 flex flex-col justify-between">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-sm font-semibold text-slate-300 flex items-center gap-2">
              <Layers className="w-4 h-4 text-indigo-400" /> Task Status Distribution
            </h3>
            <span className="text-xs text-slate-500 font-mono">{totalTasks} tasks total</span>
          </div>
          <TaskStatusChart taskCountsByStatus={taskCountsByStatus} />
        </div>
      </div>

      {/* AI Risk Detection & Grounded Insights Layer */}
      {riskData && (
        <RiskRadarWidget riskData={riskData} isLoading={loading} />
      )}

      {/* Team Workload Section */}
      <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
          <div>
            <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
              <Users className="w-4 h-4 text-indigo-400" /> Team Workload Distribution
            </h3>
            <p className="text-xs text-slate-400 mt-1">
              Active tasks and estimated hours across project members.
            </p>
          </div>

          {workloadData && (
            <div className="flex items-center gap-2 text-xs">
              <span className="px-2 py-0.5 rounded-full bg-rose-500/15 text-rose-300 border border-rose-500/30">
                {workloadData.overloadedCount} Overloaded
              </span>
              <span className="px-2 py-0.5 rounded-full bg-emerald-500/15 text-emerald-300 border border-emerald-500/30">
                {workloadData.balancedCount} Balanced
              </span>
              <span className="px-2 py-0.5 rounded-full bg-amber-500/15 text-amber-300 border border-amber-500/30">
                {workloadData.underutilizedCount} Underutilized
              </span>
            </div>
          )}
        </div>

        {/* Workload Bar Chart */}
        <WorkloadChart members={workloadData?.members || []} />

        {/* Workload Member Badges */}
        {workloadData?.members && workloadData.members.length > 0 && (
          <div className="mt-6 pt-6 border-t border-slate-800/80 grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
            {workloadData.members.map((m) => (
              <div
                key={m.userId}
                className="bg-slate-950/60 border border-slate-800/80 rounded-xl p-3 flex items-center justify-between gap-2"
              >
                <div className="min-w-0">
                  <h4 className="text-xs font-semibold text-slate-200 truncate">{m.fullName}</h4>
                  <p className="text-[10px] text-slate-500 truncate">{m.email}</p>
                </div>
                <div className="text-right shrink-0">
                  <span
                    className={`inline-block px-1.5 py-0.5 rounded text-[10px] font-semibold border ${
                      m.workloadStatus === 'OVERLOADED'
                        ? 'bg-rose-500/15 text-rose-300 border-rose-500/30'
                        : m.workloadStatus === 'UNDERUTILIZED'
                        ? 'bg-amber-500/15 text-amber-300 border-amber-500/30'
                        : 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30'
                    }`}
                  >
                    {m.workloadStatus}
                  </span>
                  <div className="text-[10px] text-slate-400 mt-1 font-mono">
                    {m.activeTasksCount} tasks &bull; {m.totalEstimatedHours}h
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Lists Row: Upcoming vs Overdue */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Overdue Tasks List */}
        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
              <AlertCircle className="w-4 h-4 text-rose-400" /> Overdue Tasks
            </h3>
            <span className="text-xs px-2 py-0.5 rounded-full bg-rose-500/10 text-rose-300 border border-rose-500/20 font-mono">
              {overdueTasksCount}
            </span>
          </div>

          {overdueTasks.length === 0 ? (
            <div className="text-center py-8 text-xs text-slate-500 border border-dashed border-slate-800 rounded-xl">
              No overdue tasks &mdash; everything is on schedule!
            </div>
          ) : (
            <div className="space-y-2.5 max-h-80 overflow-y-auto pr-1">
              {overdueTasks.map((t) => (
                <div
                  key={t.id}
                  className="bg-slate-950/70 border border-rose-950/60 rounded-xl p-3 flex items-center justify-between gap-3 text-xs"
                >
                  <div className="min-w-0">
                    <p className="font-semibold text-slate-200 truncate">{t.title}</p>
                    <p className="text-[11px] text-slate-400 mt-0.5">
                      Assignee: {t.assigneeName || 'Unassigned'}
                    </p>
                  </div>
                  <div className="shrink-0 text-right">
                    <span className="text-rose-400 font-mono text-[11px] block">
                      Due {t.dueDate}
                    </span>
                    <span className="text-[10px] px-1.5 py-0.5 rounded bg-slate-900 text-slate-400 border border-slate-800 mt-1 inline-block">
                      {t.priority}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Tasks Due Next 7 Days List */}
        <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
              <Calendar className="w-4 h-4 text-amber-400" /> Tasks Due in Next 7 Days
            </h3>
            <span className="text-xs px-2 py-0.5 rounded-full bg-amber-500/10 text-amber-300 border border-amber-500/20 font-mono">
              {tasksDueNext7DaysCount}
            </span>
          </div>

          {tasksDueNext7Days.length === 0 ? (
            <div className="text-center py-8 text-xs text-slate-500 border border-dashed border-slate-800 rounded-xl">
              No deadlines scheduled for the next 7 days.
            </div>
          ) : (
            <div className="space-y-2.5 max-h-80 overflow-y-auto pr-1">
              {tasksDueNext7Days.map((t) => (
                <div
                  key={t.id}
                  className="bg-slate-950/70 border border-slate-800 rounded-xl p-3 flex items-center justify-between gap-3 text-xs"
                >
                  <div className="min-w-0">
                    <p className="font-semibold text-slate-200 truncate">{t.title}</p>
                    <p className="text-[11px] text-slate-400 mt-0.5">
                      Assignee: {t.assigneeName || 'Unassigned'}
                    </p>
                  </div>
                  <div className="shrink-0 text-right">
                    <span className="text-amber-400 font-mono text-[11px] block">
                      Due {t.dueDate}
                    </span>
                    <span className="text-[10px] px-1.5 py-0.5 rounded bg-slate-900 text-slate-400 border border-slate-800 mt-1 inline-block">
                      {t.status.replace('_', ' ')}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
