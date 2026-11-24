import React from 'react'
import { Search, X } from 'lucide-react'

export default function TaskFilterBar({
  filters,
  onChange,
  onReset,
  epics = [],
  sprints = [],
  milestones = [],
  members = [],
}) {
  const hasActiveFilters = Boolean(
    filters.q ||
    filters.status ||
    filters.priority ||
    filters.assigneeId ||
    filters.epicId ||
    filters.sprintId ||
    filters.milestoneId
  )

  const handleFieldChange = (key, value) => {
    onChange({
      ...filters,
      [key]: value,
    })
  }

  return (
    <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-3.5 mb-6 space-y-3">
      {/* Search Bar */}
      <div className="relative">
        <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
        <input
          type="text"
          value={filters.q || ''}
          onChange={(e) => handleFieldChange('q', e.target.value)}
          placeholder="Search tasks by title or description..."
          className="w-full bg-slate-950/80 border border-slate-800 rounded-lg pl-9 pr-8 py-2 text-xs text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500 transition-colors"
        />
        {filters.q && (
          <button
            type="button"
            onClick={() => handleFieldChange('q', '')}
            className="absolute right-2.5 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        )}
      </div>

      {/* Dropdown Filters */}
      <div className="flex flex-wrap items-center gap-2.5 text-xs">
        {/* Status */}
        <select
          value={filters.status || ''}
          onChange={(e) => handleFieldChange('status', e.target.value)}
          className="bg-slate-950/80 border border-slate-800 rounded-lg px-2.5 py-1.5 text-slate-300 focus:outline-none focus:border-indigo-500"
        >
          <option value="">All Statuses</option>
          <option value="TODO">To Do</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="BLOCKED">Blocked</option>
          <option value="IN_REVIEW">In Review</option>
          <option value="DONE">Done</option>
        </select>

        {/* Priority */}
        <select
          value={filters.priority || ''}
          onChange={(e) => handleFieldChange('priority', e.target.value)}
          className="bg-slate-950/80 border border-slate-800 rounded-lg px-2.5 py-1.5 text-slate-300 focus:outline-none focus:border-indigo-500"
        >
          <option value="">All Priorities</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="CRITICAL">Critical</option>
        </select>

        {/* Assignee */}
        <select
          value={filters.assigneeId || ''}
          onChange={(e) => handleFieldChange('assigneeId', e.target.value)}
          className="bg-slate-950/80 border border-slate-800 rounded-lg px-2.5 py-1.5 text-slate-300 focus:outline-none focus:border-indigo-500 max-w-[160px] truncate"
        >
          <option value="">All Assignees</option>
          {members.map((m) => (
            <option key={m.userId} value={m.userId}>
              {m.fullName || m.email}
            </option>
          ))}
        </select>

        {/* Epic */}
        <select
          value={filters.epicId || ''}
          onChange={(e) => handleFieldChange('epicId', e.target.value)}
          className="bg-slate-950/80 border border-slate-800 rounded-lg px-2.5 py-1.5 text-slate-300 focus:outline-none focus:border-indigo-500 max-w-[150px] truncate"
        >
          <option value="">All Epics</option>
          {epics.map((e) => (
            <option key={e.id} value={e.id}>
              {e.title}
            </option>
          ))}
        </select>

        {/* Sprint */}
        <select
          value={filters.sprintId || ''}
          onChange={(e) => handleFieldChange('sprintId', e.target.value)}
          className="bg-slate-950/80 border border-slate-800 rounded-lg px-2.5 py-1.5 text-slate-300 focus:outline-none focus:border-indigo-500 max-w-[150px] truncate"
        >
          <option value="">All Sprints</option>
          {sprints.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name}
            </option>
          ))}
        </select>

        {/* Milestone */}
        <select
          value={filters.milestoneId || ''}
          onChange={(e) => handleFieldChange('milestoneId', e.target.value)}
          className="bg-slate-950/80 border border-slate-800 rounded-lg px-2.5 py-1.5 text-slate-300 focus:outline-none focus:border-indigo-500 max-w-[150px] truncate"
        >
          <option value="">All Milestones</option>
          {milestones.map((m) => (
            <option key={m.id} value={m.id}>
              {m.title}
            </option>
          ))}
        </select>

        {/* Reset */}
        {hasActiveFilters && (
          <button
            type="button"
            onClick={onReset}
            className="text-xs text-indigo-400 hover:text-indigo-300 underline font-medium ml-1"
          >
            Clear filters
          </button>
        )}
      </div>
    </div>
  )
}
