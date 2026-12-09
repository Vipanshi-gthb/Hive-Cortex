import React, { useState, useEffect, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getProject, getProjectMembers } from '../api/projects'
import { getTasks } from '../api/tasks'
import { runWhatIfSimulation } from '../api/simulation'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import {
  ArrowLeft,
  Play,
  Sparkles,
  Calendar,
  Flame,
  Flag,
  AlertCircle,
  ArrowRight,
  Clock,
} from 'lucide-react'

export default function WhatIfSimulator() {
  const { id: projectId } = useParams()

  const [project, setProject] = useState(null)
  const [members, setMembers] = useState([])
  const [tasks, setTasks] = useState([])
  const [scenarioType, setScenarioType] = useState('MEMBER_UNAVAILABLE')
  const [memberId, setMemberId] = useState('')
  const [taskId, setTaskId] = useState('')
  const [delayDays, setDelayDays] = useState(3)
  const [result, setResult] = useState(null)

  const [loading, setLoading] = useState(true)
  const [running, setRunning] = useState(false)
  const [error, setError] = useState(null)
  const [simError, setSimError] = useState(null)

  const loadWorkspace = useCallback(async () => {
    if (!projectId) return
    try {
      setLoading(true)
      setError(null)
      const [proj, memberList, taskList] = await Promise.all([
        getProject(projectId),
        getProjectMembers(projectId),
        getTasks(projectId),
      ])
      setProject(proj)
      const mList = Array.isArray(memberList) ? memberList : []
      const tList = Array.isArray(taskList) ? taskList : []
      setMembers(mList)
      setTasks(tList)
      if (mList.length > 0) setMemberId(mList[0].userId)
      const openTasks = tList.filter((t) => t.status !== 'DONE')
      if (openTasks.length > 0) setTaskId(openTasks[0].id)
    } catch (err) {
      setError(err.message || 'Failed to load simulator context.')
    } finally {
      setLoading(false)
    }
  }, [projectId])

  useEffect(() => {
    loadWorkspace()
  }, [loadWorkspace])

  const handleRunSimulation = async (e) => {
    e.preventDefault()
    setSimError(null)
    setRunning(true)
    try {
      const payload = {
        scenarioType,
        memberId: scenarioType === 'MEMBER_UNAVAILABLE' ? memberId : null,
        taskId: scenarioType === 'TASK_DELAY' ? taskId : null,
        delayDays: Number(delayDays),
        includeAiNarration: true,
      }
      const res = await runWhatIfSimulation(projectId, payload)
      setResult(res)
    } catch (err) {
      setSimError(err.message || 'Simulation failed.')
    } finally {
      setRunning(false)
    }
  }

  if (loading) {
    return <LoadingState message="Loading What-If Simulator..." />
  }

  if (error) {
    return (
      <ErrorState
        title="Unable to Load Simulator"
        message={error}
        onRetry={loadWorkspace}
        backTo={`/projects/${projectId}`}
        backLabel="Back to Project"
      />
    )
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <Link
          to={`/projects/${projectId}`}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 uppercase tracking-wider"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to {project?.name || 'Project'}
        </Link>
        <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-indigo-500/15 border border-indigo-500/30 text-indigo-300 text-xs font-semibold">
          <Clock className="w-3.5 h-3.5" /> Deterministic Schedule Simulator
        </span>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Scenario Input Form */}
        <form
          onSubmit={handleRunSimulation}
          className="lg:col-span-4 bg-slate-900/70 border border-slate-800 rounded-2xl p-6 space-y-4"
        >
          <div>
            <h1 className="text-base font-bold text-white">What-If Scenario</h1>
            <p className="text-xs text-slate-400 mt-0.5">
              Simulate schedule propagation across task dependencies and milestones.
            </p>
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Scenario Type</label>
            <select
              value={scenarioType}
              onChange={(e) => setScenarioType(e.target.value)}
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
            >
              <option value="MEMBER_UNAVAILABLE">Team Member Unavailable</option>
              <option value="TASK_DELAY">Specific Task Delayed</option>
            </select>
          </div>

          {scenarioType === 'MEMBER_UNAVAILABLE' ? (
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Team Member</label>
              <select
                value={memberId}
                onChange={(e) => setMemberId(e.target.value)}
                required
                className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
              >
                {members.map((m) => (
                  <option key={m.userId} value={m.userId}>
                    {m.fullName} ({m.projectRole || m.globalRole})
                  </option>
                ))}
              </select>
            </div>
          ) : (
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Task to Delay</label>
              <select
                value={taskId}
                onChange={(e) => setTaskId(e.target.value)}
                required
                className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
              >
                {tasks
                  .filter((t) => t.status !== 'DONE')
                  .map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.title} ({t.status})
                    </option>
                  ))}
              </select>
            </div>
          )}

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">
              Duration / Delay (Days)
            </label>
            <input
              type="number"
              min={1}
              max={365}
              required
              value={delayDays}
              onChange={(e) => setDelayDays(e.target.value)}
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
            />
          </div>

          {simError && (
            <div className="p-2.5 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs flex items-center gap-2">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{simError}</span>
            </div>
          )}

          <button
            type="submit"
            disabled={running}
            className="w-full py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Play className="w-3.5 h-3.5" />
            {running ? 'Simulating Propagation...' : 'Run Simulation'}
          </button>
        </form>

        {/* Results & Before/After Comparison */}
        <div className="lg:col-span-8 space-y-5">
          {!result ? (
            <div className="bg-slate-900/60 border border-dashed border-slate-800 rounded-2xl p-12 text-center text-xs text-slate-400">
              Configure a hypothetical unavailability or task delay on the left and click &ldquo;Run Simulation&rdquo; to inspect downstream impacts.
            </div>
          ) : (
            <>
              {/* Metrics Row */}
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-4">
                  <span className="text-[11px] text-slate-400 block">Affected Tasks</span>
                  <span className="text-2xl font-black text-amber-400 mt-1 block">
                    {result.affectedTasks?.length || 0}
                  </span>
                </div>
                <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-4">
                  <span className="text-[11px] text-slate-400 block">Impacted Milestones</span>
                  <span className="text-2xl font-black text-rose-400 mt-1 block">
                    {result.affectedMilestones?.length || 0}
                  </span>
                </div>
                <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-4">
                  <span className="text-[11px] text-slate-400 block">Critical Path (Before &rarr; After)</span>
                  <span className="text-lg font-black text-slate-100 font-mono mt-1 block">
                    {result.baselineCriticalPathDuration}h &rarr; {result.simulatedCriticalPathDuration}h
                  </span>
                </div>
              </div>

              {/* AI Narration Card */}
              <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-5 space-y-2">
                <div className="flex items-center justify-between">
                  <h2 className="text-sm font-bold text-white flex items-center gap-2">
                    <Sparkles className="w-4 h-4 text-indigo-400" /> Impact Summary
                  </h2>
                  <span className="text-[10px] font-mono px-2 py-0.5 rounded-full bg-slate-800 text-slate-300 border border-slate-700">
                    {result.aiAvailable ? 'Gemini Grounded Narration' : 'Deterministic Summary'}
                  </span>
                </div>
                <p className="text-xs text-slate-300 leading-relaxed">{result.aiNarration}</p>
              </div>

              {/* Impacted Milestones */}
              {result.affectedMilestones?.length > 0 && (
                <div className="bg-slate-900/70 border border-rose-500/30 rounded-2xl p-5 space-y-3">
                  <h3 className="text-sm font-bold text-rose-300 flex items-center gap-2">
                    <Flag className="w-4 h-4" /> Impacted Milestones ({result.affectedMilestones.length})
                  </h3>
                  <div className="space-y-2">
                    {result.affectedMilestones.map((m) => (
                      <div
                        key={m.milestoneId}
                        className="p-3 rounded-xl bg-slate-950/80 border border-slate-800 flex flex-wrap items-center justify-between gap-2 text-xs"
                      >
                        <span className="font-semibold text-white">{m.title}</span>
                        <div className="flex items-center gap-2 font-mono">
                          <span className="text-slate-400">{m.originalTargetDate}</span>
                          <ArrowRight className="w-3.5 h-3.5 text-rose-400" />
                          <span className="text-rose-300 font-bold">{m.projectedTargetDate}</span>
                          <span className="px-2 py-0.5 rounded-full bg-rose-500/20 text-rose-300 border border-rose-500/30 text-[10px]">
                            +{m.shiftDays}d
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Before/After Task Schedule Table */}
              <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-5 space-y-3">
                <h3 className="text-sm font-bold text-slate-100 flex items-center gap-2">
                  <Calendar className="w-4 h-4 text-amber-400" /> Before vs After Task Dates
                </h3>
                {result.affectedTasks?.length === 0 ? (
                  <p className="text-xs text-slate-500 py-4 text-center">
                    No active tasks experience schedule slippage under this scenario.
                  </p>
                ) : (
                  <div className="space-y-2">
                    {result.affectedTasks.map((t) => (
                      <div
                        key={t.taskId}
                        className="p-3 rounded-xl bg-slate-950/80 border border-slate-800 flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs"
                      >
                        <div className="min-w-0 space-y-0.5">
                          <div className="flex items-center gap-2">
                            <span className="font-semibold text-slate-100 truncate">{t.title}</span>
                            {t.criticalPath && (
                              <span className="inline-flex items-center gap-1 px-1.5 py-0.2 rounded bg-amber-500/20 text-amber-300 border border-amber-500/30 text-[10px] font-bold">
                                <Flame className="w-2.5 h-2.5" /> CP
                              </span>
                            )}
                          </div>
                          <p className="text-[11px] text-slate-400">
                            {t.assigneeName} &bull; {t.reason}
                          </p>
                        </div>

                        <div className="flex items-center gap-2 font-mono shrink-0">
                          <span className="text-slate-400">{t.originalDueDate}</span>
                          <ArrowRight className="w-3.5 h-3.5 text-amber-400" />
                          <span className="text-amber-300 font-bold">{t.projectedDueDate}</span>
                          <span className="px-2 py-0.5 rounded-full bg-amber-500/15 text-amber-300 border border-amber-500/30 text-[10px]">
                            +{t.shiftDays}d
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  )
}
