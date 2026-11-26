import React from 'react'
import {
  X,
  User,
  Clock,
  Calendar,
  Layers,
  AlertTriangle,
  GitBranch,
  ShieldAlert,
  ArrowRight,
  Sparkles,
  Flame
} from 'lucide-react'

export default function TaskDetailsPanel({
  taskNode,
  allNodes = [],
  allEdges = [],
  cachedRiskData,
  onClose
}) {
  if (!taskNode) return null

  const taskId = taskNode.id

  // Determine incoming blockers (tasks that block this task)
  const incomingEdgeSources = allEdges
    .filter((e) => e.target === taskId && (e.label === 'BLOCKS' || e.data?.type === 'BLOCKS'))
    .map((e) => e.source)

  const blockingTasks = allNodes.filter((n) => incomingEdgeSources.includes(n.id))

  // Determine outgoing targets (tasks that this task blocks)
  const outgoingEdgeTargets = allEdges
    .filter((e) => e.source === taskId && (e.label === 'BLOCKS' || e.data?.type === 'BLOCKS'))
    .map((e) => e.target)

  const blockedDownstreamTasks = allNodes.filter((n) => outgoingEdgeTargets.includes(n.id))

  // Look for any cached AI insight relevant to this task from RiskRadar / Scope telemetry
  let taskInsight = null
  if (cachedRiskData?.risks) {
    if (taskNode.status === 'BLOCKED' || blockingTasks.length > 0) {
      taskInsight = cachedRiskData.risks.find((r) => r.category === 'DEPENDENCY')?.explanation
    } else if (taskNode.dueDate && new Date(taskNode.dueDate) < new Date() && taskNode.status !== 'DONE') {
      taskInsight = cachedRiskData.risks.find((r) => r.category === 'SCHEDULE')?.explanation
    }
  }

  return (
    <div className="w-80 sm:w-96 bg-slate-900 border-l border-slate-800 h-full flex flex-col shadow-2xl z-20 animate-slideLeft">
      {/* Header */}
      <div className="p-4 border-b border-slate-800 flex items-center justify-between bg-slate-900/90">
        <div className="flex items-center gap-2">
          <GitBranch className="w-4 h-4 text-indigo-400" />
          <h3 className="text-sm font-bold text-slate-100">Task Inspection</h3>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="p-1 text-slate-400 hover:text-slate-200 rounded hover:bg-slate-800 transition-colors cursor-pointer"
        >
          <X className="w-4 h-4" />
        </button>
      </div>

      {/* Body */}
      <div className="p-5 overflow-y-auto space-y-5 flex-1">
        {/* Title & Epic */}
        <div>
          <span className="text-[10px] font-mono uppercase tracking-wider text-indigo-400 font-semibold block mb-1">
            {taskNode.epicTitle || 'Uncategorized Epic'}
          </span>
          <h4 className="text-base font-bold text-white leading-snug">{taskNode.title}</h4>
        </div>

        {/* Critical Path Banner */}
        {(taskNode.criticalPath || taskNode.data?.criticalPath) && (
          <div className="p-3 rounded-xl bg-amber-500/15 border border-amber-500/40 text-xs shadow-lg shadow-amber-500/5">
            <div className="flex items-center gap-1.5 font-bold text-amber-300 mb-1">
              <Flame className="w-4 h-4 text-amber-400 fill-amber-400 shrink-0 animate-pulse" />
              Critical Path Item
            </div>
            <p className="text-amber-200/90 text-[11px] leading-relaxed">
              This task directly governs the minimum duration to complete this project. Any delay in finishing this task will directly delay the overall milestone/delivery date.
            </p>
          </div>
        )}

        {/* Status & Priority Grid */}
        <div className="grid grid-cols-2 gap-2 text-xs">
          <div className="p-2.5 rounded-lg bg-slate-950 border border-slate-800">
            <span className="text-[10px] text-slate-500 uppercase block mb-0.5">Status</span>
            <span className="font-semibold text-slate-200">{taskNode.status}</span>
          </div>
          <div className="p-2.5 rounded-lg bg-slate-950 border border-slate-800">
            <span className="text-[10px] text-slate-500 uppercase block mb-0.5">Priority</span>
            <span className="font-semibold text-slate-200">{taskNode.priority}</span>
          </div>
        </div>

        {/* Assignment & Due Date */}
        <div className="space-y-2 text-xs text-slate-300">
          <div className="flex items-center justify-between p-2 rounded-lg bg-slate-950/70 border border-slate-800/80">
            <span className="flex items-center gap-1.5 text-slate-400">
              <User className="w-3.5 h-3.5" /> Assignee
            </span>
            <span className="font-semibold text-slate-200">{taskNode.assigneeName || 'Unassigned'}</span>
          </div>

          <div className="flex items-center justify-between p-2 rounded-lg bg-slate-950/70 border border-slate-800/80">
            <span className="flex items-center gap-1.5 text-slate-400">
              <Calendar className="w-3.5 h-3.5" /> Due Date
            </span>
            <span className="font-semibold text-slate-200">{taskNode.dueDate || 'No due date'}</span>
          </div>

          {taskNode.estimateHours != null && (
            <div className="flex items-center justify-between p-2 rounded-lg bg-slate-950/70 border border-slate-800/80">
              <span className="flex items-center gap-1.5 text-slate-400">
                <Clock className="w-3.5 h-3.5" /> Estimate
              </span>
              <span className="font-semibold text-slate-200 font-mono">{taskNode.estimateHours} hours</span>
            </div>
          )}
        </div>

        {/* AI Insight (Cached where available) */}
        {taskInsight ? (
          <div className="p-3.5 rounded-xl bg-indigo-950/20 border border-indigo-500/30 text-xs text-indigo-300 space-y-1">
            <div className="flex items-center gap-1.5 font-semibold text-indigo-200">
              <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
              <span>AI Intelligence Insight</span>
            </div>
            <p className="text-[11px] leading-relaxed text-indigo-300/90">{taskInsight}</p>
          </div>
        ) : (
          <div className="p-3 rounded-lg bg-slate-950/40 border border-slate-800/60 text-[11px] text-slate-500">
            No critical active risk alerts cached for this specific task node.
          </div>
        )}

        {/* Blocked By (Incoming Dependencies) */}
        <div className="space-y-2 pt-2 border-t border-slate-800">
          <h5 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center gap-1.5">
            <ShieldAlert className="w-3.5 h-3.5 text-rose-400" />
            <span>Prerequisite Blockers ({blockingTasks.length})</span>
          </h5>

          {blockingTasks.length === 0 ? (
            <p className="text-xs text-slate-500 italic p-1">No upstream blocking tasks.</p>
          ) : (
            <div className="space-y-1.5">
              {blockingTasks.map((t) => (
                <div
                  key={t.id}
                  className="p-2 rounded-lg bg-slate-950 border border-slate-800 text-xs flex items-center justify-between"
                >
                  <span className="font-medium text-slate-200 truncate max-w-[200px]">
                    {t.title}
                  </span>
                  <span className="text-[10px] px-1.5 py-0.5 rounded bg-slate-800 text-slate-400 font-mono">
                    {t.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Blocks (Outgoing Dependencies) */}
        <div className="space-y-2 pt-2 border-t border-slate-800">
          <h5 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center gap-1.5">
            <ArrowRight className="w-3.5 h-3.5 text-purple-400" />
            <span>Downstream Dependents ({blockedDownstreamTasks.length})</span>
          </h5>

          {blockedDownstreamTasks.length === 0 ? (
            <p className="text-xs text-slate-500 italic p-1">No tasks depending on this output.</p>
          ) : (
            <div className="space-y-1.5">
              {blockedDownstreamTasks.map((t) => (
                <div
                  key={t.id}
                  className="p-2 rounded-lg bg-slate-950 border border-slate-800 text-xs flex items-center justify-between"
                >
                  <span className="font-medium text-slate-200 truncate max-w-[200px]">
                    {t.title}
                  </span>
                  <span className="text-[10px] px-1.5 py-0.5 rounded bg-slate-800 text-slate-400 font-mono">
                    {t.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
