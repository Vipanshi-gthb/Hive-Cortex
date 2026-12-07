import React from 'react'
import {
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Clock,
  Check,
  Trash2,
  GitCompare,
} from 'lucide-react'

const STATUS_BADGE = {
  PENDING: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  APPLIED: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
  DISCARDED: 'bg-slate-800 text-slate-400 border-slate-700',
  FAILED: 'bg-rose-500/15 text-rose-300 border-rose-500/30',
  UNSUPPORTED: 'bg-purple-500/15 text-purple-300 border-purple-500/30',
}

export default function ChangeReviewList({
  changes = [],
  canApprove = false,
  applying = false,
  onApplyChanges,
  onDiscardChanges,
}) {
  const pendingIds = changes.filter((c) => c.status === 'PENDING').map((c) => c.id)

  if (!changes || changes.length === 0) {
    return (
      <div className="p-8 rounded-2xl bg-slate-900/60 border border-dashed border-slate-800 text-center text-xs text-slate-400">
        No unambiguous actionable changes were extracted from this meeting transcript.
      </div>
    )
  }

  return (
    <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-6 space-y-4">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-3 border-b border-slate-800">
        <div className="flex items-center gap-2">
          <GitCompare className="w-4 h-4 text-indigo-400" />
          <h3 className="text-sm font-bold text-white">
            Proposed Changes ({changes.length})
          </h3>
          {pendingIds.length > 0 && (
            <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-amber-500/15 text-amber-300 border border-amber-500/30">
              {pendingIds.length} Pending Review
            </span>
          )}
        </div>

        {canApprove && pendingIds.length > 0 && (
          <div className="flex items-center gap-2">
            <button
              type="button"
              disabled={applying}
              onClick={() => onApplyChanges?.(pendingIds)}
              className="px-3.5 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 disabled:opacity-50 text-white text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              <Check className="w-3.5 h-3.5" /> Apply All Pending
            </button>
            <button
              type="button"
              disabled={applying}
              onClick={() => onDiscardChanges?.(pendingIds)}
              className="px-3.5 py-1.5 rounded-xl bg-slate-800 hover:bg-rose-950/50 text-slate-300 hover:text-rose-300 border border-slate-700 hover:border-rose-500/40 disabled:opacity-50 text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              <Trash2 className="w-3.5 h-3.5" /> Discard All
            </button>
          </div>
        )}
      </div>

      <div className="space-y-3">
        {changes.map((c) => {
          const badge = STATUS_BADGE[c.status] || STATUS_BADGE.PENDING
          const payloadEntries = c.payload ? Object.entries(c.payload) : []

          return (
            <div
              key={c.id}
              className="p-4 rounded-xl bg-slate-950/75 border border-slate-800 space-y-2.5"
            >
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="px-2 py-0.5 rounded bg-indigo-500/15 text-indigo-300 border border-indigo-500/30 text-[10px] font-mono font-bold">
                      {c.changeType}
                    </span>
                    <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border ${badge}`}>
                      {c.status}
                    </span>
                  </div>
                  <p className="text-sm font-semibold text-slate-100">{c.humanSummary}</p>
                </div>

                {canApprove && c.status === 'PENDING' && (
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      disabled={applying}
                      onClick={() => onApplyChanges?.([c.id])}
                      className="px-2.5 py-1 rounded-lg bg-emerald-600/20 hover:bg-emerald-600/30 text-emerald-300 border border-emerald-500/30 text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
                    >
                      <CheckCircle2 className="w-3 h-3" /> Apply
                    </button>
                    <button
                      type="button"
                      disabled={applying}
                      onClick={() => onDiscardChanges?.([c.id])}
                      className="px-2.5 py-1 rounded-lg bg-slate-800 hover:bg-rose-950/50 text-slate-300 hover:text-rose-300 border border-slate-700 text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
                    >
                      <XCircle className="w-3 h-3" /> Discard
                    </button>
                  </div>
                )}
              </div>

              {payloadEntries.length > 0 && (
                <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-2 pt-1">
                  {payloadEntries.map(([k, v]) => (
                    <div
                      key={k}
                      className="px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-800/80 text-[11px]"
                    >
                      <span className="text-slate-500 font-mono text-[10px] block">{k}</span>
                      <span className="text-slate-200 font-medium break-all">{String(v)}</span>
                    </div>
                  ))}
                </div>
              )}

              {c.resolutionNote && (
                <div
                  className={`p-2 rounded-lg text-[11px] flex items-center gap-1.5 border ${
                    c.status === 'FAILED' || c.status === 'UNSUPPORTED'
                      ? 'bg-rose-950/30 border-rose-500/30 text-rose-300'
                      : 'bg-slate-900 border-slate-800 text-slate-400'
                  }`}
                >
                  {c.status === 'FAILED' || c.status === 'UNSUPPORTED' ? (
                    <AlertTriangle className="w-3.5 h-3.5 shrink-0" />
                  ) : (
                    <Clock className="w-3.5 h-3.5 shrink-0" />
                  )}
                  <span>{c.resolutionNote}</span>
                </div>
              )}
            </div>
          )
        })}
      </div>
    </div>
  )
}
