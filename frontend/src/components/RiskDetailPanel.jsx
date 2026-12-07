import React from 'react'
import { Link } from 'react-router-dom'
import {
  ShieldAlert,
  Sparkles,
  Zap,
  Calendar,
  Users,
  GitBranch,
  Layers,
  CheckCircle2,
  AlertTriangle,
  ExternalLink,
  Activity,
} from 'lucide-react'
import { SEVERITY_META } from './charts/RiskRadarChart'

const CATEGORY_INFO = {
  SCHEDULE: {
    label: 'Schedule Risk',
    icon: Calendar,
    description: 'Overdue deliverables, upcoming deadline congestion, and delayed milestones.',
  },
  WORKLOAD: {
    label: 'Workload Risk',
    icon: Users,
    description: 'Over-allocated team members and imbalanced active task distribution.',
  },
  DEPENDENCY: {
    label: 'Dependency Risk',
    icon: GitBranch,
    description: 'Blocked work chains waiting on unfinished prerequisite tasks.',
  },
  SCOPE: {
    label: 'Scope Risk',
    icon: Layers,
    description: 'Baseline scope growth, unassigned work, and unestimated tasks.',
  },
  COMPLETION: {
    label: 'Completion Risk',
    icon: CheckCircle2,
    description: 'Overall task and milestone completion velocity against timeline expectations.',
  },
}

function getAffectedItems(category, { dashboardData, workloadData, tasks = [], milestones = [] }) {
  const items = []
  const now = new Date()
  now.setHours(0, 0, 0, 0)

  if (category === 'SCHEDULE') {
    const overdueTasks = dashboardData?.overdueTasks || tasks.filter(
      (t) => t.status !== 'DONE' && t.dueDate && new Date(t.dueDate) < now
    )
    overdueTasks.forEach((t) => {
      items.push({
        id: `task-${t.id}`,
        kind: 'Overdue Task',
        title: t.title,
        detail: `Due ${t.dueDate}${t.assigneeName ? ` • ${t.assigneeName}` : ''}`,
        tone: 'rose',
      })
    })

    const delayedMilestones = milestones.filter(
      (m) =>
        m.status === 'DELAYED' ||
        m.status === 'AT_RISK' ||
        (m.status !== 'COMPLETED' && m.targetDate && new Date(m.targetDate) < now)
    )
    delayedMilestones.forEach((m) => {
      items.push({
        id: `milestone-${m.id}`,
        kind: 'Affected Milestone',
        title: m.title,
        detail: `Target ${m.targetDate || 'N/A'} • ${m.status}`,
        tone: 'amber',
      })
    })
  } else if (category === 'WORKLOAD') {
    const overloaded = (workloadData?.members || []).filter(
      (m) => m.workloadStatus === 'OVERLOADED'
    )
    overloaded.forEach((m) => {
      items.push({
        id: `member-${m.userId}`,
        kind: 'Overloaded Member',
        title: m.fullName || m.email,
        detail: `${m.activeTasksCount} active tasks • ${m.totalEstimatedHours}h estimated`,
        tone: 'rose',
      })
    })
  } else if (category === 'DEPENDENCY') {
    const blockedTasks = tasks.filter((t) => t.status === 'BLOCKED')
    blockedTasks.forEach((t) => {
      items.push({
        id: `blocked-${t.id}`,
        kind: 'Blocked Task',
        title: t.title,
        detail: `${t.priority || 'MEDIUM'} priority${t.assigneeName ? ` • ${t.assigneeName}` : ''}`,
        tone: 'rose',
      })
    })
  } else if (category === 'SCOPE') {
    const ambiguousTasks = tasks.filter(
      (t) => t.status !== 'DONE' && (!t.assigneeId || !t.estimateHours || t.estimateHours <= 0)
    )
    ambiguousTasks.slice(0, 8).forEach((t) => {
      const reasons = []
      if (!t.assigneeId) reasons.push('Unassigned')
      if (!t.estimateHours || t.estimateHours <= 0) reasons.push('No estimate')
      items.push({
        id: `scope-${t.id}`,
        kind: 'Scope Gap',
        title: t.title,
        detail: reasons.join(' & '),
        tone: 'amber',
      })
    })
  } else if (category === 'COMPLETION') {
    const openMilestones = milestones.filter((m) => m.status !== 'COMPLETED')
    openMilestones.slice(0, 6).forEach((m) => {
      items.push({
        id: `comp-m-${m.id}`,
        kind: 'Open Milestone',
        title: m.title,
        detail: `Status: ${m.status}${m.targetDate ? ` • Target ${m.targetDate}` : ''}`,
        tone: m.status === 'DELAYED' ? 'rose' : 'indigo',
      })
    })
  }

  return items
}

export default function RiskDetailPanel({
  risk,
  aiAvailable,
  projectId,
  dashboardData,
  workloadData,
  tasks = [],
  milestones = [],
}) {
  if (!risk) {
    return (
      <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-8 flex flex-col items-center justify-center text-center h-full min-h-[380px] text-slate-400">
        <ShieldAlert className="w-10 h-10 text-slate-600 mb-3" />
        <h3 className="text-sm font-bold text-slate-200">Select a Risk Dimension</h3>
        <p className="text-xs text-slate-500 mt-1 max-w-xs">
          Click any vertex, axis label, or dimension pill on the Risk Radar chart to inspect deterministic telemetry evidence, affected items, and AI recommendations.
        </p>
      </div>
    )
  }

  const severity = risk.severity?.toUpperCase() || 'LOW'
  const meta = SEVERITY_META[severity] || SEVERITY_META.LOW
  const info = CATEGORY_INFO[risk.category] || {
    label: `${risk.category} Risk`,
    icon: ShieldAlert,
    description: '',
  }
  const Icon = info.icon

  const affectedItems = getAffectedItems(risk.category, {
    dashboardData,
    workloadData,
    tasks,
    milestones,
  })

  const evidenceEntries = risk.deterministicEvidence
    ? Object.entries(risk.deterministicEvidence)
    : []
  const citedRefs = new Set(risk.evidenceItemReferences || [])

  return (
    <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-6 space-y-5 shadow-lg">
      {/* Dimension Header */}
      <div className="flex flex-wrap items-start justify-between gap-3 pb-4 border-b border-slate-800">
        <div className="flex items-start gap-3">
          <div className="w-10 h-10 rounded-xl bg-slate-950 border border-slate-800 flex items-center justify-center shrink-0">
            <Icon className={`w-5 h-5 ${meta.text}`} />
          </div>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <h3 className="text-base font-bold text-white">{info.label}</h3>
              <span
                className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold border ${meta.badge}`}
              >
                <span className={`w-1.5 h-1.5 rounded-full ${meta.dot}`} />
                {severity}
              </span>
            </div>
            <p className="text-xs text-slate-400 mt-0.5">{info.description}</p>
          </div>
        </div>

        <div className="text-right font-mono">
          <span className="text-[10px] uppercase tracking-wider text-slate-500 block">
            Health Penalty
          </span>
          <span className="text-sm font-bold text-slate-200">
            -{risk.scoreImpact ?? 0} pts
          </span>
        </div>
      </div>

      {/* AI Explanation */}
      <div className="space-y-1.5">
        <div className="flex items-center justify-between">
          <span className="text-xs font-semibold text-slate-200 flex items-center gap-1.5">
            <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
            AI Evidence-Grounded Explanation
          </span>
          <span className="text-[10px] font-mono text-slate-500">
            {aiAvailable ? 'Gemini Synthesis' : 'Deterministic Fallback'}
          </span>
        </div>
        <p className="text-xs text-slate-300 leading-relaxed bg-slate-950/80 p-3.5 rounded-xl border border-slate-800">
          {risk.explanation}
        </p>
      </div>

      {/* Actionable Recommendation */}
      {risk.recommendation && (
        <div className="space-y-1.5">
          <span className="text-xs font-semibold text-emerald-400 flex items-center gap-1.5">
            <Zap className="w-3.5 h-3.5" />
            Recommended Mitigation
          </span>
          <p className="text-xs text-slate-200 leading-relaxed bg-emerald-950/20 p-3.5 rounded-xl border border-emerald-500/25">
            {risk.recommendation}
          </p>
        </div>
      )}

      {/* Telemetry Evidence Metrics */}
      {evidenceEntries.length > 0 && (
        <div className="space-y-2">
          <span className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
            <Activity className="w-3.5 h-3.5 text-sky-400" />
            Deterministic Telemetry Evidence
          </span>
          <div className="grid grid-cols-2 gap-2.5">
            {evidenceEntries.map(([key, val]) => {
              const isCited = citedRefs.has(key)
              return (
                <div
                  key={key}
                  className={`p-2.5 rounded-xl border text-xs ${
                    isCited
                      ? 'bg-indigo-950/25 border-indigo-500/40'
                      : 'bg-slate-950/80 border-slate-800'
                  }`}
                >
                  <div className="flex items-center justify-between gap-1">
                    <span className="text-slate-400 font-mono text-[10px] truncate" title={key}>
                      {key}
                    </span>
                    {isCited && (
                      <span className="text-[9px] px-1.5 py-0.2 rounded bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 font-mono shrink-0">
                        Cited
                      </span>
                    )}
                  </div>
                  <span className="text-slate-100 font-bold font-mono text-sm mt-0.5 block">
                    {typeof val === 'number' ? val.toLocaleString() : String(val)}
                  </span>
                </div>
              )
            })}
          </div>
        </div>
      )}

      {/* Affected Tasks & Milestones */}
      <div className="space-y-2">
        <div className="flex items-center justify-between">
          <span className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
            <AlertTriangle className="w-3.5 h-3.5 text-amber-400" />
            Affected Tasks & Milestones ({affectedItems.length})
          </span>
          {risk.category === 'DEPENDENCY' && projectId && (
            <Link
              to={`/projects/${projectId}/graph`}
              className="text-[11px] text-emerald-400 hover:text-emerald-300 inline-flex items-center gap-1 font-medium"
            >
              Inspect Graph <ExternalLink className="w-3 h-3" />
            </Link>
          )}
        </div>

        {affectedItems.length === 0 ? (
          <div className="p-3 rounded-xl bg-slate-950/60 border border-dashed border-slate-800 text-xs text-slate-500 text-center">
            No specific affected tasks or milestones flagged in this dimension.
          </div>
        ) : (
          <div className="space-y-2 max-h-56 overflow-y-auto pr-1">
            {affectedItems.map((item) => (
              <div
                key={item.id}
                className="p-2.5 rounded-xl bg-slate-950/80 border border-slate-800/90 flex items-center justify-between gap-3 text-xs"
              >
                <div className="min-w-0">
                  <p className="font-semibold text-slate-200 truncate">{item.title}</p>
                  <p className="text-[11px] text-slate-400 truncate mt-0.5">{item.detail}</p>
                </div>
                <span
                  className={`shrink-0 px-2 py-0.5 rounded text-[10px] font-semibold border ${
                    item.tone === 'rose'
                      ? 'bg-rose-500/15 text-rose-300 border-rose-500/30'
                      : item.tone === 'amber'
                      ? 'bg-amber-500/15 text-amber-300 border-amber-500/30'
                      : 'bg-indigo-500/15 text-indigo-300 border-indigo-500/30'
                  }`}
                >
                  {item.kind}
                </span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
