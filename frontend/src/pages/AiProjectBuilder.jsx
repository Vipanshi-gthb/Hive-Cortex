import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Sparkles, ArrowRight, RotateCcw, Trash2, CheckCircle2, AlertTriangle, Loader2 } from 'lucide-react'
import PlanReviewTree from '../components/PlanReviewTree'
import { generatePlan, approvePlanDraft, discardPlanDraft } from '../api/ai'

export default function AiProjectBuilder() {
  const navigate = useNavigate()

  // State
  const [ideaText, setIdeaText] = useState('')
  const [draft, setDraft] = useState(null)
  const [editablePlan, setEditablePlan] = useState(null)
  const [isGenerating, setIsGenerating] = useState(false)
  const [isActionLoading, setIsActionLoading] = useState(false)
  const [error, setError] = useState(null)
  const [successInfo, setSuccessInfo] = useState(null)

  // Generate Plan Draft
  const handleGenerate = async (e) => {
    if (e) e.preventDefault()
    if (!ideaText.trim() || ideaText.trim().length < 5) {
      setError('Please provide an idea with at least 5 characters.')
      return
    }

    setIsGenerating(true)
    setError(null)
    setSuccessInfo(null)

    try {
      const draftResponse = await generatePlan(ideaText.trim())
      setDraft(draftResponse)
      setEditablePlan(JSON.parse(JSON.stringify(draftResponse.plan)))
    } catch (err) {
      setError(err?.response?.data?.error?.message || err.message || 'Failed to generate plan.')
    } finally {
      setIsGenerating(false)
    }
  }

  // Regenerate
  const handleRegenerate = async () => {
    if (draft && draft.draftId) {
      try {
        await discardPlanDraft(draft.draftId)
      } catch (ignored) {}
    }
    handleGenerate()
  }

  // Approve Draft
  const handleApprove = async () => {
    if (!draft?.draftId) return
    setIsActionLoading(true)
    setError(null)

    try {
      const response = await approvePlanDraft(draft.draftId, editablePlan)
      setSuccessInfo(response)
      // Navigate to created project after short notification
      setTimeout(() => {
        if (response.projectId) {
          navigate(`/projects/${response.projectId}`)
        } else {
          navigate('/projects')
        }
      }, 1500)
    } catch (err) {
      setError(err?.response?.data?.error?.message || err.message || 'Approval failed.')
      setIsActionLoading(false)
    }
  }

  // Discard Draft
  const handleDiscard = async () => {
    if (!draft?.draftId) return
    if (!window.confirm('Are you sure you want to discard this plan draft? Live tables will not be modified.')) {
      return
    }

    setIsActionLoading(true)
    setError(null)

    try {
      await discardPlanDraft(draft.draftId)
      setDraft(null)
      setEditablePlan(null)
    } catch (err) {
      setError(err?.response?.data?.error?.message || err.message || 'Failed to discard draft.')
    } finally {
      setIsActionLoading(false)
    }
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="border-b border-slate-800 pb-5">
        <div className="flex items-center gap-3 mb-2">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-purple-600 to-indigo-600 flex items-center justify-center text-white shadow-md shadow-indigo-500/20">
            <Sparkles className="w-5 h-5" />
          </div>
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-white">AI Project Builder</h1>
            <p className="text-xs text-slate-400">
              Transform rough project concepts into structured epics, tasks, milestones, and dependencies
            </p>
          </div>
        </div>
      </div>

      {/* Global Error Banner */}
      {error && (
        <div className="p-4 rounded-xl border border-red-500/30 bg-red-500/10 flex items-center gap-3 text-red-300 text-sm">
          <AlertTriangle className="w-5 h-5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Success Notification */}
      {successInfo && (
        <div className="p-4 rounded-xl border border-emerald-500/30 bg-emerald-500/10 flex items-center gap-3 text-emerald-300 text-sm">
          <CheckCircle2 className="w-5 h-5 shrink-0" />
          <div>
            <p className="font-semibold">Project Created Successfully!</p>
            <p className="text-xs text-emerald-400/80 mt-0.5">
              Persisted {successInfo.epicsCreated} epics, {successInfo.tasksCreated} tasks, and {successInfo.milestonesCreated} milestones. Redirecting...
            </p>
          </div>
        </div>
      )}

      {/* Step 1: Idea Input Form */}
      {!draft && (
        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 sm:p-8 space-y-5 shadow-lg">
          <div className="space-y-1">
            <h2 className="text-base font-semibold text-slate-100">Describe your project idea</h2>
            <p className="text-xs text-slate-400 leading-relaxed">
              Be as specific or open-ended as you like. The AI will extract requirements, identify potential architectural gaps, and organize deliverables into a reviewable plan.
            </p>
          </div>

          <form onSubmit={handleGenerate} className="space-y-4">
            <textarea
              rows={5}
              value={ideaText}
              onChange={(e) => setIdeaText(e.target.value)}
              placeholder="e.g. Build an enterprise inventory management microservice with Postgres, barcode scanner support, automated restocking alerts, and role-based access for warehouse managers..."
              className="w-full px-4 py-3 bg-slate-950 border border-slate-700/80 rounded-xl text-slate-100 text-sm placeholder:text-slate-500 focus:outline-none focus:border-indigo-500 transition-colors"
              disabled={isGenerating}
            />

            <div className="flex justify-end">
              <button
                type="submit"
                disabled={isGenerating || !ideaText.trim()}
                className="px-5 py-2.5 rounded-xl bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white text-sm font-semibold shadow-md shadow-indigo-500/25 flex items-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed transition-all cursor-pointer"
              >
                {isGenerating ? (
                  <>
                    <Loader2 className="w-4 h-4 animate-spin" />
                    <span>Analyzing & Decomposing...</span>
                  </>
                ) : (
                  <>
                    <Sparkles className="w-4 h-4" />
                    <span>Generate Structured Plan</span>
                    <ArrowRight className="w-4 h-4" />
                  </>
                )}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Step 2: Plan Review, Inline Editing & Decision Workflow */}
      {draft && editablePlan && !successInfo && (
        <div className="space-y-6">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 p-4 rounded-xl bg-slate-900 border border-slate-800">
            <div>
              <span className="text-[11px] font-mono uppercase tracking-wider text-indigo-400 font-semibold">
                Draft Status: {draft.status}
              </span>
              <p className="text-xs text-slate-400 mt-0.5">
                Draft ID: <span className="font-mono text-slate-300">{draft.draftId}</span>
              </p>
            </div>

            <div className="flex items-center gap-2.5">
              <button
                type="button"
                onClick={handleDiscard}
                disabled={isActionLoading}
                className="px-3.5 py-2 rounded-lg bg-slate-800 hover:bg-red-950/40 border border-slate-700 hover:border-red-500/30 text-slate-300 hover:text-red-400 text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
              >
                <Trash2 className="w-3.5 h-3.5" />
                <span>Discard Draft</span>
              </button>

              <button
                type="button"
                onClick={handleRegenerate}
                disabled={isActionLoading}
                className="px-3.5 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 border border-slate-700 text-slate-200 text-xs font-semibold flex items-center gap-1.5 transition-colors cursor-pointer"
              >
                <RotateCcw className="w-3.5 h-3.5" />
                <span>Regenerate</span>
              </button>

              <button
                type="button"
                onClick={handleApprove}
                disabled={isActionLoading}
                className="px-4 py-2 rounded-lg bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white text-xs font-semibold shadow-md shadow-emerald-500/20 flex items-center gap-1.5 disabled:opacity-50 transition-all cursor-pointer"
              >
                {isActionLoading ? (
                  <>
                    <Loader2 className="w-3.5 h-3.5 animate-spin" />
                    <span>Committing to Database...</span>
                  </>
                ) : (
                  <>
                    <CheckCircle2 className="w-3.5 h-3.5" />
                    <span>Approve & Persist Plan</span>
                  </>
                )}
              </button>
            </div>
          </div>

          {/* Editable Tree Component */}
          <PlanReviewTree plan={editablePlan} onPlanChange={setEditablePlan} />
        </div>
      )}
    </div>
  )
}
