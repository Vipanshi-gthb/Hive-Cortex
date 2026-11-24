import React from 'react'
import CommentList from './CommentList'
import {
  X,
  Edit2,
  Trash2,
  Calendar,
  Clock,
  User,
  CheckCircle2,
  AlertTriangle,
  FolderTree,
  Flag,
  Target
} from 'lucide-react'

const STATUS_BADGES = {
  TODO: 'bg-slate-800 text-slate-300 border-slate-700',
  IN_PROGRESS: 'bg-blue-500/15 text-blue-300 border-blue-500/30',
  BLOCKED: 'bg-red-500/15 text-red-300 border-red-500/30',
  IN_REVIEW: 'bg-purple-500/15 text-purple-300 border-purple-500/30',
  DONE: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
}

const PRIORITY_BADGES = {
  LOW: 'text-slate-400 border-slate-700',
  MEDIUM: 'text-blue-400 border-blue-500/30',
  HIGH: 'text-amber-400 border-amber-500/30',
  CRITICAL: 'text-rose-400 border-rose-500/30 font-semibold',
}

export default function TaskDetailPanel({ task, onClose, onEdit, onDelete, isPm }) {
  if (!task) return null

  return (
    <div className="fixed inset-0 z-50 overflow-hidden bg-black/60 backdrop-blur-xs flex justify-end">
      <div className="w-full max-w-xl bg-slate-950 border-l border-slate-800 h-full flex flex-col shadow-2xl overflow-y-auto">
        {/* Header */}
        <div className="sticky top-0 z-10 bg-slate-950/95 backdrop-blur-sm border-b border-slate-800 px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <span
              className={`px-2.5 py-1 rounded-full text-xs border font-medium ${
                STATUS_BADGES[task.status] || STATUS_BADGES.TODO
              }`}
            >
              {task.status?.replace('_', ' ')}
            </span>
            <span
              className={`px-2.5 py-1 rounded-full text-xs border font-medium ${
                PRIORITY_BADGES[task.priority] || PRIORITY_BADGES.MEDIUM
              }`}
            >
              {task.priority} Priority
            </span>
          </div>

          <div className="flex items-center gap-2">
            {onEdit && (
              <button
                onClick={() => onEdit(task)}
                className="p-1.5 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
                title="Edit Task"
              >
                <Edit2 className="w-4 h-4" />
              </button>
            )}
            {isPm && onDelete && (
              <button
                onClick={() => onDelete(task.id)}
                className="p-1.5 text-slate-400 hover:text-rose-400 hover:bg-slate-800 rounded-lg transition-colors"
                title="Delete Task"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            )}
            <button
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition-colors"
              title="Close Panel"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Content */}
        <div className="p-6 flex-1 flex flex-col gap-6">
          <div>
            <h2 className="text-xl font-bold text-white tracking-tight">{task.title}</h2>
            {task.description ? (
              <p className="mt-3 text-slate-300 text-sm whitespace-pre-wrap leading-relaxed">
                {task.description}
              </p>
            ) : (
              <p className="mt-3 text-slate-500 text-sm italic">No description provided.</p>
            )}
          </div>

          {/* Details Grid */}
          <div className="grid grid-cols-2 gap-4 bg-slate-900/60 p-4 rounded-xl border border-slate-800/80 text-xs">
            <div className="flex items-center gap-2.5">
              <User className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-400 block">Assignee</span>
                <span className="font-medium text-slate-200">
                  {task.assigneeName || task.assigneeEmail || 'Unassigned'}
                </span>
              </div>
            </div>

            <div className="flex items-center gap-2.5">
              <Calendar className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-400 block">Due Date</span>
                <span className="font-medium text-slate-200">{task.dueDate || 'No due date'}</span>
              </div>
            </div>

            <div className="flex items-center gap-2.5">
              <Clock className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-400 block">Estimate</span>
                <span className="font-medium text-slate-200">
                  {task.estimateHours != null ? `${task.estimateHours} hrs` : 'None'}
                </span>
              </div>
            </div>

            <div className="flex items-center gap-2.5">
              <FolderTree className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-400 block">Epic</span>
                <span className="font-medium text-slate-200">{task.epicTitle || 'None'}</span>
              </div>
            </div>

            <div className="flex items-center gap-2.5">
              <Target className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-400 block">Sprint</span>
                <span className="font-medium text-slate-200">{task.sprintName || 'None'}</span>
              </div>
            </div>

            <div className="flex items-center gap-2.5">
              <Flag className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-400 block">Milestone</span>
                <span className="font-medium text-slate-200">{task.milestoneTitle || 'None'}</span>
              </div>
            </div>
          </div>

          {/* Comments Section */}
          <CommentList taskId={task.id} />
        </div>
      </div>
    </div>
  )
}
