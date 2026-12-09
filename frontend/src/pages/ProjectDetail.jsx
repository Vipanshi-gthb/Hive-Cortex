import React, { useState, useEffect } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import {
  getProject,
  deleteProject,
  getEpics,
  createEpic,
  updateEpic,
  deleteEpic,
  getSprints,
  createSprint,
  updateSprint,
  deleteSprint,
  getMilestones,
  createMilestone,
  updateMilestone,
  deleteMilestone,
  getProjectMembers,
  addProjectMember,
  removeProjectMember
} from '../api/projects'
import { getTasks, createTask, updateTask, deleteTask } from '../api/tasks'
import { useAuth } from '../context/AuthContext'
import TaskDetailPanel from '../components/TaskDetailPanel'
import TaskFilterBar from '../components/TaskFilterBar'
import KanbanBoard from '../components/KanbanBoard'
import RootCauseModal from '../components/RootCauseModal'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import {
  FolderKanban,
  CheckSquare,
  FolderTree,
  Target,
  Flag,
  Users,
  Plus,
  Trash2,
  Calendar,
  AlertCircle,
  Clock,
  ArrowLeft,
  Edit2,
  Kanban,
  List,
  ShieldAlert,
  Activity,
  Network,
  Brain,
  MessageSquareText,
  SlidersHorizontal,
  FileSpreadsheet
} from 'lucide-react'

const TABS = [
  { id: 'tasks', label: 'Tasks', icon: CheckSquare },
  { id: 'epics', label: 'Epics', icon: FolderTree },
  { id: 'sprints', label: 'Sprints', icon: Target },
  { id: 'milestones', label: 'Milestones', icon: Flag },
  { id: 'members', label: 'Team Members', icon: Users },
]

export default function ProjectDetail() {
  const { id: projectId } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const isPm = user?.role === 'PROJECT_MANAGER'

  const [project, setProject] = useState(null)
  const [activeTab, setActiveTab] = useState('tasks')
  const [rootCauseMilestoneId, setRootCauseMilestoneId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  // Sub-entity states
  const [tasks, setTasks] = useState([])
  const [epics, setEpics] = useState([])
  const [sprints, setSprints] = useState([])
  const [milestones, setMilestones] = useState([])
  const [members, setMembers] = useState([])

  // Task filter state
  const [taskFilters, setTaskFilters] = useState({
    q: '',
    status: '',
    priority: '',
    assigneeId: '',
    epicId: '',
    sprintId: '',
    milestoneId: '',
  })

  // Task view mode: 'list' | 'kanban'
  const [taskViewMode, setTaskViewMode] = useState('kanban')

  // Selected task for drawer
  const [selectedTask, setSelectedTask] = useState(null)

  // Modals state
  const [modalType, setModalType] = useState(null) // 'task' | 'epic' | 'sprint' | 'milestone' | 'member'
  const [editingItem, setEditingItem] = useState(null)
  const [modalForm, setModalForm] = useState({})
  const [submitting, setSubmitting] = useState(false)
  const [modalError, setModalError] = useState(null)

  // Initial load
  const loadProjectData = async () => {
    try {
      setLoading(true)
      setError(null)
      const proj = await getProject(projectId)
      setProject(proj)

      const [tList, eList, sList, mList, memList] = await Promise.all([
        getTasks(projectId, taskFilters),
        getEpics(projectId),
        getSprints(projectId),
        getMilestones(projectId),
        getProjectMembers(projectId),
      ])

      setTasks(tList || [])
      setEpics(eList || [])
      setSprints(sList || [])
      setMilestones(mList || [])
      setMembers(memList || [])
    } catch (err) {
      setError(err.message || 'Failed to load project details.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (projectId) {
      loadProjectData()
    }
  }, [projectId])

  // Filter tasks when filters change
  const refreshTasks = async () => {
    try {
      const tList = await getTasks(projectId, taskFilters)
      setTasks(tList || [])
    } catch (err) {
      console.error(err)
    }
  }

  useEffect(() => {
    if (projectId && !loading) {
      refreshTasks()
    }
  }, [taskFilters])

  // Handle Kanban task drag or quick status change (Optimistic with Rollback)
  const handleOptimisticTaskUpdate = async (updatedTask, previousTask) => {
    // 1. Optimistic local update
    setTasks((prev) => prev.map((t) => (t.id === updatedTask.id ? updatedTask : t)))
    if (selectedTask?.id === updatedTask.id) {
      setSelectedTask(updatedTask)
    }

    try {
      // 2. Network call to backend PUT /api/v1/tasks/{id}
      const savedTask = await updateTask(updatedTask.id, {
        title: updatedTask.title,
        description: updatedTask.description,
        status: updatedTask.status,
        priority: updatedTask.priority,
        epicId: updatedTask.epicId || null,
        sprintId: updatedTask.sprintId || null,
        milestoneId: updatedTask.milestoneId || null,
        assigneeId: updatedTask.assigneeId || null,
        estimateHours: updatedTask.estimateHours,
        dueDate: updatedTask.dueDate,
      })

      // Sync backend normalized response
      setTasks((prev) => prev.map((t) => (t.id === savedTask.id ? savedTask : t)))
      if (selectedTask?.id === savedTask.id) {
        setSelectedTask(savedTask)
      }
    } catch (err) {
      // 3. Rollback on failure
      setTasks((prev) => prev.map((t) => (t.id === previousTask.id ? previousTask : t)))
      if (selectedTask?.id === previousTask.id) {
        setSelectedTask(previousTask)
      }
      throw err // Let KanbanBoard show notification toast
    }
  }

  // Delete project
  const handleDeleteProject = async () => {
    if (!window.confirm(`Are you sure you want to delete project "${project.name}"? This will delete all epics, tasks, sprints, and comments.`)) return
    try {
      await deleteProject(projectId)
      navigate('/projects')
    } catch (err) {
      alert(err.message || 'Failed to delete project.')
    }
  }

  // Generic Modal open helpers
  const openCreateModal = (type) => {
    setModalType(type)
    setEditingItem(null)
    setModalError(null)

    if (type === 'task') {
      setModalForm({
        title: '',
        description: '',
        status: 'TODO',
        priority: 'MEDIUM',
        epicId: '',
        sprintId: '',
        milestoneId: '',
        assigneeId: '',
        estimateHours: '',
        dueDate: '',
      })
    } else if (type === 'epic') {
      setModalForm({ title: '', description: '', status: 'PLANNING' })
    } else if (type === 'sprint') {
      setModalForm({ name: '', startDate: '', endDate: '', status: 'PLANNED' })
    } else if (type === 'milestone') {
      setModalForm({ title: '', targetDate: '', status: 'PENDING' })
    } else if (type === 'member') {
      setModalForm({ userId: '', projectRole: 'Developer' })
    }
  }

  const openEditModal = (type, item) => {
    setModalType(type)
    setEditingItem(item)
    setModalError(null)

    if (type === 'task') {
      setModalForm({
        title: item.title,
        description: item.description || '',
        status: item.status,
        priority: item.priority,
        epicId: item.epicId || '',
        sprintId: item.sprintId || '',
        milestoneId: item.milestoneId || '',
        assigneeId: item.assigneeId || '',
        estimateHours: item.estimateHours != null ? item.estimateHours : '',
        dueDate: item.dueDate || '',
      })
    } else if (type === 'epic') {
      setModalForm({
        title: item.title,
        description: item.description || '',
        status: item.status,
      })
    } else if (type === 'sprint') {
      setModalForm({
        name: item.name,
        startDate: item.startDate || '',
        endDate: item.endDate || '',
        status: item.status,
      })
    } else if (type === 'milestone') {
      setModalForm({
        title: item.title,
        targetDate: item.targetDate || '',
        status: item.status,
      })
    }
  }

  const handleModalSubmit = async (e) => {
    e.preventDefault()
    setSubmitting(true)
    setModalError(null)

    try {
      if (modalType === 'task') {
        const payload = {
          title: modalForm.title.trim(),
          description: modalForm.description?.trim() || null,
          status: modalForm.status,
          priority: modalForm.priority,
          epicId: modalForm.epicId || null,
          sprintId: modalForm.sprintId || null,
          milestoneId: modalForm.milestoneId || null,
          assigneeId: modalForm.assigneeId || null,
          estimateHours: modalForm.estimateHours ? parseFloat(modalForm.estimateHours) : null,
          dueDate: modalForm.dueDate || null,
        }

        if (editingItem) {
          const updated = await updateTask(editingItem.id, payload)
          setTasks((prev) => prev.map((t) => (t.id === updated.id ? updated : t)))
          if (selectedTask?.id === updated.id) setSelectedTask(updated)
        } else {
          const created = await createTask(projectId, payload)
          setTasks((prev) => [created, ...prev])
        }
      } else if (modalType === 'epic') {
        if (editingItem) {
          const updated = await updateEpic(editingItem.id, modalForm)
          setEpics((prev) => prev.map((e) => (e.id === updated.id ? updated : e)))
        } else {
          const created = await createEpic(projectId, modalForm)
          setEpics((prev) => [...prev, created])
        }
      } else if (modalType === 'sprint') {
        if (editingItem) {
          const updated = await updateSprint(editingItem.id, modalForm)
          setSprints((prev) => prev.map((s) => (s.id === updated.id ? updated : s)))
        } else {
          const created = await createSprint(projectId, modalForm)
          setSprints((prev) => [...prev, created])
        }
      } else if (modalType === 'milestone') {
        if (editingItem) {
          const updated = await updateMilestone(editingItem.id, modalForm)
          setMilestones((prev) => prev.map((m) => (m.id === updated.id ? updated : m)))
        } else {
          const created = await createMilestone(projectId, modalForm)
          setMilestones((prev) => [...prev, created])
        }
      } else if (modalType === 'member') {
        const added = await addProjectMember(projectId, modalForm)
        setMembers((prev) => [...prev, added])
      }

      setModalType(null)
    } catch (err) {
      setModalError(err.message || 'Operation failed.')
    } finally {
      setSubmitting(false)
    }
  }

  // Deletion helpers
  const handleDeleteTask = async (taskId) => {
    if (!window.confirm('Delete this task?')) return
    try {
      await deleteTask(taskId)
      setTasks((prev) => prev.filter((t) => t.id !== taskId))
      if (selectedTask?.id === taskId) setSelectedTask(null)
    } catch (err) {
      alert(err.message || 'Failed to delete task.')
    }
  }

  const handleDeleteEpic = async (epicId) => {
    if (!window.confirm('Delete this epic?')) return
    try {
      await deleteEpic(epicId)
      setEpics((prev) => prev.filter((e) => e.id !== epicId))
      refreshTasks()
    } catch (err) {
      alert(err.message || 'Failed to delete epic.')
    }
  }

  const handleDeleteSprint = async (sprintId) => {
    if (!window.confirm('Delete this sprint?')) return
    try {
      await deleteSprint(sprintId)
      setSprints((prev) => prev.filter((s) => s.id !== sprintId))
      refreshTasks()
    } catch (err) {
      alert(err.message || 'Failed to delete sprint.')
    }
  }

  const handleDeleteMilestone = async (milestoneId) => {
    if (!window.confirm('Delete this milestone?')) return
    try {
      await deleteMilestone(milestoneId)
      setMilestones((prev) => prev.filter((m) => m.id !== milestoneId))
      refreshTasks()
    } catch (err) {
      alert(err.message || 'Failed to delete milestone.')
    }
  }

  const handleRemoveMember = async (memberId) => {
    if (!window.confirm('Remove this member from the project?')) return
    try {
      await removeProjectMember(projectId, memberId)
      setMembers((prev) => prev.filter((m) => m.id !== memberId))
    } catch (err) {
      alert(err.message || 'Failed to remove member.')
    }
  }

  if (loading) {
    return <LoadingState message="Loading project workspace..." />
  }

  if (error || !project) {
    return (
      <ErrorState
        title="Project Not Found or Access Denied"
        message={error || 'Unable to retrieve project.'}
        onRetry={loadProjectData}
        backTo="/projects"
        backLabel="Back to Projects"
      />
    )
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      {/* Top breadcrumb & Actions */}
      <div className="flex items-center justify-between gap-4 mb-6">
        <Link
          to="/projects"
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 transition-colors uppercase tracking-wider"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> All Projects
        </Link>

        {isPm && (
          <button
            onClick={handleDeleteProject}
            className="text-xs text-rose-400 hover:text-rose-300 hover:bg-rose-950/30 px-3 py-1.5 rounded-lg border border-rose-500/20 transition-colors flex items-center gap-1.5"
          >
            <Trash2 className="w-3.5 h-3.5" /> Delete Project
          </button>
        )}
      </div>

      {/* Project Banner Card */}
      <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-6 sm:p-8 mb-8 backdrop-blur-xs">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div>
            <div className="flex items-center gap-3 mb-2">
              <span className="px-3 py-0.5 rounded-full text-xs font-semibold border bg-emerald-500/15 text-emerald-300 border-emerald-500/30">
                {project.status}
              </span>
              {(project.startDate || project.targetEndDate) && (
                <span className="text-xs text-slate-400 flex items-center gap-1.5">
                  <Calendar className="w-3.5 h-3.5 text-slate-500" />
                  {project.startDate || '—'} &rarr; {project.targetEndDate || '—'}
                </span>
              )}
            </div>

            <h1 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight">
              {project.name}
            </h1>
            <p className="mt-2 text-slate-300 text-sm max-w-3xl leading-relaxed">
              {project.description || 'No description provided.'}
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2.5">
            <Link
              to={`/projects/${projectId}/dashboard`}
              className="bg-indigo-600/20 hover:bg-indigo-600/30 text-indigo-300 border border-indigo-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <Activity className="w-4 h-4 text-indigo-400" /> Dashboard & Health
            </Link>

            <Link
              to={`/projects/${projectId}/graph`}
              className="bg-emerald-600/20 hover:bg-emerald-600/30 text-emerald-300 border border-emerald-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <Network className="w-4 h-4 text-emerald-400" /> Dependency Graph
            </Link>

            <Link
              to={`/projects/${projectId}/risk-radar`}
              className="bg-purple-600/20 hover:bg-purple-600/30 text-purple-300 border border-purple-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <ShieldAlert className="w-4 h-4 text-purple-400" /> Risk Radar
            </Link>

            <Link
              to={`/projects/${projectId}/brain`}
              className="bg-sky-600/20 hover:bg-sky-600/30 text-sky-300 border border-sky-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <Brain className="w-4 h-4 text-sky-400" /> Project Brain
            </Link>

            <Link
              to={`/projects/${projectId}/meetings`}
              className="bg-amber-600/20 hover:bg-amber-600/30 text-amber-300 border border-amber-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <MessageSquareText className="w-4 h-4 text-amber-400" /> Meetings
            </Link>

            <Link
              to={`/projects/${projectId}/simulate`}
              className="bg-cyan-600/20 hover:bg-cyan-600/30 text-cyan-300 border border-cyan-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <SlidersHorizontal className="w-4 h-4 text-cyan-400" /> What-If
            </Link>

            <Link
              to={`/projects/${projectId}/retrospective`}
              className="bg-fuchsia-600/20 hover:bg-fuchsia-600/30 text-fuchsia-300 border border-fuchsia-500/30 px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
            >
              <FileSpreadsheet className="w-4 h-4 text-fuchsia-400" /> Retrospective
            </Link>

            {isPm && (
              <>
                <button
                  onClick={() => openCreateModal('task')}
                  className="bg-indigo-600 hover:bg-indigo-500 text-white px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 shadow-md shadow-indigo-600/20 transition-colors cursor-pointer"
                >
                  <Plus className="w-4 h-4" /> New Task
                </button>
                <button
                  onClick={() => openCreateModal('epic')}
                  className="bg-slate-800 hover:bg-slate-700 text-slate-200 px-3 py-2 rounded-xl text-xs font-medium border border-slate-700 transition-colors cursor-pointer flex items-center gap-1.5"
                >
                  <Plus className="w-3.5 h-3.5" /> Add Epic
                </button>
                <button
                  onClick={() => openCreateModal('sprint')}
                  className="bg-slate-800 hover:bg-slate-700 text-slate-200 px-3 py-2 rounded-xl text-xs font-medium border border-slate-700 transition-colors cursor-pointer flex items-center gap-1.5"
                >
                  <Plus className="w-3.5 h-3.5" /> Add Sprint
                </button>
              </>
            )}
          </div>
        </div>

        {/* Tab navigation */}
        <div className="mt-8 border-t border-slate-800 pt-4 flex gap-2 overflow-x-auto">
          {TABS.map((tab) => {
            const Icon = tab.icon
            const count =
              tab.id === 'tasks'
                ? tasks.length
                : tab.id === 'epics'
                ? epics.length
                : tab.id === 'sprints'
                ? sprints.length
                : tab.id === 'milestones'
                ? milestones.length
                : members.length

            const isActive = activeTab === tab.id
            return (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`px-4 py-2 rounded-xl text-xs font-semibold flex items-center gap-2 transition-colors cursor-pointer whitespace-nowrap ${
                  isActive
                    ? 'bg-indigo-600 text-white shadow-sm'
                    : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/60'
                }`}
              >
                <Icon className="w-4 h-4" />
                <span>{tab.label}</span>
                <span
                  className={`px-1.5 py-0.5 rounded-full text-[10px] ${
                    isActive ? 'bg-indigo-700 text-indigo-100' : 'bg-slate-800 text-slate-400'
                  }`}
                >
                  {count}
                </span>
              </button>
            )
          })}
        </div>
      </div>

      {/* Tab Panels */}

      {/* 1. TASKS TAB */}
      {activeTab === 'tasks' && (
        <div>
          {/* Header toolbar with search/filters & View Toggle */}
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-4">
            <div className="flex items-center gap-2">
              {/* View Toggle */}
              <div className="bg-slate-900 border border-slate-800 rounded-lg p-0.5 flex items-center">
                <button
                  type="button"
                  onClick={() => setTaskViewMode('kanban')}
                  className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md text-xs font-semibold transition-colors ${
                    taskViewMode === 'kanban'
                      ? 'bg-indigo-600 text-white shadow'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  <Kanban className="w-3.5 h-3.5" /> Kanban
                </button>
                <button
                  type="button"
                  onClick={() => setTaskViewMode('list')}
                  className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md text-xs font-semibold transition-colors ${
                    taskViewMode === 'list'
                      ? 'bg-indigo-600 text-white shadow'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  <List className="w-3.5 h-3.5" /> List
                </button>
                <Link
                  to={`/projects/${projectId}/graph`}
                  className="flex items-center gap-1.5 px-3 py-1.5 rounded-md text-xs font-semibold text-slate-400 hover:text-emerald-400 transition-colors"
                  title="Interactive Dependency Graph"
                >
                  <Network className="w-3.5 h-3.5" /> Graph
                </Link>
              </div>
            </div>

            {isPm && (
              <button
                onClick={() => openCreateModal('task')}
                className="bg-indigo-600 hover:bg-indigo-500 text-white px-3.5 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition-colors self-start sm:self-auto"
              >
                <Plus className="w-3.5 h-3.5" /> Add Task
              </button>
            )}
          </div>

          {/* Task filters */}
          <TaskFilterBar
            filters={taskFilters}
            onChange={(newFilters) => setTaskFilters(newFilters)}
            onReset={() =>
              setTaskFilters({
                q: '',
                status: '',
                priority: '',
                assigneeId: '',
                epicId: '',
                sprintId: '',
                milestoneId: '',
              })
            }
            epics={epics}
            sprints={sprints}
            milestones={milestones}
            members={members}
          />

          {/* Views */}
          {taskViewMode === 'kanban' ? (
            <KanbanBoard
              tasks={tasks}
              onTaskClick={(task) => setSelectedTask(task)}
              onTaskUpdate={handleOptimisticTaskUpdate}
              onCreateTask={(initialStatus) => {
                openCreateModal('task')
                setModalForm((prev) => ({ ...prev, status: initialStatus }))
              }}
              canCreate={isPm}
            />
          ) : tasks.length === 0 ? (
            <div className="text-center py-12 bg-slate-900/30 border border-slate-800/60 rounded-2xl">
              <CheckSquare className="w-10 h-10 text-slate-600 mx-auto mb-2" />
              <p className="text-slate-400 text-sm font-medium">No tasks found matching your criteria.</p>
              {isPm && (
                <button
                  onClick={() => openCreateModal('task')}
                  className="mt-4 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-xl text-xs font-semibold"
                >
                  Create Task
                </button>
              )}
            </div>
          ) : (
            <div className="space-y-2.5">
              {tasks.map((task) => (
                <div
                  key={task.id}
                  onClick={() => setSelectedTask(task)}
                  className="bg-slate-900/60 hover:bg-slate-900 border border-slate-800 hover:border-indigo-500/40 rounded-xl p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4 cursor-pointer transition-colors"
                >
                  <div className="flex items-start gap-3 flex-1 min-w-0">
                    <div className="mt-1">
                      <span
                        className={`inline-block w-2.5 h-2.5 rounded-full ${
                          task.status === 'DONE'
                            ? 'bg-emerald-400'
                            : task.status === 'IN_PROGRESS'
                            ? 'bg-blue-400'
                            : task.status === 'BLOCKED'
                            ? 'bg-rose-400'
                            : task.status === 'IN_REVIEW'
                            ? 'bg-amber-400'
                            : 'bg-slate-500'
                        }`}
                      />
                    </div>
                    <div className="flex-1 min-w-0">
                      <h4 className="text-sm font-semibold text-white tracking-tight truncate">
                        {task.title}
                      </h4>
                      <div className="flex flex-wrap items-center gap-2 mt-1.5 text-[11px] text-slate-400">
                        {task.epicTitle && (
                          <span className="bg-slate-800 px-2 py-0.5 rounded text-indigo-300 font-medium">
                            {task.epicTitle}
                          </span>
                        )}
                        {task.sprintName && (
                          <span className="bg-slate-800 px-2 py-0.5 rounded text-slate-300">
                            {task.sprintName}
                          </span>
                        )}
                        {task.milestoneTitle && (
                          <span className="bg-slate-800 px-2 py-0.5 rounded text-slate-300">
                            {task.milestoneTitle}
                          </span>
                        )}
                        {task.assigneeName && (
                          <span className="text-slate-400 flex items-center gap-1">
                            &bull; Assigned: {task.assigneeName}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center gap-3 shrink-0 self-end sm:self-center">
                    <span className="text-xs text-slate-400 font-mono">
                      {task.dueDate ? `Due ${task.dueDate}` : ''}
                    </span>
                    <span className="text-xs px-2.5 py-1 rounded-full border border-slate-700 text-slate-300 font-medium">
                      {task.status.replace('_', ' ')}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* 2. EPICS TAB */}
      {activeTab === 'epics' && (
        <div>
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-bold text-white">Project Epics</h3>
            {isPm && (
              <button
                onClick={() => openCreateModal('epic')}
                className="bg-indigo-600 hover:bg-indigo-500 text-white px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5"
              >
                <Plus className="w-3.5 h-3.5" /> Add Epic
              </button>
            )}
          </div>

          {epics.length === 0 ? (
            <div className="text-center py-12 bg-slate-900/30 border border-slate-800/60 rounded-2xl text-slate-400 text-sm">
              No epics created for this project yet.
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {epics.map((epic) => (
                <div
                  key={epic.id}
                  className="bg-slate-900/60 border border-slate-800 rounded-xl p-5 flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-[11px] px-2 py-0.5 rounded-full border bg-slate-800 border-slate-700 text-slate-300 font-semibold">
                        {epic.status}
                      </span>
                      {isPm && (
                        <div className="flex items-center gap-1">
                          <button
                            onClick={() => openEditModal('epic', epic)}
                            className="p-1 text-slate-400 hover:text-white"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => handleDeleteEpic(epic.id)}
                            className="p-1 text-slate-400 hover:text-rose-400"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      )}
                    </div>
                    <h4 className="text-base font-bold text-white">{epic.title}</h4>
                    <p className="mt-1 text-xs text-slate-400 line-clamp-2">
                      {epic.description || 'No description provided.'}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* 3. SPRINTS TAB */}
      {activeTab === 'sprints' && (
        <div>
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-bold text-white">Project Sprints</h3>
            {isPm && (
              <button
                onClick={() => openCreateModal('sprint')}
                className="bg-indigo-600 hover:bg-indigo-500 text-white px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5"
              >
                <Plus className="w-3.5 h-3.5" /> Add Sprint
              </button>
            )}
          </div>

          {sprints.length === 0 ? (
            <div className="text-center py-12 bg-slate-900/30 border border-slate-800/60 rounded-2xl text-slate-400 text-sm">
              No sprints created yet.
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {sprints.map((sprint) => (
                <div
                  key={sprint.id}
                  className="bg-slate-900/60 border border-slate-800 rounded-xl p-5 flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-[11px] px-2 py-0.5 rounded-full border bg-blue-500/15 text-blue-300 border-blue-500/30 font-semibold">
                        {sprint.status}
                      </span>
                      {isPm && (
                        <div className="flex items-center gap-1">
                          <button
                            onClick={() => openEditModal('sprint', sprint)}
                            className="p-1 text-slate-400 hover:text-white"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => handleDeleteSprint(sprint.id)}
                            className="p-1 text-slate-400 hover:text-rose-400"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      )}
                    </div>
                    <h4 className="text-base font-bold text-white">{sprint.name}</h4>
                    <p className="mt-1 text-xs text-slate-400 flex items-center gap-1.5">
                      <Calendar className="w-3.5 h-3.5 text-slate-500" />
                      {sprint.startDate || '—'} &rarr; {sprint.endDate || '—'}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* 4. MILESTONES TAB */}
      {activeTab === 'milestones' && (
        <div>
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-bold text-white">Project Milestones</h3>
            {isPm && (
              <button
                onClick={() => openCreateModal('milestone')}
                className="bg-indigo-600 hover:bg-indigo-500 text-white px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5"
              >
                <Plus className="w-3.5 h-3.5" /> Add Milestone
              </button>
            )}
          </div>

          {milestones.length === 0 ? (
            <div className="text-center py-12 bg-slate-900/30 border border-slate-800/60 rounded-2xl text-slate-400 text-sm">
              No milestones created yet.
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {milestones.map((milestone) => (
                <div
                  key={milestone.id}
                  className="bg-slate-900/60 border border-slate-800 rounded-xl p-5 flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-[11px] px-2 py-0.5 rounded-full border bg-amber-500/15 text-amber-300 border-amber-500/30 font-semibold">
                        {milestone.status}
                      </span>
                      {isPm && (
                        <div className="flex items-center gap-1">
                          <button
                            onClick={() => openEditModal('milestone', milestone)}
                            className="p-1 text-slate-400 hover:text-white"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => handleDeleteMilestone(milestone.id)}
                            className="p-1 text-slate-400 hover:text-rose-400"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      )}
                    </div>
                    <h4 className="text-base font-bold text-white">{milestone.title}</h4>
                    <p className="mt-1 text-xs text-slate-400 flex items-center gap-1.5">
                      <Flag className="w-3.5 h-3.5 text-slate-500" />
                      Target: {milestone.targetDate || 'Unspecified'}
                    </p>
                    <button
                      type="button"
                      onClick={() => setRootCauseMilestoneId(milestone.id)}
                      className="mt-3 inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-indigo-950/40 border border-indigo-500/30 text-indigo-300 hover:text-indigo-200 text-xs font-semibold hover:bg-indigo-900/40 transition-colors"
                    >
                      <ShieldAlert className="w-3.5 h-3.5" />
                      Investigate Root Cause
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* 5. TEAM MEMBERS TAB */}
      {activeTab === 'members' && (
        <div>
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-bold text-white">Project Members</h3>
            {isPm && (
              <button
                onClick={() => openCreateModal('member')}
                className="bg-indigo-600 hover:bg-indigo-500 text-white px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5"
              >
                <Plus className="w-3.5 h-3.5" /> Add Member
              </button>
            )}
          </div>

          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <div className="divide-y divide-slate-800">
              {members.map((member) => (
                <div
                  key={member.id}
                  className="p-4 flex items-center justify-between gap-4 text-sm"
                >
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-slate-800 flex items-center justify-center font-bold text-indigo-400 text-xs">
                      {member.user?.fullName?.charAt(0) || member.user?.email?.charAt(0) || 'U'}
                    </div>
                    <div>
                      <h4 className="font-semibold text-white">
                        {member.user?.fullName || member.user?.email}
                      </h4>
                      <p className="text-xs text-slate-400">{member.user?.email}</p>
                    </div>
                  </div>

                  <div className="flex items-center gap-4">
                    <span className="text-xs px-2.5 py-1 bg-slate-800 text-slate-300 rounded-lg font-medium border border-slate-700">
                      {member.projectRole}
                    </span>
                    {isPm && member.user?.id !== user.id && (
                      <button
                        onClick={() => handleRemoveMember(member.id)}
                        className="text-slate-500 hover:text-rose-400 p-1 transition-colors"
                        title="Remove member"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Slide-over Task Detail Panel */}
      {selectedTask && (
        <TaskDetailPanel
          task={selectedTask}
          onClose={() => setSelectedTask(null)}
          onEdit={(task) => openEditModal('task', task)}
          onDelete={handleDeleteTask}
          isPm={isPm}
        />
      )}

      {/* Entity Creation / Edit Modal */}
      {modalType && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl w-full max-w-lg p-6 shadow-2xl max-h-[90vh] overflow-y-auto">
            <h2 className="text-xl font-bold text-white mb-4 capitalize">
              {editingItem ? `Edit ${modalType}` : `Create New ${modalType}`}
            </h2>

            {modalError && (
              <div className="mb-4 p-3 bg-rose-950/40 border border-rose-500/30 rounded-lg text-rose-300 text-xs flex items-center gap-2">
                <AlertCircle className="w-4 h-4 shrink-0" />
                <span>{modalError}</span>
              </div>
            )}

            <form onSubmit={handleModalSubmit} className="space-y-4 text-sm">
              {modalType === 'task' && (
                <>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Title *</label>
                    <input
                      type="text"
                      required
                      value={modalForm.title || ''}
                      onChange={(e) => setModalForm({ ...modalForm, title: e.target.value })}
                      placeholder="e.g. Design schema migration"
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200 focus:outline-none focus:border-indigo-500"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Description</label>
                    <textarea
                      rows={3}
                      value={modalForm.description || ''}
                      onChange={(e) =>
                        setModalForm({ ...modalForm, description: e.target.value })
                      }
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200 focus:outline-none focus:border-indigo-500 resize-none"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Status</label>
                      <select
                        value={modalForm.status}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, status: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                      >
                        <option value="TODO">To Do</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="BLOCKED">Blocked</option>
                        <option value="IN_REVIEW">In Review</option>
                        <option value="DONE">Done</option>
                      </select>
                    </div>
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Priority</label>
                      <select
                        value={modalForm.priority}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, priority: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                      >
                        <option value="LOW">Low</option>
                        <option value="MEDIUM">Medium</option>
                        <option value="HIGH">High</option>
                        <option value="CRITICAL">Critical</option>
                      </select>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Assignee</label>
                      <select
                        value={modalForm.assigneeId}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, assigneeId: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                      >
                        <option value="">Unassigned</option>
                        {members.map((m) => (
                          <option key={m.user.id} value={m.user.id}>
                            {m.user.fullName || m.user.email}
                          </option>
                        ))}
                      </select>
                    </div>
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Due Date</label>
                      <input
                        type="date"
                        value={modalForm.dueDate}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, dueDate: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                      >
                      </input>
                    </div>
                  </div>
                  <div className="grid grid-cols-3 gap-3">
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Epic</label>
                      <select
                        value={modalForm.epicId}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, epicId: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-2.5 py-2 text-slate-200 text-xs"
                      >
                        <option value="">None</option>
                        {epics.map((e) => (
                          <option key={e.id} value={e.id}>
                            {e.title}
                          </option>
                        ))}
                      </select>
                    </div>
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Sprint</label>
                      <select
                        value={modalForm.sprintId}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, sprintId: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-2.5 py-2 text-slate-200 text-xs"
                      >
                        <option value="">None</option>
                        {sprints.map((s) => (
                          <option key={s.id} value={s.id}>
                            {s.name}
                          </option>
                        ))}
                      </select>
                    </div>
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Milestone</label>
                      <select
                        value={modalForm.milestoneId}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, milestoneId: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-2.5 py-2 text-slate-200 text-xs"
                      >
                        <option value="">None</option>
                        {milestones.map((m) => (
                          <option key={m.id} value={m.id}>
                            {m.title}
                          </option>
                        ))}
                      </select>
                    </div>
                  </div>
                </>
              )}

              {modalType === 'epic' && (
                <>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Title *</label>
                    <input
                      type="text"
                      required
                      value={modalForm.title || ''}
                      onChange={(e) => setModalForm({ ...modalForm, title: e.target.value })}
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Description</label>
                    <textarea
                      rows={3}
                      value={modalForm.description || ''}
                      onChange={(e) =>
                        setModalForm({ ...modalForm, description: e.target.value })
                      }
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200 resize-none"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Status</label>
                    <select
                      value={modalForm.status}
                      onChange={(e) => setModalForm({ ...modalForm, status: e.target.value })}
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                    >
                      <option value="PLANNING">Planning</option>
                      <option value="IN_PROGRESS">In Progress</option>
                      <option value="COMPLETED">Completed</option>
                      <option value="CANCELLED">Cancelled</option>
                    </select>
                  </div>
                </>
              )}

              {modalType === 'sprint' && (
                <>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Sprint Name *</label>
                    <input
                      type="text"
                      required
                      value={modalForm.name || ''}
                      onChange={(e) => setModalForm({ ...modalForm, name: e.target.value })}
                      placeholder="e.g. Sprint 1"
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">Start Date</label>
                      <input
                        type="date"
                        value={modalForm.startDate || ''}
                        onChange={(e) =>
                          setModalForm({ ...modalForm, startDate: e.target.value })
                        }
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                      />
                    </div>
                    <div>
                      <label className="block text-slate-300 font-medium mb-1">End Date</label>
                      <input
                        type="date"
                        value={modalForm.endDate || ''}
                        onChange={(e) => setModalForm({ ...modalForm, endDate: e.target.value })}
                        className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                      />
                    </div>
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Status</label>
                    <select
                      value={modalForm.status}
                      onChange={(e) => setModalForm({ ...modalForm, status: e.target.value })}
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                    >
                      <option value="PLANNED">Planned</option>
                      <option value="ACTIVE">Active</option>
                      <option value="COMPLETED">Completed</option>
                    </select>
                  </div>
                </>
              )}

              {modalType === 'milestone' && (
                <>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Title *</label>
                    <input
                      type="text"
                      required
                      value={modalForm.title || ''}
                      onChange={(e) => setModalForm({ ...modalForm, title: e.target.value })}
                      placeholder="e.g. Beta Release"
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Target Date</label>
                    <input
                      type="date"
                      value={modalForm.targetDate || ''}
                      onChange={(e) =>
                        setModalForm({ ...modalForm, targetDate: e.target.value })
                      }
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Status</label>
                    <select
                      value={modalForm.status}
                      onChange={(e) => setModalForm({ ...modalForm, status: e.target.value })}
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-slate-200"
                    >
                      <option value="PENDING">Pending</option>
                      <option value="AT_RISK">At Risk</option>
                      <option value="DELAYED">Delayed</option>
                      <option value="COMPLETED">Completed</option>
                    </select>
                  </div>
                </>
              )}

              {modalType === 'member' && (
                <>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">User ID *</label>
                    <input
                      type="text"
                      required
                      value={modalForm.userId || ''}
                      onChange={(e) => setModalForm({ ...modalForm, userId: e.target.value })}
                      placeholder="Enter user UUID"
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200"
                    />
                  </div>
                  <div>
                    <label className="block text-slate-300 font-medium mb-1">Project Role</label>
                    <input
                      type="text"
                      value={modalForm.projectRole || ''}
                      onChange={(e) =>
                        setModalForm({ ...modalForm, projectRole: e.target.value })
                      }
                      placeholder="e.g. Lead Architect"
                      className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3.5 py-2 text-slate-200"
                    />
                  </div>
                </>
              )}

              <div className="flex items-center justify-end gap-3 pt-4 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setModalType(null)}
                  className="px-4 py-2 rounded-lg text-slate-400 hover:text-white"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white font-medium px-4 py-2 rounded-lg transition-colors"
                >
                  {submitting ? 'Saving...' : 'Save'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
      {/* Root Cause Analysis Modal */}
      <RootCauseModal
        milestoneId={rootCauseMilestoneId}
        isOpen={Boolean(rootCauseMilestoneId)}
        onClose={() => setRootCauseMilestoneId(null)}
      />
    </div>
  )
}
