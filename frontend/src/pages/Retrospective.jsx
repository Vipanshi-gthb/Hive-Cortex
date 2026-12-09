import React, { useState, useEffect, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getProject, getSprints } from '../api/projects'
import { generateRetrospective, listPastRetrospectives } from '../api/retrospective'
import LoadingState from '../components/LoadingState'
import EmptyState from '../components/EmptyState'
import ErrorState from '../components/ErrorState'
import {
  ArrowLeft,
  Sparkles,
  CheckCircle2,
  AlertTriangle,
  GitBranch,
  Users,
  Layers,
  Lightbulb,
  Zap,
  History,
  AlertCircle,
  FileSpreadsheet,
} from 'lucide-react'

function ReportSection({ title, items = [], icon: Icon, accent = 'text-indigo-400', border = 'border-slate-800' }) {
  return (
    <div className={`bg-slate-900/70 border ${border} rounded-2xl p-5 space-y-3`}>
      <h3 className={`text-sm font-bold flex items-center gap-2 ${accent}`}>
        <Icon className="w-4 h-4 shrink-0" />
        <span>{title}</span>
      </h3>
      {items && items.length > 0 ? (
        <ul className="space-y-2 text-xs text-slate-300">
          {items.map((item, idx) => (
            <li key={idx} className="flex items-start gap-2 leading-relaxed">
              <span className="mt-1.5 w-1.5 h-1.5 rounded-full bg-slate-500 shrink-0" />
              <span>{item}</span>
            </li>
          ))}
        </ul>
      ) : (
        <p className="text-xs text-slate-500 italic">No items recorded for this section.</p>
      )}
    </div>
  )
}

export default function Retrospective() {
  const { id: projectId } = useParams()

  const [project, setProject] = useState(null)
  const [sprints, setSprints] = useState([])
  const [selectedSprintId, setSelectedSprintId] = useState('')
  const [report, setReport] = useState(null)
  const [history, setHistory] = useState([])

  const [loading, setLoading] = useState(true)
  const [generating, setGenerating] = useState(false)
  const [error, setError] = useState(null)
  const [genError, setGenError] = useState(null)

  const loadWorkspace = useCallback(async () => {
    if (!projectId) return
    try {
      setLoading(true)
      setError(null)
      const [proj, sprintList, pastReports] = await Promise.all([
        getProject(projectId),
        getSprints(projectId),
        listPastRetrospectives(projectId).catch(() => []),
      ])
      setProject(proj)
      setSprints(Array.isArray(sprintList) ? sprintList : [])
      const histList = Array.isArray(pastReports) ? pastReports : []
      setHistory(histList)
      if (histList.length > 0) {
        setReport(histList[0])
      }
    } catch (err) {
      setError(err.message || 'Failed to load retrospective workspace.')
    } finally {
      setLoading(false)
    }
  }, [projectId])

  useEffect(() => {
    loadWorkspace()
  }, [loadWorkspace])

  const handleGenerate = async () => {
    setGenError(null)
    setGenerating(true)
    try {
      const generated = await generateRetrospective(projectId, selectedSprintId || null)
      setReport(generated)
      if (generated.id) {
        setHistory((prev) => [generated, ...prev.filter((r) => r.id !== generated.id)])
      }
    } catch (err) {
      setGenError(err.message || 'Failed to generate retrospective report.')
    } finally {
      setGenerating(false)
    }
  }

  if (loading) {
    return <LoadingState message="Loading Retrospective workspace..." />
  }

  if (error) {
    return (
      <ErrorState
        title="Unable to Load Retrospectives"
        message={error}
        onRetry={loadWorkspace}
        backTo={`/projects/${projectId}`}
        backLabel="Back to Project"
      />
    )
  }

  const evidence = report?.evidenceSummary

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      {/* Header & Controls */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <Link
          to={`/projects/${projectId}`}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 uppercase tracking-wider"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to {project?.name || 'Project'}
        </Link>

        <div className="flex flex-wrap items-center gap-2.5">
          <select
            value={selectedSprintId}
            onChange={(e) => setSelectedSprintId(e.target.value)}
            aria-label="Select Retrospective Window"
            className="bg-slate-900 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
          >
            <option value="">Project-Wide Window</option>
            {sprints.map((s) => (
              <option key={s.id} value={s.id}>
                Sprint: {s.name} ({s.status})
              </option>
            ))}
          </select>

          <button
            type="button"
            disabled={generating}
            onClick={handleGenerate}
            className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
          >
            <Sparkles className="w-3.5 h-3.5" />
            {generating ? 'Generating Report...' : 'Generate Retrospective'}
          </button>
        </div>
      </div>

      {genError && (
        <div className="p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs flex items-center gap-2">
          <AlertCircle className="w-4 h-4 shrink-0" />
          <span>{genError}</span>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Main Report Area */}
        <div className="lg:col-span-9 space-y-5">
          {!report ? (
            <div className="bg-slate-900/60 border border-dashed border-slate-800 rounded-2xl p-12 text-center space-y-2 text-slate-400">
              <FileSpreadsheet className="w-10 h-10 text-slate-600 mx-auto" />
              <h2 className="text-sm font-bold text-slate-200">No Retrospective Report Selected</h2>
              <p className="text-xs text-slate-500 max-w-md mx-auto">
                Choose a sprint or project-wide window above and click &ldquo;Generate Retrospective&rdquo; to compile an evidence-grounded report.
              </p>
            </div>
          ) : !report.sufficientData ? (
            <div className="bg-amber-500/10 border border-amber-500/30 rounded-2xl p-6 space-y-2">
              <div className="flex items-center gap-2 text-amber-300 font-bold text-sm">
                <AlertTriangle className="w-4 h-4" />
                <span>Insufficient Data ({report.scopeLabel})</span>
              </div>
              <p className="text-xs text-amber-100/90 leading-relaxed">
                {report.executiveSummary}
              </p>
            </div>
          ) : (
            <>
              {/* Executive Summary Banner */}
              <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-6 space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <h1 className="text-lg font-extrabold text-white">{report.scopeLabel}</h1>
                    <p className="text-[11px] text-slate-400">
                      Generated {report.generatedAt ? new Date(report.generatedAt).toLocaleString() : 'just now'}
                    </p>
                  </div>
                  <span className="px-2.5 py-1 rounded-full text-[10px] font-mono bg-indigo-500/15 text-indigo-300 border border-indigo-500/30">
                    {report.aiAvailable ? 'Gemini Grounded Synthesis' : 'Deterministic Evidence Fallback'}
                  </span>
                </div>

                <p className="text-xs text-slate-200 leading-relaxed bg-slate-950/70 p-4 rounded-xl border border-slate-800">
                  {report.executiveSummary}
                </p>

                {evidence && (
                  <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-2.5 pt-1 text-xs font-mono">
                    <div className="p-2.5 rounded-xl bg-slate-950 border border-slate-800">
                      <span className="text-[10px] text-slate-500 block">Tasks</span>
                      <span className="font-bold text-white">{evidence.totalTasks}</span>
                    </div>
                    <div className="p-2.5 rounded-xl bg-slate-950 border border-slate-800">
                      <span className="text-[10px] text-slate-500 block">Completed</span>
                      <span className="font-bold text-emerald-400">{evidence.completedTasks}</span>
                    </div>
                    <div className="p-2.5 rounded-xl bg-slate-950 border border-slate-800">
                      <span className="text-[10px] text-slate-500 block">Delayed</span>
                      <span className="font-bold text-rose-400">{evidence.delayedTasks}</span>
                    </div>
                    <div className="p-2.5 rounded-xl bg-slate-950 border border-slate-800">
                      <span className="text-[10px] text-slate-500 block">Blocked</span>
                      <span className="font-bold text-amber-400">{evidence.blockedTasks}</span>
                    </div>
                    <div className="p-2.5 rounded-xl bg-slate-950 border border-slate-800">
                      <span className="text-[10px] text-slate-500 block">Overloaded</span>
                      <span className="font-bold text-purple-400">{evidence.overloadedMembersCount}</span>
                    </div>
                    <div className="p-2.5 rounded-xl bg-slate-950 border border-slate-800">
                      <span className="text-[10px] text-slate-500 block">Health</span>
                      <span className="font-bold text-indigo-400">{evidence.healthScore}/100</span>
                    </div>
                  </div>
                )}
              </div>

              {/* Structured Report Grid */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <ReportSection
                  title="What Went Well"
                  items={report.wentWell}
                  icon={CheckCircle2}
                  accent="text-emerald-400"
                  border="border-emerald-500/20"
                />
                <ReportSection
                  title="What Went Wrong"
                  items={report.wentWrong}
                  icon={AlertTriangle}
                  accent="text-rose-400"
                  border="border-rose-500/20"
                />
                <ReportSection
                  title="Bottlenecks & Dependencies"
                  items={report.bottlenecks}
                  icon={GitBranch}
                  accent="text-amber-400"
                />
                <ReportSection
                  title="Root Causes"
                  items={report.rootCauses}
                  icon={AlertCircle}
                  accent="text-orange-400"
                />
                <ReportSection
                  title="Workload Issues"
                  items={report.workloadIssues}
                  icon={Users}
                  accent="text-purple-400"
                />
                <ReportSection
                  title="Scope & Baseline Issues"
                  items={report.scopeIssues}
                  icon={Layers}
                  accent="text-sky-400"
                />
                <ReportSection
                  title="Lessons Learned"
                  items={report.lessonsLearned}
                  icon={Lightbulb}
                  accent="text-yellow-400"
                />
                <ReportSection
                  title="Recommendations"
                  items={report.recommendations}
                  icon={Zap}
                  accent="text-indigo-400"
                  border="border-indigo-500/20"
                />
              </div>
            </>
          )}
        </div>

        {/* Report History Sidebar */}
        <div className="lg:col-span-3 bg-slate-900/70 border border-slate-800 rounded-2xl p-5 space-y-3">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400 flex items-center gap-1.5">
            <History className="w-3.5 h-3.5 text-indigo-400" /> Report History ({history.length})
          </h3>
          {history.length === 0 ? (
            <p className="text-xs text-slate-500 py-4 text-center border border-dashed border-slate-800 rounded-xl">
              No past reports yet.
            </p>
          ) : (
            <div className="space-y-2 max-h-96 overflow-y-auto pr-1">
              {history.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setReport(item)}
                  className={`w-full text-left p-3 rounded-xl border transition-colors cursor-pointer ${
                    report?.id === item.id
                      ? 'bg-indigo-950/40 border-indigo-500/60'
                      : 'bg-slate-950/70 border-slate-800 hover:border-slate-700'
                  }`}
                >
                  <p className="text-xs font-semibold text-slate-200 truncate">{item.scopeLabel}</p>
                  <p className="text-[10px] text-slate-500 mt-1">
                    {item.generatedAt ? new Date(item.generatedAt).toLocaleString() : 'Saved'}
                  </p>
                </button>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
