import React from 'react'
import { Activity, ShieldCheck, AlertTriangle, AlertOctagon } from 'lucide-react'

export default function HealthScoreWidget({ healthScore }) {
  if (!healthScore) return null

  const { score, status, overduePenalty, blockedPenalty, milestoneDelayPenalty, workloadImbalancePenalty } =
    healthScore

  const getStatusBadge = () => {
    switch (status) {
      case 'HEALTHY':
        return {
          icon: ShieldCheck,
          text: 'Healthy',
          badgeClass: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
          textColor: 'text-emerald-400',
          ringColor: 'stroke-emerald-400',
        }
      case 'AT_RISK':
        return {
          icon: AlertTriangle,
          text: 'At Risk',
          badgeClass: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
          textColor: 'text-amber-400',
          ringColor: 'stroke-amber-400',
        }
      case 'UNHEALTHY':
      default:
        return {
          icon: AlertOctagon,
          text: 'Unhealthy',
          badgeClass: 'bg-rose-500/15 text-rose-300 border-rose-500/30',
          textColor: 'text-rose-400',
          ringColor: 'stroke-rose-400',
        }
    }
  }

  const { icon: StatusIcon, text: statusText, badgeClass, textColor, ringColor } = getStatusBadge()

  // Calculate SVG circular gauge parameters
  const radius = 42
  const circumference = 2 * Math.PI * radius
  const strokeDashoffset = circumference - (score / 100) * circumference

  return (
    <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6 flex flex-col justify-between">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-sm font-semibold text-slate-300 flex items-center gap-2">
          <Activity className="w-4 h-4 text-indigo-400" /> Project Health Score
        </h3>
        <span
          className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold border ${badgeClass}`}
        >
          <StatusIcon className="w-3.5 h-3.5" />
          {statusText}
        </span>
      </div>

      <div className="flex flex-col sm:flex-row items-center gap-6 my-2">
        {/* Circular Gauge */}
        <div className="relative w-28 h-28 shrink-0 flex items-center justify-center">
          <svg className="w-full h-full -rotate-90" viewBox="0 0 100 100">
            {/* Background Ring */}
            <circle
              cx="50"
              cy="50"
              r={radius}
              className="stroke-slate-800"
              strokeWidth="9"
              fill="transparent"
            />
            {/* Value Ring */}
            <circle
              cx="50"
              cy="50"
              r={radius}
              className={`${ringColor} transition-all duration-700 ease-out`}
              strokeWidth="9"
              strokeDasharray={circumference}
              strokeDashoffset={strokeDashoffset}
              strokeLinecap="round"
              fill="transparent"
            />
          </svg>
          <div className="absolute flex flex-col items-center">
            <span className={`text-2xl font-black tracking-tight ${textColor}`}>{score}</span>
            <span className="text-[10px] text-slate-500 font-medium uppercase">out of 100</span>
          </div>
        </div>

        {/* Penalty breakdown */}
        <div className="w-full space-y-2 text-xs">
          <div className="flex justify-between items-center text-slate-400">
            <span>Overdue Penalty (max 35)</span>
            <span className="font-mono text-slate-200">-{overduePenalty}</span>
          </div>
          <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
            <div
              className="bg-rose-500 h-full rounded-full"
              style={{ width: `${(overduePenalty / 35) * 100}%` }}
            />
          </div>

          <div className="flex justify-between items-center text-slate-400">
            <span>Blocked Tasks (max 30)</span>
            <span className="font-mono text-slate-200">-{blockedPenalty}</span>
          </div>
          <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
            <div
              className="bg-amber-500 h-full rounded-full"
              style={{ width: `${(blockedPenalty / 30) * 100}%` }}
            />
          </div>

          <div className="flex justify-between items-center text-slate-400">
            <span>Milestone Delays (max 25)</span>
            <span className="font-mono text-slate-200">-{milestoneDelayPenalty}</span>
          </div>
          <div className="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
            <div
              className="bg-purple-500 h-full rounded-full"
              style={{ width: `${(milestoneDelayPenalty / 25) * 100}%` }}
            />
          </div>
        </div>
      </div>
    </div>
  )
}
