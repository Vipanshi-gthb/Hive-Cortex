import React, { useState } from 'react'
import TaskCard from './TaskCard'
import { Plus } from 'lucide-react'

export default function KanbanColumn({
  status,
  title,
  color,
  badgeBg,
  tasks = [],
  onTaskClick,
  onTaskDrop,
  onStatusChange,
  onCreateTask,
  canCreate = false,
}) {
  const [isOver, setIsOver] = useState(false)

  const handleDragOver = (e) => {
    e.preventDefault()
    e.dataTransfer.dropEffect = 'move'
    if (!isOver) setIsOver(true)
  }

  const handleDragLeave = (e) => {
    // Only set isOver to false if leaving the column boundary
    if (!e.currentTarget.contains(e.relatedTarget)) {
      setIsOver(false)
    }
  }

  const handleDrop = (e) => {
    e.preventDefault()
    setIsOver(false)
    try {
      const dataStr = e.dataTransfer.getData('application/json')
      if (!dataStr) return
      const { taskId, fromStatus } = JSON.parse(dataStr)
      if (taskId && fromStatus !== status) {
        onTaskDrop(taskId, status, fromStatus)
      }
    } catch (err) {
      console.error('Failed to parse dropped task payload', err)
    }
  }

  return (
    <div
      onDragOver={handleDragOver}
      onDragLeave={handleDragLeave}
      onDrop={handleDrop}
      className={`flex flex-col bg-slate-900/50 border rounded-2xl p-3 min-w-[280px] max-w-[320px] flex-1 shrink-0 transition-colors duration-150 ${
        isOver
          ? 'border-indigo-500/70 bg-indigo-950/20 ring-2 ring-indigo-500/20'
          : 'border-slate-800/80'
      }`}
    >
      {/* Column Header */}
      <div className="flex items-center justify-between pb-3 mb-3 border-b border-slate-800/60 px-1">
        <div className="flex items-center gap-2">
          <span className={`w-2.5 h-2.5 rounded-full ${color}`} />
          <h3 className="text-xs font-bold text-slate-200 uppercase tracking-wider">
            {title}
          </h3>
          <span
            className={`px-1.5 py-0.2 rounded-full text-[10px] font-semibold ${badgeBg}`}
          >
            {tasks.length}
          </span>
        </div>

        {canCreate && (
          <button
            onClick={() => onCreateTask && onCreateTask(status)}
            className="text-slate-400 hover:text-white p-1 rounded-lg hover:bg-slate-800 transition-colors"
            title={`Add task to ${title}`}
          >
            <Plus className="w-3.5 h-3.5" />
          </button>
        )}
      </div>

      {/* Task Cards Container */}
      <div className="flex-1 space-y-2.5 overflow-y-auto max-h-[calc(100vh-320px)] min-h-[150px] pr-0.5">
        {tasks.map((task) => (
          <TaskCard
            key={task.id}
            task={task}
            onClick={onTaskClick}
            onStatusChange={onStatusChange}
          />
        ))}

        {tasks.length === 0 && (
          <div
            className={`h-24 rounded-xl border-2 border-dashed flex items-center justify-center text-center p-3 transition-colors ${
              isOver
                ? 'border-indigo-500/60 bg-indigo-500/5 text-indigo-300'
                : 'border-slate-800/70 text-slate-600'
            }`}
          >
            <span className="text-[11px]">
              {isOver ? 'Drop task here' : 'No tasks'}
            </span>
          </div>
        )}
      </div>
    </div>
  )
}
