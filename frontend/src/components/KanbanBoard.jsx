import React, { useState } from 'react'
import KanbanColumn from './KanbanColumn'
import { AlertCircle } from 'lucide-react'

const COLUMNS = [
  { id: 'TODO', title: 'To Do', color: 'bg-slate-400', badgeBg: 'bg-slate-800 text-slate-300' },
  { id: 'IN_PROGRESS', title: 'In Progress', color: 'bg-blue-400', badgeBg: 'bg-blue-950 text-blue-300 border border-blue-800/40' },
  { id: 'BLOCKED', title: 'Blocked', color: 'bg-rose-400', badgeBg: 'bg-rose-950 text-rose-300 border border-rose-800/40' },
  { id: 'IN_REVIEW', title: 'In Review', color: 'bg-amber-400', badgeBg: 'bg-amber-950 text-amber-300 border border-amber-800/40' },
  { id: 'DONE', title: 'Done', color: 'bg-emerald-400', badgeBg: 'bg-emerald-950 text-emerald-300 border border-emerald-800/40' },
]

export default function KanbanBoard({
  tasks = [],
  onTaskClick,
  onTaskUpdate,
  onCreateTask,
  canCreate = false,
}) {
  const [errorMessage, setErrorMessage] = useState(null)

  // Handle drag-and-drop drop or dropdown change with optimistic update & rollback
  const handleMoveTask = async (taskId, newStatus, previousStatus) => {
    if (!newStatus) return

    const taskToUpdate = tasks.find((t) => t.id === taskId)
    if (!taskToUpdate || taskToUpdate.status === newStatus) return

    setErrorMessage(null)

    // Build updated task representation
    const updatedTask = {
      ...taskToUpdate,
      status: newStatus,
    }

    try {
      await onTaskUpdate(updatedTask, taskToUpdate)
    } catch (err) {
      setErrorMessage(err.message || 'Failed to update task status. Changes rolled back.')
      setTimeout(() => setErrorMessage(null), 5000)
    }
  }

  return (
    <div className="space-y-4">
      {errorMessage && (
        <div className="p-3 bg-rose-950/60 border border-rose-500/30 rounded-xl flex items-center justify-between text-rose-300 text-xs">
          <div className="flex items-center gap-2">
            <AlertCircle className="w-4 h-4 shrink-0 text-rose-400" />
            <span>{errorMessage}</span>
          </div>
          <button
            onClick={() => setErrorMessage(null)}
            className="text-rose-400 hover:text-rose-200 text-xs font-semibold ml-4"
          >
            Dismiss
          </button>
        </div>
      )}

      {/* Kanban Columns horizontal scroll */}
      <div className="flex gap-4 overflow-x-auto pb-4 pt-1">
        {COLUMNS.map((col) => {
          const colTasks = tasks.filter((t) => t.status === col.id)
          return (
            <KanbanColumn
              key={col.id}
              status={col.id}
              title={col.title}
              color={col.color}
              badgeBg={col.badgeBg}
              tasks={colTasks}
              onTaskClick={onTaskClick}
              onTaskDrop={(taskId, newStatus, fromStatus) =>
                handleMoveTask(taskId, newStatus, fromStatus)
              }
              onStatusChange={(taskId, newStatus) =>
                handleMoveTask(taskId, newStatus, taskToUpdate?.status)
              }
              onCreateTask={onCreateTask}
              canCreate={canCreate}
            />
          )
        })}
      </div>
    </div>
  )
}
