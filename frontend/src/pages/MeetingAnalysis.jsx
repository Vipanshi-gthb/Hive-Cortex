import React, { useState, useEffect, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getProject } from '../api/projects'
import {
  analyzeMeetingTranscript,
  listProjectMeetings,
  applyMeetingChanges,
  discardMeetingChanges,
} from '../api/meetings'
import ChangeReviewList from '../components/ChangeReviewList'
import LoadingState from '../components/LoadingState'
import EmptyState from '../components/EmptyState'
import ErrorState from '../components/ErrorState'
import {
  ArrowLeft,
  MessageSquareText,
  Sparkles,
  AlertCircle,
  Clock,
} from 'lucide-react'

export default function MeetingAnalysis() {
  const { id: projectId } = useParams()
  const { role } = useAuth()
  const isPm = role === 'PROJECT_MANAGER'
  const canSubmit = role === 'PROJECT_MANAGER' || role === 'DEVELOPER'

  const [project, setProject] = useState(null)
  const [meetings, setMeetings] = useState([])
  const [activeMeeting, setActiveMeeting] = useState(null)
  const [title, setTitle] = useState('')
  const [transcript, setTranscript] = useState('')
  const [loading, setLoading] = useState(true)
  const [analyzing, setAnalyzing] = useState(false)
  const [applying, setApplying] = useState(false)
  const [error, setError] = useState(null)
  const [submitError, setSubmitError] = useState(null)

  const loadData = useCallback(async () => {
    if (!projectId) return
    try {
      setLoading(true)
      setError(null)
      const [proj, meetingList] = await Promise.all([
        getProject(projectId),
        listProjectMeetings(projectId),
      ])
      setProject(proj)
      const list = Array.isArray(meetingList) ? meetingList : []
      setMeetings(list)
      if (list.length > 0) {
        setActiveMeeting(list[0])
      }
    } catch (err) {
      setError(err.message || 'Failed to load meeting analysis.')
    } finally {
      setLoading(false)
    }
  }, [projectId])

  useEffect(() => {
    loadData()
  }, [loadData])

  const handleAnalyze = async (e) => {
    e.preventDefault()
    if (!transcript.trim()) return
    setSubmitError(null)
    setAnalyzing(true)
    try {
      const created = await analyzeMeetingTranscript(projectId, title.trim(), transcript.trim())
      setMeetings((prev) => [created, ...prev])
      setActiveMeeting(created)
      setTitle('')
      setTranscript('')
    } catch (err) {
      setSubmitError(err.message || 'Failed to analyze meeting transcript.')
    } finally {
      setAnalyzing(false)
    }
  }

  const handleApply = async (changeIds) => {
    if (!activeMeeting) return
    setApplying(true)
    try {
      const updated = await applyMeetingChanges(activeMeeting.id, changeIds)
      setActiveMeeting(updated)
      setMeetings((prev) => prev.map((m) => (m.id === updated.id ? updated : m)))
    } catch (err) {
      alert(err.message || 'Failed to apply changes.')
    } finally {
      setApplying(false)
    }
  }

  const handleDiscard = async (changeIds) => {
    if (!activeMeeting) return
    setApplying(true)
    try {
      const updated = await discardMeetingChanges(activeMeeting.id, changeIds)
      setActiveMeeting(updated)
      setMeetings((prev) => prev.map((m) => (m.id === updated.id ? updated : m)))
    } catch (err) {
      alert(err.message || 'Failed to discard changes.')
    } finally {
      setApplying(false)
    }
  }

  if (loading) {
    return <LoadingState message="Loading Meeting Analysis workspace..." />
  }

  if (error) {
    return (
      <ErrorState
        title="Error Loading Meetings"
        message={error}
        onRetry={loadData}
        backTo={`/projects/${projectId}`}
        backLabel="Back to Project"
      />
    )
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <Link
          to={`/projects/${projectId}`}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 uppercase tracking-wider"
        >
          <ArrowLeft className="w-3.5 h-3.5" /> Back to {project?.name || 'Project'}
        </Link>

        <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-amber-500/15 border border-amber-500/30 text-amber-300 text-xs font-semibold">
          <MessageSquareText className="w-3.5 h-3.5" /> Meeting Change Review
        </span>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Left: Submit Transcript & Meeting History */}
        <div className="lg:col-span-5 space-y-5">
          {canSubmit && (
            <form
              onSubmit={handleAnalyze}
              className="bg-slate-900/70 border border-slate-800 rounded-2xl p-5 space-y-4"
            >
              <div>
                <h2 className="text-sm font-bold text-white flex items-center gap-2">
                  <Sparkles className="w-4 h-4 text-indigo-400" /> Extract Changes from Transcript
                </h2>
                <p className="text-[11px] text-slate-400 mt-0.5">
                  Proposed updates stay staged until a Project Manager explicitly applies them.
                </p>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">
                  Meeting Title (optional)
                </label>
                <input
                  type="text"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="e.g., Sprint 4 Triage & Sync"
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100 placeholder:text-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">
                  Meeting Notes / Transcript
                </label>
                <textarea
                  rows={6}
                  required
                  value={transcript}
                  onChange={(e) => setTranscript(e.target.value)}
                  placeholder='Paste notes, e.g.: "Move Payment API to Sprint 4 and assign it to Rahul. Raise priority to CRITICAL."'
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl p-3 text-xs text-slate-100 placeholder:text-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/40"
                />
              </div>

              {submitError && (
                <div className="p-2.5 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs flex items-center gap-2">
                  <AlertCircle className="w-4 h-4 shrink-0" />
                  <span>{submitError}</span>
                </div>
              )}

              <button
                type="submit"
                disabled={analyzing || !transcript.trim()}
                className="w-full py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
              >
                <Sparkles className="w-3.5 h-3.5" />
                {analyzing ? 'Extracting Structured Changes...' : 'Analyze Transcript'}
              </button>
            </form>
          )}

          {/* Analyzed Meetings History */}
          <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-5 space-y-3">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Analyzed Meetings ({meetings.length})
            </h3>
            {meetings.length === 0 ? (
              <p className="text-xs text-slate-500 py-4 text-center border border-dashed border-slate-800 rounded-xl">
                No meeting transcripts analyzed yet.
              </p>
            ) : (
              <div className="space-y-2 max-h-72 overflow-y-auto pr-1">
                {meetings.map((m) => (
                  <button
                    key={m.id}
                    type="button"
                    onClick={() => setActiveMeeting(m)}
                    className={`w-full text-left p-3 rounded-xl border transition-colors cursor-pointer ${
                      activeMeeting?.id === m.id
                        ? 'bg-indigo-950/40 border-indigo-500/60'
                        : 'bg-slate-950/60 border-slate-800 hover:border-slate-700'
                    }`}
                  >
                    <p className="text-xs font-semibold text-slate-100 truncate">{m.title}</p>
                    <div className="flex items-center justify-between text-[10px] text-slate-400 mt-1">
                      <span className="inline-flex items-center gap-1">
                        <Clock className="w-3 h-3" />
                        {m.processedAt ? new Date(m.processedAt).toLocaleDateString() : 'Recent'}
                      </span>
                      <span>{m.changes?.length || 0} changes</span>
                    </div>
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Right: Review & Apply Diff List */}
        <div className="lg:col-span-7 space-y-4">
          {activeMeeting ? (
            <>
              <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-5 space-y-2">
                <h2 className="text-base font-bold text-white">{activeMeeting.title}</h2>
                {activeMeeting.summary && (
                  <p className="text-xs text-slate-300 leading-relaxed">
                    {activeMeeting.summary}
                  </p>
                )}
              </div>

              <ChangeReviewList
                changes={activeMeeting.changes || []}
                canApprove={isPm}
                applying={applying}
                onApplyChanges={handleApply}
                onDiscardChanges={handleDiscard}
              />
            </>
          ) : (
            <div className="bg-slate-900/60 border border-dashed border-slate-800 rounded-2xl p-12 text-center text-xs text-slate-500">
              Submit a meeting transcript on the left to inspect and apply proposed changes.
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
