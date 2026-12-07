import React, { useState } from 'react'
import { Link } from 'react-router-dom'
import {
  ShieldAlert,
  AlertTriangle,
  CheckCircle,
  HelpCircle,
  ChevronDown,
  ChevronRight,
  Sparkles,
  Zap,
  Info,
  ExternalLink
} from 'lucide-react'

const SEVERITY_CONFIG = {
  CRITICAL: {
    badge: 'bg-red-500/20 text-red-300 border-red-500/40',
    border: 'border-red-500/40',
    iconColor: 'text-red-400',
    dot: 'bg-red-400'
  },
  HIGH: {
    badge: 'bg-amber-500/20 text-amber-300 border-amber-500/40',
    border: 'border-amber-500/40',
    iconColor: 'text-amber-400',
    dot: 'bg-amber-400'
  },
  MEDIUM: {
    badge: 'bg-yellow-500/20 text-yellow-300 border-yellow-500/40',
    border: 'border-yellow-500/40',
    iconColor: 'text-yellow-400',
    dot: 'bg-yellow-400'
  },
  LOW: {
    badge: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40',
    border: 'border-emerald-500/40',
    iconColor: 'text-emerald-400',
    dot: 'bg-emerald-400'
  }
}

export default function RiskRadarWidget({ riskData, isLoading, projectId }) {
  const [expandedCategory, setExpandedCategory] = useState(null)

  if (isLoading) {
    return (
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-sm animate-pulse space-y-4">
        <div className="h-5 w-48 bg-slate-800 rounded"></div>
        <div className="grid grid-cols-1 md:grid-cols-5 gap-3">
          {[1, 2, 3, 4, 5].map((i) => (
            <div key={i} className="h-24 bg-slate-800/60 rounded-xl"></div>
          ))}
        </div>
      </div>
    )
  }

  if (!riskData || !riskData.risks) {
    return null
  }

  const toggleExpand = (cat) => {
    setExpandedCategory(expandedCategory === cat ? null : cat)
  }

  return (
    <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 shadow-sm space-y-5">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-xl bg-purple-500/10 border border-purple-500/30 flex items-center justify-center text-purple-400">
            <ShieldAlert className="w-5 h-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h3 className="text-base font-bold text-white tracking-tight">AI Risk Detection & Insights</h3>
              {riskData.aiAvailable ? (
                <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 font-mono">
                  <Sparkles className="w-3 h-3" />
                  Gemini Active
                </span>
              ) : (
                <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-slate-800 text-slate-400 border border-slate-700 font-mono">
                  Deterministic Fallback
                </span>
              )}
            </div>
            <p className="text-xs text-slate-400">
              Evidence-grounded risk detection across schedule, workload, dependency, scope, and completion
            </p>
          </div>
        </div>

        {projectId && (
          <Link
            to={`/projects/${projectId}/risk-radar`}
            className="px-3 py-1.5 rounded-xl bg-purple-600/20 hover:bg-purple-600/30 text-purple-300 border border-purple-500/30 text-xs font-semibold inline-flex items-center gap-1.5 transition-colors shrink-0"
          >
            Interactive Radar Chart <ExternalLink className="w-3.5 h-3.5" />
          </Link>
        )}
      </div>

      {/* Overall AI Summary */}
      {riskData.overallAiSummary && (
        <div className="p-3.5 rounded-xl bg-slate-950/60 border border-slate-800/80 text-xs text-slate-300 flex items-start gap-2.5 leading-relaxed">
          <Info className="w-4 h-4 text-indigo-400 shrink-0 mt-0.5" />
          <div>
            <span className="font-semibold text-slate-200">Executive Summary: </span>
            <span>{riskData.overallAiSummary}</span>
          </div>
        </div>
      )}

      {/* 5 Risk Categories Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
        {riskData.risks.map((risk) => {
          const config = SEVERITY_CONFIG[risk.severity] || SEVERITY_CONFIG.LOW
          const isExpanded = expandedCategory === risk.category

          return (
            <div
              key={risk.category}
              onClick={() => toggleExpand(risk.category)}
              className={`p-3.5 rounded-xl border bg-slate-950/70 transition-all cursor-pointer hover:border-slate-700 ${
                isExpanded ? config.border + ' shadow-md' : 'border-slate-800'
              }`}
            >
              <div className="flex items-center justify-between mb-2">
                <span className="text-xs font-bold tracking-wider uppercase text-slate-300">
                  {risk.category}
                </span>
                <span
                  className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold border ${config.badge}`}
                >
                  <span className={`w-1.5 h-1.5 rounded-full ${config.dot}`} />
                  {risk.severity}
                </span>
              </div>

              <p className="text-xs text-slate-400 line-clamp-2 leading-relaxed">
                {risk.explanation}
              </p>

              <div className="mt-2.5 pt-2 border-t border-slate-800/80 flex items-center justify-between text-[11px] text-slate-500">
                <span>{risk.evidenceItemReferences?.length || 0} evidence points</span>
                {isExpanded ? <ChevronDown className="w-3.5 h-3.5" /> : <ChevronRight className="w-3.5 h-3.5" />}
              </div>
            </div>
          )
        })}
      </div>

      {/* Expanded Detail Panel */}
      {expandedCategory && (() => {
        const selected = riskData.risks.find((r) => r.category === expandedCategory)
        if (!selected) return null
        const config = SEVERITY_CONFIG[selected.severity] || SEVERITY_CONFIG.LOW

        return (
          <div className="p-4 rounded-xl bg-slate-950 border border-slate-800 space-y-3.5 animate-fadeIn">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span className="text-sm font-bold text-slate-100 uppercase tracking-wider">
                  {selected.category} Risk Breakdown
                </span>
                <span className={`px-2 py-0.5 rounded-full text-xs font-bold border ${config.badge}`}>
                  {selected.severity}
                </span>
              </div>
              <button
                type="button"
                onClick={() => setExpandedCategory(null)}
                className="text-xs text-slate-500 hover:text-slate-300"
              >
                Close Details
              </button>
            </div>

            {/* Explanation */}
            <div className="space-y-1">
              <span className="text-xs font-semibold text-slate-300">Evidence-Grounded Explanation</span>
              <p className="text-xs text-slate-400 leading-relaxed bg-slate-900 p-3 rounded-lg border border-slate-800">
                {selected.explanation}
              </p>
            </div>

            {/* Recommendation */}
            {selected.recommendation && (
              <div className="space-y-1">
                <span className="text-xs font-semibold text-emerald-400 flex items-center gap-1.5">
                  <Zap className="w-3.5 h-3.5" />
                  Actionable Recommendation
                </span>
                <p className="text-xs text-slate-300 leading-relaxed bg-slate-900 p-3 rounded-lg border border-emerald-500/20">
                  {selected.recommendation}
                </p>
              </div>
            )}

            {/* Deterministic Evidence Metrics */}
            {selected.deterministicEvidence && (
              <div className="space-y-1 pt-1">
                <span className="text-xs font-semibold text-slate-400">Cited Telemetry Evidence</span>
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 pt-1">
                  {Object.entries(selected.deterministicEvidence).map(([key, val]) => (
                    <div key={key} className="p-2 rounded bg-slate-900/90 border border-slate-800 text-[11px]">
                      <span className="text-slate-400 block font-mono text-[10px] truncate" title={key}>
                        {key}
                      </span>
                      <span className="text-slate-200 font-semibold font-mono">
                        {typeof val === 'number' ? val.toLocaleString() : String(val)}
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        )
      })()}
    </div>
  )
}
