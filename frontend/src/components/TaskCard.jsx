import React from 'react'
import { Calendar, Clock, AlertCircle } from 'lucide-react'

const PRIORITY_CONFIG = {
  LOW: { label: 'Low', badge: 'bg-slate-700/60 text-slate-300 border-slate-600/50', border: 'border-l-slate-500' },
  MEDIUM: { label: 'Med', badge: 'bg-blue-500/10 text-blue-300 border-blue-500/20', border: 'border-l-blue-500' },
  HIGH: { label: 'High', badge: 'bg-amber-500/10 text-amber-300 border-amber-500/20', border: 'border-l-amber-500' },
  CRITICAL: { label: 'Crit', badge: 'bg-rose-500/15 text-rose-300 border-rose-500/30', border: 'border-l-rose-500' },
}

export default function TaskCard({
  task,
  onClick,
  onStatusChange,
  isDragging = false,
}) {
  const priorityInfo = PRIORITY_CONFIG[task.priority] || PRIORITY_CONFIG.MEDIUM

  const handleDragStart = (e) => {
    e.dataTransfer.setData('application/json', JSON.stringify({ taskId: task.id, fromStatus: task.status }))
    e.dataTransfer.effectAllowed = 'move'
  }

  // Get user initials
  const assigneeInitials = task.assigneeName
    ? task.assigneeName
        .split(' ')
        .map((n) => n[0])
        .join('')
        .toUpperCase()
        .slice(0, 2)
    : null

  return (
    <div
      draggable
      onDragStart={handleDragStart}
      onClick={() => onClick && onClick(task)}
      className={`group relative bg-slate-900/90 hover:bg-slate-850 border border-slate-800 hover:border-indigo-500/50 rounded-xl p-3.5 shadow-sm hover:shadow-md transition-all cursor-grab active:cursor-grabbing border-l-4 ${
        priorityInfo.border
      } ${isDragging ? 'opacity-40 scale-95' : 'opacity-100'}`}
    >
      <div className="flex items-start justify-between gap-2 mb-2">
        <h4 className="text-xs font-semibold text-slate-100 group-hover:text-white leading-snug line-clamp-2">
          {task.title}
        </h4>
        <span
          className={`shrink-0 text-[10px] font-medium px-1.5 py-0.5 rounded border ${priorityInfo.badge}`}
        >
          {priorityInfo.label}
        </span>
      </div>

      {task.description && (
        <p className="text-[11px] text-slate-400 line-clamp-2 mb-3 leading-relaxed">
          {task.description}
        </p>
      )}

      {/* Meta indicators */}
      <div className="flex items-center justify-between gap-2 mt-auto pt-2 border-t border-slate-800/60 text-[10px] text-slate-400">
        <div className="flex items-center gap-2">
          {task.dueDate && (
            <span className="flex items-center gap-1 text-slate-400">
              <Calendar className="w-3 h-3 text-slate-500" />
              {task.dueDate}
            </span>
          )}
          {task.estimateHours != null && (
            <span className="flex items-center gap-1 text-slate-400">
              <Clock className="w-3 h-3 text-slate-500" />
              {task.estimateHours}h
            </span>
          )}
        </div>

        {/* Assignee Avatar / Initials or fallback quick move */}
        <div className="flex items-center gap-1.5">
          {assigneeInitials ? (
            <div
              title={`Assigned to ${task.assigneeName}`}
              className="w-5 h-5 rounded-full bg-indigo-900/70 border border-indigo-500/40 text-indigo-200 flex items-center justify-center font-bold text-[9px]"
            >
              {assigneeInitials}
            </div>
          ) : (
            <span className="text-[10px] text-slate-500 italic">Unassigned</span>
          )}

          {/* Quick status change dropdown for accessibility / keyboard / mobile */}
          {onStatusChange && (
            <select
              value={task.status}
              onClick={(e) => e.stopPropagation()}
              onChange={(e) => onStatusChange(task.id, e.target.value)}
              className="opacity-0 group-hover:opacity-100 focus:opacity-100 transition-opacity bg-slate-950 border border-slate-700 text-slate-300 rounded text-[10px] px-1 py-0.5"
              title="Move status"
            >
              <option value="TODO">To Do</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="BLOCKED">Blocked</option>
              <option value="IN_REVIEW">In Review</option>
              <option value="DONE">Done</option>
            </select>
          )}
        </div>
      </div>
    </div>
  )
}
