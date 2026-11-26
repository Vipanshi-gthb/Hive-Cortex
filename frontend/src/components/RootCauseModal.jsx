import React, { useState, useEffect } from 'react'
import {
  X,
  AlertCircle,
  HelpCircle,
  CheckCircle2,
  Clock,
  User,
  ArrowRight,
  GitBranch,
  ShieldAlert,
  Loader2
} from 'lucide-react'
import { getMilestoneRootCause } from '../api/ai'

export default function RootCauseModal({ milestoneId, isOpen, onClose }) {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (isOpen && milestoneId) {
      fetchRootCause()
    } else {
      setData(null)
      setError(null)
    }
  }, [isOpen, milestoneId])

  const fetchRootCause = async () => {
    try {
      setLoading(true)
      setError(null)
      const res = await getMilestoneRootCause(milestoneId)
      setData(res)
    } catch (err) {
      setError(err?.response?.data?.error?.message || err.message || 'Failed to analyze milestone root cause.')
    } finally {
      setLoading(false)
    }
  }

  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-sm animate-fadeIn">
      <div className="bg-slate-900 border border-slate-800 rounded-2xl w-full max-w-2xl overflow-hidden shadow-2xl flex flex-col max-h-[90vh]">
        {/* Modal Header */}
        <div className="p-5 border-b border-slate-800/80 flex items-center justify-between bg-slate-900/90">
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-lg bg-indigo-500/10 border border-indigo-500/30 flex items-center justify-center text-indigo-400">
              <ShieldAlert className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-white">Root Cause Investigation</h3>
              <p className="text-[11px] text-slate-400">
                Deterministic blocker & dependency chain trace for delayed deliverables
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-1.5 text-slate-400 hover:text-white rounded-lg hover:bg-slate-800 transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Modal Body */}
        <div className="p-6 overflow-y-auto space-y-5">
          {loading && (
            <div className="py-12 flex flex-col items-center justify-center text-slate-400 space-y-2">
              <Loader2 className="w-6 h-6 animate-spin text-indigo-500" />
              <p className="text-xs">Tracing dependency graph and assignee workloads...</p>
            </div>
          )}

          {error && (
            <div className="p-3.5 rounded-xl bg-red-500/10 border border-red-500/30 text-xs text-red-300 flex items-center gap-2">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {data && !loading && (
            <div className="space-y-4">
              {/* Milestone Summary Header */}
              <div className="p-4 rounded-xl bg-slate-950/70 border border-slate-800 flex items-center justify-between gap-3">
                <div>
                  <h4 className="text-sm font-bold text-slate-100">{data.milestoneTitle}</h4>
                  <div className="flex items-center gap-3 text-xs text-slate-400 mt-1">
                    <span>Target Date: {data.targetDate || 'Not set'}</span>
                    <span>Status: {data.milestoneStatus}</span>
                  </div>
                </div>
                {data.delayed ? (
                  <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-rose-500/20 text-rose-300 border border-rose-500/40">
                    Delayed
                  </span>
                ) : (
                  <span className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/40">
                    On Track
                  </span>
                )}
              </div>

              {/* Root Cause AI Narrative / Summary */}
              <div className="p-4 rounded-xl bg-indigo-950/20 border border-indigo-500/30 text-xs text-indigo-200 leading-relaxed space-y-1">
                <span className="font-semibold text-indigo-300 block">Investigative Finding:</span>
                <p>{data.aiNarrative || data.rootCauseSummary}</p>
              </div>

              {/* Blocker Chain */}
              <div className="space-y-2">
                <h5 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center gap-1.5">
                  <GitBranch className="w-3.5 h-3.5 text-indigo-400" />
                  <span>Identified Upstream Blocker Chain ({data.blockerChain?.length || 0})</span>
                </h5>

                {!data.blockersIdentified || data.blockerChain?.length === 0 ? (
                  <div className="p-4 rounded-xl bg-slate-950/50 border border-slate-800/80 text-center text-xs text-slate-500">
                    <CheckCircle2 className="w-5 h-5 text-emerald-400 mx-auto mb-1" />
                    No upstream blockers identified for this milestone.
                  </div>
                ) : (
                  <div className="space-y-2">
                    {data.blockerChain.map((node) => (
                      <div
                        key={node.taskId}
                        className="p-3 rounded-xl bg-slate-950/80 border border-slate-800 hover:border-slate-700 transition-colors text-xs flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                      >
                        <div className="space-y-1 flex-1">
                          <div className="flex items-center gap-2">
                            <span className="font-semibold text-slate-200">{node.taskTitle}</span>
                            <span className="text-[10px] px-2 py-0.2 rounded bg-slate-800 text-slate-400">
                              {node.taskStatus}
                            </span>
                            {node.overdue && (
                              <span className="text-[10px] font-bold text-rose-400 bg-rose-500/10 px-1.5 py-0.5 rounded border border-rose-500/20">
                                Overdue
                              </span>
                            )}
                          </div>
                          <div className="flex items-center gap-3 text-[11px] text-slate-400">
                            <span className="flex items-center gap-1">
                              <User className="w-3 h-3 text-slate-500" />
                              {node.assigneeName}
                            </span>
                            {node.assigneeOverloaded && (
                              <span className="text-amber-400 font-semibold text-[10px]">
                                (Assignee Overloaded)
                              </span>
                            )}
                            {node.dueDate && (
                              <span className="flex items-center gap-1">
                                <Clock className="w-3 h-3 text-slate-500" />
                                Due {node.dueDate}
                              </span>
                            )}
                          </div>
                        </div>

                        {node.blockedByTaskIds?.length > 0 && (
                          <div className="text-[11px] text-slate-400 flex items-center gap-1">
                            <span>Blocked by {node.blockedByTaskIds.length} task(s)</span>
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>

        {/* Modal Footer */}
        <div className="p-4 border-t border-slate-800/80 flex justify-end bg-slate-900/90">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold transition-colors cursor-pointer"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}
