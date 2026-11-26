import React, { memo } from 'react'
import { Handle, Position } from '@xyflow/react'
import { Clock, User, AlertCircle, CheckCircle2, AlertTriangle, Flame } from 'lucide-react'

const STATUS_THEMES = {
  TODO: {
    bg: 'bg-slate-900',
    border: 'border-slate-700',
    headerBg: 'bg-slate-800/80 text-slate-300',
    badge: 'bg-slate-800 text-slate-300 border-slate-700'
  },
  IN_PROGRESS: {
    bg: 'bg-slate-900',
    border: 'border-blue-500/50',
    headerBg: 'bg-blue-950/60 text-blue-300',
    badge: 'bg-blue-500/20 text-blue-300 border-blue-500/40'
  },
  BLOCKED: {
    bg: 'bg-slate-900',
    border: 'border-rose-500/60 ring-1 ring-rose-500/30',
    headerBg: 'bg-rose-950/60 text-rose-300',
    badge: 'bg-rose-500/20 text-rose-300 border-rose-500/40'
  },
  IN_REVIEW: {
    bg: 'bg-slate-900',
    border: 'border-purple-500/50',
    headerBg: 'bg-purple-950/60 text-purple-300',
    badge: 'bg-purple-500/20 text-purple-300 border-purple-500/40'
  },
  DONE: {
    bg: 'bg-slate-900/90',
    border: 'border-emerald-500/50',
    headerBg: 'bg-emerald-950/60 text-emerald-300',
    badge: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40'
  }
}

const PRIORITY_BADGES = {
  CRITICAL: 'text-rose-400 bg-rose-500/10 border-rose-500/30',
  HIGH: 'text-amber-400 bg-amber-500/10 border-amber-500/30',
  MEDIUM: 'text-indigo-400 bg-indigo-500/10 border-indigo-500/30',
  LOW: 'text-slate-400 bg-slate-800 border-slate-700'
}

function TaskNode({ data, selected }) {
  const statusTheme = STATUS_THEMES[data.status] || STATUS_THEMES.TODO
  const priorityBadge = PRIORITY_BADGES[data.priority] || PRIORITY_BADGES.MEDIUM
  const isCritical = Boolean(data.criticalPath)
  const isDimmed = Boolean(data.dimmed)

  return (
    <div
      className={`w-64 rounded-xl border shadow-xl transition-all ${statusTheme.bg} ${statusTheme.border} ${
        isCritical ? 'ring-2 ring-amber-500/90 shadow-amber-500/30' : ''
      } ${
        isDimmed ? 'opacity-30 hover:opacity-100' : ''
      } ${
        selected ? 'ring-2 ring-indigo-500 shadow-indigo-500/20 scale-[1.02]' : 'hover:border-slate-500'
      }`}
    >
      {/* Target handle for incoming prerequisite blockers */}
      <Handle
        type="target"
        position={Position.Left}
        className={`w-3 h-3 !border-2 !border-slate-950 ${isCritical ? '!bg-amber-400' : '!bg-indigo-500'}`}
      />

      {/* Header with status & priority badges */}
      <div className={`px-3 py-2 rounded-t-xl flex items-center justify-between text-[11px] font-semibold ${
        isCritical ? 'bg-amber-950/40 text-amber-200 border-b border-amber-500/20' : statusTheme.headerBg
      }`}>
        <div className="flex items-center gap-1.5 truncate max-w-[120px]">
          {isCritical && (
            <Flame className="w-3.5 h-3.5 text-amber-400 fill-amber-400 shrink-0 animate-pulse" />
          )}
          <span className="truncate">{data.epicTitle || 'Task'}</span>
        </div>
        <div className="flex items-center gap-1.5">
          {isCritical && (
            <span className="px-1 py-0.2 rounded text-[9px] font-extrabold tracking-wider uppercase bg-amber-500/25 text-amber-300 border border-amber-500/40">
              CP
            </span>
          )}
          <span className={`px-1.5 py-0.5 rounded text-[10px] font-mono border ${priorityBadge}`}>
            {data.priority}
          </span>
          <span className={`px-1.5 py-0.5 rounded text-[10px] border ${statusTheme.badge}`}>
            {data.status}
          </span>
        </div>
      </div>

      {/* Body content */}
      <div className="p-3 space-y-2">
        <p className="font-semibold text-xs text-slate-100 line-clamp-2 leading-snug">
          {data.title}
        </p>

        <div className="flex items-center justify-between text-[11px] text-slate-400 pt-1 border-t border-slate-800/80">
          <div className="flex items-center gap-1 truncate max-w-[130px]">
            <User className="w-3 h-3 text-slate-500 shrink-0" />
            <span className="truncate">{data.assigneeName || 'Unassigned'}</span>
          </div>

          {data.estimateHours != null && (
            <div className="flex items-center gap-1 font-mono text-[10px] text-slate-300">
              <Clock className="w-3 h-3 text-slate-500" />
              <span>{data.estimateHours}h</span>
            </div>
          )}
        </div>
      </div>

      {/* Source handle for outgoing downstream blocks */}
      <Handle
        type="source"
        position={Position.Right}
        className="w-3 h-3 !bg-purple-500 !border-2 !border-slate-950"
      />
    </div>
  )
}

export default memo(TaskNode)
