import React, { useState } from 'react'
import {
  ChevronDown,
  ChevronRight,
  Layers,
  CheckSquare,
  Flag,
  GitBranch,
  Trash2,
  Edit2,
  Clock,
  AlertCircle,
  Plus
} from 'lucide-react'

export default function PlanReviewTree({ plan, onPlanChange }) {
  const [collapsedEpics, setCollapsedEpics] = useState({})

  if (!plan) return null

  const toggleEpicCollapse = (idx) => {
    setCollapsedEpics((prev) => ({ ...prev, [idx]: !prev[idx] }))
  }

  // Edit Project Level Info
  const handleProjectNameChange = (val) => {
    onPlanChange({ ...plan, projectName: val })
  }

  const handleProjectDescChange = (val) => {
    onPlanChange({ ...plan, projectDescription: val })
  }

  // Epic Handlers
  const handleEpicChange = (epicIdx, field, val) => {
    const updatedEpics = [...(plan.epics || [])]
    updatedEpics[epicIdx] = { ...updatedEpics[epicIdx], [field]: val }
    onPlanChange({ ...plan, epics: updatedEpics })
  }

  const handleDeleteEpic = (epicIdx) => {
    const updatedEpics = (plan.epics || []).filter((_, i) => i !== epicIdx)
    onPlanChange({ ...plan, epics: updatedEpics })
  }

  // Task Handlers
  const handleTaskChange = (epicIdx, taskIdx, field, val) => {
    const updatedEpics = [...(plan.epics || [])]
    const updatedTasks = [...(updatedEpics[epicIdx].tasks || [])]
    updatedTasks[taskIdx] = { ...updatedTasks[taskIdx], [field]: val }
    updatedEpics[epicIdx] = { ...updatedEpics[epicIdx], tasks: updatedTasks }
    onPlanChange({ ...plan, epics: updatedEpics })
  }

  const handleDeleteTask = (epicIdx, taskIdx) => {
    const updatedEpics = [...(plan.epics || [])]
    const deletedTask = updatedEpics[epicIdx].tasks[taskIdx]
    const updatedTasks = updatedEpics[epicIdx].tasks.filter((_, i) => i !== taskIdx)
    updatedEpics[epicIdx] = { ...updatedEpics[epicIdx], tasks: updatedTasks }

    // If task has tempId, also clean up any dependencies referring to it
    let updatedDeps = plan.dependencies || []
    if (deletedTask?.tempId) {
      updatedDeps = updatedDeps.filter(
        (d) => d.sourceTempId !== deletedTask.tempId && d.targetTempId !== deletedTask.tempId
      )
    }

    onPlanChange({ ...plan, epics: updatedEpics, dependencies: updatedDeps })
  }

  // Milestone Handlers
  const handleMilestoneChange = (idx, field, val) => {
    const updatedMilestones = [...(plan.milestones || [])]
    updatedMilestones[idx] = { ...updatedMilestones[idx], [field]: val }
    onPlanChange({ ...plan, milestones: updatedMilestones })
  }

  const handleDeleteMilestone = (idx) => {
    const updatedMilestones = (plan.milestones || []).filter((_, i) => i !== idx)
    onPlanChange({ ...plan, milestones: updatedMilestones })
  }

  // Dependency Handlers
  const handleDeleteDependency = (idx) => {
    const updatedDeps = (plan.dependencies || []).filter((_, i) => i !== idx)
    onPlanChange({ ...plan, dependencies: updatedDeps })
  }

  return (
    <div className="space-y-6">
      {/* Staged Draft Banner */}
      <div className="p-4 rounded-xl border border-amber-500/30 bg-amber-500/10 flex items-start gap-3">
        <AlertCircle className="w-5 h-5 text-amber-400 shrink-0 mt-0.5" />
        <div className="text-sm">
          <p className="font-semibold text-amber-200">
            AI-Suggested Draft (Staged &mdash; Not Saved to Live Domain Tables)
          </p>
          <p className="text-amber-300/80 text-xs mt-0.5 leading-relaxed">
            Review and adjust titles, priorities, estimates, or delete unwanted items below.
            No live projects, epics, tasks, or milestones will be created until you explicitly click <strong>Approve Plan</strong>.
          </p>
        </div>
      </div>

      {/* Project Meta Editor */}
      <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-4 shadow-sm">
        <div className="flex items-center gap-2 text-indigo-400 font-semibold text-sm">
          <Layers className="w-4 h-4" />
          <span>Project Overview</span>
        </div>
        <div className="space-y-3">
          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1">Project Name</label>
            <input
              type="text"
              value={plan.projectName || ''}
              onChange={(e) => handleProjectNameChange(e.target.value)}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-700/80 rounded-lg text-slate-100 text-sm focus:outline-none focus:border-indigo-500 font-medium"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1">Project Scope & Description</label>
            <textarea
              rows={2}
              value={plan.projectDescription || ''}
              onChange={(e) => handleProjectDescChange(e.target.value)}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-700/80 rounded-lg text-slate-200 text-xs focus:outline-none focus:border-indigo-500"
            />
          </div>
        </div>

        {/* Requirements & Gaps Badges */}
        {(plan.extractedRequirements?.length > 0 || plan.detectedGaps?.length > 0) && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-3 border-t border-slate-800">
            {plan.extractedRequirements?.length > 0 && (
              <div>
                <span className="text-xs font-semibold text-slate-300 block mb-1.5">
                  Extracted Requirements ({plan.extractedRequirements.length})
                </span>
                <ul className="space-y-1 text-xs text-slate-400">
                  {plan.extractedRequirements.map((req, i) => (
                    <li key={i} className="flex items-start gap-1.5">
                      <span className="text-emerald-400 font-bold">&#8226;</span>
                      <span>{req}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}
            {plan.detectedGaps?.length > 0 && (
              <div>
                <span className="text-xs font-semibold text-amber-300 block mb-1.5">
                  Detected Gaps & Clarifications ({plan.detectedGaps.length})
                </span>
                <ul className="space-y-1 text-xs text-amber-400/80">
                  {plan.detectedGaps.map((gap, i) => (
                    <li key={i} className="flex items-start gap-1.5">
                      <span className="text-amber-400 font-bold">&#8226;</span>
                      <span>{gap}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}
      </div>

      {/* Epics and Tasks Section */}
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
            <Layers className="w-4 h-4 text-purple-400" />
            <span>Epics & Tasks ({plan.epics?.length || 0} Epics)</span>
          </h3>
        </div>

        <div className="space-y-3">
          {(plan.epics || []).map((epic, epicIdx) => {
            const isCollapsed = collapsedEpics[epicIdx]
            return (
              <div
                key={epicIdx}
                className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden transition-all shadow-sm"
              >
                {/* Epic Header */}
                <div className="p-4 bg-slate-900/90 border-b border-slate-800/80 flex items-center justify-between gap-3">
                  <div className="flex items-center gap-2.5 flex-1">
                    <button
                      type="button"
                      onClick={() => toggleEpicCollapse(epicIdx)}
                      className="p-1 text-slate-400 hover:text-slate-200 rounded hover:bg-slate-800 cursor-pointer"
                    >
                      {isCollapsed ? <ChevronRight className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
                    </button>
                    <div className="flex-1 space-y-1">
                      <input
                        type="text"
                        value={epic.title || ''}
                        onChange={(e) => handleEpicChange(epicIdx, 'title', e.target.value)}
                        placeholder="Epic title"
                        className="w-full bg-transparent font-semibold text-sm text-slate-100 focus:outline-none focus:bg-slate-950/60 px-2 py-0.5 rounded border border-transparent focus:border-slate-700"
                      />
                      <input
                        type="text"
                        value={epic.description || ''}
                        onChange={(e) => handleEpicChange(epicIdx, 'description', e.target.value)}
                        placeholder="Epic description (optional)"
                        className="w-full bg-transparent text-xs text-slate-400 focus:outline-none focus:bg-slate-950/60 px-2 py-0.5 rounded border border-transparent focus:border-slate-700"
                      />
                    </div>
                  </div>

                  <div className="flex items-center gap-2">
                    <span className="text-xs px-2 py-0.5 rounded-full bg-purple-500/10 text-purple-300 border border-purple-500/20 font-mono">
                      {epic.tasks?.length || 0} tasks
                    </span>
                    <button
                      type="button"
                      onClick={() => handleDeleteEpic(epicIdx)}
                      className="p-1.5 text-slate-500 hover:text-red-400 rounded-lg hover:bg-red-500/10 transition-colors"
                      title="Remove Epic"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>

                {/* Epic Tasks List */}
                {!isCollapsed && (
                  <div className="p-4 space-y-2.5 bg-slate-950/40">
                    {(epic.tasks || []).length === 0 ? (
                      <p className="text-xs text-slate-500 italic p-2">No tasks in this epic.</p>
                    ) : (
                      epic.tasks.map((task, taskIdx) => (
                        <div
                          key={taskIdx}
                          className="p-3 rounded-lg bg-slate-900/80 border border-slate-800/80 hover:border-slate-700 transition-all flex flex-col sm:flex-row sm:items-center justify-between gap-3 text-xs"
                        >
                          <div className="flex items-start gap-2.5 flex-1">
                            <CheckSquare className="w-4 h-4 text-indigo-400 shrink-0 mt-1" />
                            <div className="flex-1 space-y-1">
                              <div className="flex items-center gap-2">
                                {task.tempId && (
                                  <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-slate-800 text-slate-400 border border-slate-700">
                                    {task.tempId}
                                  </span>
                                )}
                                <input
                                  type="text"
                                  value={task.title || ''}
                                  onChange={(e) => handleTaskChange(epicIdx, taskIdx, 'title', e.target.value)}
                                  className="w-full bg-transparent font-medium text-slate-200 focus:outline-none focus:bg-slate-950/80 px-1.5 py-0.5 rounded border border-transparent focus:border-slate-700"
                                />
                              </div>
                              <input
                                type="text"
                                value={task.description || ''}
                                onChange={(e) => handleTaskChange(epicIdx, taskIdx, 'description', e.target.value)}
                                placeholder="Task description..."
                                className="w-full bg-transparent text-[11px] text-slate-400 focus:outline-none focus:bg-slate-950/80 px-1.5 py-0.5 rounded border border-transparent focus:border-slate-700"
                              />
                            </div>
                          </div>

                          <div className="flex items-center gap-2 self-end sm:self-center">
                            {/* Priority Selector */}
                            <select
                              value={task.priority || 'MEDIUM'}
                              onChange={(e) => handleTaskChange(epicIdx, taskIdx, 'priority', e.target.value)}
                              className="px-2 py-1 bg-slate-950 border border-slate-800 rounded text-[11px] text-slate-300 focus:outline-none"
                            >
                              <option value="LOW">LOW</option>
                              <option value="MEDIUM">MEDIUM</option>
                              <option value="HIGH">HIGH</option>
                              <option value="CRITICAL">CRITICAL</option>
                            </select>

                            {/* Estimate Hours */}
                            <div className="flex items-center gap-1 bg-slate-950 px-2 py-1 rounded border border-slate-800 text-slate-400 text-[11px]">
                              <Clock className="w-3 h-3 text-slate-500" />
                              <input
                                type="number"
                                step="0.5"
                                value={task.estimateHours ?? 8}
                                onChange={(e) =>
                                  handleTaskChange(epicIdx, taskIdx, 'estimateHours', parseFloat(e.target.value) || 0)
                                }
                                className="w-10 bg-transparent text-slate-200 text-right focus:outline-none"
                              />
                              <span>h</span>
                            </div>

                            {/* Delete Task */}
                            <button
                              type="button"
                              onClick={() => handleDeleteTask(epicIdx, taskIdx)}
                              className="p-1 text-slate-500 hover:text-red-400 rounded hover:bg-red-500/10"
                              title="Delete Task"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                )}
              </div>
            )
          })}
        </div>
      </div>

      {/* Suggested Milestones */}
      <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
            <Flag className="w-4 h-4 text-emerald-400" />
            <span>Suggested Milestones ({plan.milestones?.length || 0})</span>
          </h3>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {(plan.milestones || []).map((m, idx) => (
            <div
              key={idx}
              className="p-3 bg-slate-950/70 border border-slate-800 rounded-lg flex items-center justify-between gap-2"
            >
              <div className="flex-1 space-y-1">
                <input
                  type="text"
                  value={m.title || ''}
                  onChange={(e) => handleMilestoneChange(idx, 'title', e.target.value)}
                  className="w-full bg-transparent text-xs font-semibold text-slate-200 focus:outline-none focus:bg-slate-900 px-1 py-0.5 rounded border border-transparent focus:border-slate-700"
                />
                <div className="flex items-center gap-1.5 text-[11px] text-slate-400">
                  <span>Target offset:</span>
                  <input
                    type="number"
                    value={m.targetDayOffset ?? 30}
                    onChange={(e) => handleMilestoneChange(idx, 'targetDayOffset', parseInt(e.target.value, 10) || 0)}
                    className="w-12 bg-slate-900 border border-slate-800 rounded px-1.5 py-0.5 text-center text-slate-200 focus:outline-none"
                  />
                  <span>days</span>
                </div>
              </div>
              <button
                type="button"
                onClick={() => handleDeleteMilestone(idx)}
                className="p-1 text-slate-500 hover:text-red-400 rounded hover:bg-red-500/10"
                title="Remove Milestone"
              >
                <Trash2 className="w-3.5 h-3.5" />
              </button>
            </div>
          ))}
        </div>
      </div>

      {/* Suggested Dependencies */}
      <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
            <GitBranch className="w-4 h-4 text-cyan-400" />
            <span>Suggested Task Dependencies ({plan.dependencies?.length || 0})</span>
          </h3>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          {(plan.dependencies || []).map((dep, idx) => (
            <div
              key={idx}
              className="p-2.5 bg-slate-950/70 border border-slate-800 rounded-lg flex items-center justify-between gap-2 text-xs"
            >
              <div className="flex items-center gap-2 font-mono text-[11px]">
                <span className="px-1.5 py-0.5 rounded bg-slate-800 text-slate-300 font-semibold border border-slate-700">
                  {dep.sourceTempId}
                </span>
                <span className="text-slate-500 font-sans text-[10px]">
                  {dep.type === 'BLOCKS' ? 'blocks' : 'relates to'} &rarr;
                </span>
                <span className="px-1.5 py-0.5 rounded bg-slate-800 text-slate-300 font-semibold border border-slate-700">
                  {dep.targetTempId}
                </span>
              </div>
              <button
                type="button"
                onClick={() => handleDeleteDependency(idx)}
                className="p-1 text-slate-500 hover:text-red-400 rounded hover:bg-red-500/10"
                title="Remove Dependency"
              >
                <Trash2 className="w-3.5 h-3.5" />
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
