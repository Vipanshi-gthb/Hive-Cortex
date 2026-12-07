import React from 'react'
import {
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
  Radar,
  Tooltip,
  ResponsiveContainer,
} from 'recharts'

export const SEVERITY_META = {
  CRITICAL: {
    score: 100,
    color: '#f43f5e', // rose-500
    badge: 'bg-rose-500/20 text-rose-300 border-rose-500/40',
    pillActive: 'bg-rose-500/20 border-rose-500/60 text-rose-200 ring-1 ring-rose-500/40',
    dot: 'bg-rose-400',
    text: 'text-rose-400',
  },
  HIGH: {
    score: 80,
    color: '#f59e0b', // amber-500
    badge: 'bg-amber-500/20 text-amber-300 border-amber-500/40',
    pillActive: 'bg-amber-500/20 border-amber-500/60 text-amber-200 ring-1 ring-amber-500/40',
    dot: 'bg-amber-400',
    text: 'text-amber-400',
  },
  MEDIUM: {
    score: 55,
    color: '#eab308', // yellow-500
    badge: 'bg-yellow-500/20 text-yellow-300 border-yellow-500/40',
    pillActive: 'bg-yellow-500/20 border-yellow-500/60 text-yellow-200 ring-1 ring-yellow-500/40',
    dot: 'bg-yellow-400',
    text: 'text-yellow-400',
  },
  LOW: {
    score: 25,
    color: '#10b981', // emerald-500
    badge: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40',
    pillActive: 'bg-emerald-500/20 border-emerald-500/60 text-emerald-200 ring-1 ring-emerald-500/40',
    dot: 'bg-emerald-400',
    text: 'text-emerald-400',
  },
}

const DIMENSION_LABELS = {
  SCHEDULE: 'Schedule',
  WORKLOAD: 'Workload',
  DEPENDENCY: 'Dependency',
  SCOPE: 'Scope',
  COMPLETION: 'Completion',
}

function getPeakSeverity(risks) {
  const rank = { CRITICAL: 4, HIGH: 3, MEDIUM: 2, LOW: 1 }
  let best = 'LOW'
  for (const r of risks) {
    const sev = r?.severity?.toUpperCase() || 'LOW'
    if ((rank[sev] || 0) > (rank[best] || 0)) {
      best = sev
    }
  }
  return best
}

function CustomRadarTooltip({ active, payload }) {
  if (!active || !payload || payload.length === 0) return null
  const point = payload[0]?.payload
  if (!point) return null
  const meta = SEVERITY_META[point.severity] || SEVERITY_META.LOW

  return (
    <div className="bg-slate-950/95 border border-slate-700 rounded-xl p-3 shadow-xl text-xs space-y-1.5 backdrop-blur-md">
      <div className="flex items-center justify-between gap-4">
        <span className="font-bold text-slate-100">{point.dimension} Risk</span>
        <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border ${meta.badge}`}>
          {point.severity}
        </span>
      </div>
      <div className="text-slate-400 flex items-center justify-between gap-4 font-mono text-[11px]">
        <span>Severity Index:</span>
        <span className="text-slate-200 font-semibold">{point.severityScore} / 100</span>
      </div>
      <div className="text-slate-400 flex items-center justify-between gap-4 font-mono text-[11px]">
        <span>Health Impact:</span>
        <span className="text-slate-200 font-semibold">-{point.scoreImpact} pts</span>
      </div>
      <p className="text-[10px] text-indigo-300 pt-1 border-t border-slate-800">
        Click axis or point to inspect evidence
      </p>
    </div>
  )
}

export default function RiskRadarChart({
  risks = [],
  selectedCategory,
  onSelectCategory,
}) {
  if (!risks || risks.length === 0) {
    return (
      <div className="h-80 flex items-center justify-center text-xs text-slate-500 border border-dashed border-slate-800 rounded-xl">
        No risk dimension data available.
      </div>
    )
  }

  const chartData = risks.map((r) => {
    const severity = r.severity?.toUpperCase() || 'LOW'
    const meta = SEVERITY_META[severity] || SEVERITY_META.LOW
    return {
      category: r.category,
      dimension: DIMENSION_LABELS[r.category] || r.category,
      severity,
      severityScore: meta.score,
      scoreImpact: r.scoreImpact ?? 0,
      fullMark: 100,
    }
  })

  const peakSeverity = getPeakSeverity(risks)
  const polygonColor = (SEVERITY_META[peakSeverity] || SEVERITY_META.LOW).color

  const renderClickableTick = (props) => {
    const { x, y, payload, textAnchor } = props
    const item = chartData.find((d) => d.dimension === payload?.value)
    const isSelected = item && item.category === selectedCategory
    const meta = item ? SEVERITY_META[item.severity] || SEVERITY_META.LOW : SEVERITY_META.LOW

    return (
      <g
        transform={`translate(${x},${y})`}
        onClick={() => item && onSelectCategory?.(item.category)}
        style={{ cursor: 'pointer' }}
        role="button"
        tabIndex={0}
        aria-label={`Inspect ${payload?.value} risk (${item?.severity || 'LOW'})`}
        onKeyDown={(e) => {
          if ((e.key === 'Enter' || e.key === ' ') && item) {
            e.preventDefault()
            onSelectCategory?.(item.category)
          }
        }}
      >
        <text
          x={0}
          y={0}
          dy={4}
          textAnchor={textAnchor}
          fill={isSelected ? '#ffffff' : '#cbd5e1'}
          fontSize={12}
          fontWeight={isSelected ? 700 : 600}
        >
          {payload?.value}
        </text>
        <text
          x={0}
          y={15}
          textAnchor={textAnchor}
          fill={meta.color}
          fontSize={10}
          fontWeight={700}
        >
          {item?.severity}
        </text>
      </g>
    )
  }

  const renderSeverityDot = (dotProps) => {
    const { cx, cy, payload } = dotProps
    if (cx == null || cy == null || !payload) return null
    const meta = SEVERITY_META[payload.severity] || SEVERITY_META.LOW
    const isSelected = payload.category === selectedCategory

    return (
      <circle
        key={`dot-${payload.category}`}
        cx={cx}
        cy={cy}
        r={isSelected ? 7 : 5}
        fill={meta.color}
        stroke={isSelected ? '#ffffff' : '#0f172a'}
        strokeWidth={isSelected ? 2.5 : 2}
        style={{ cursor: 'pointer' }}
        onClick={() => onSelectCategory?.(payload.category)}
      />
    )
  }

  return (
    <div className="space-y-4">
      <div className="h-80 w-full">
        <ResponsiveContainer width="100%" height="100%">
          <RadarChart cx="50%" cy="50%" outerRadius="70%" data={chartData}>
            <PolarGrid gridType="polygon" stroke="#334155" strokeDasharray="3 3" />
            <PolarAngleAxis dataKey="dimension" tick={renderClickableTick} />
            <PolarRadiusAxis
              angle={90}
              domain={[0, 100]}
              tickCount={5}
              tick={{ fill: '#64748b', fontSize: 10 }}
              axisLine={false}
            />
            <Radar
              name="Risk Severity"
              dataKey="severityScore"
              stroke={polygonColor}
              strokeWidth={2.5}
              fill={polygonColor}
              fillOpacity={0.22}
              dot={renderSeverityDot}
              activeDot={{ r: 8, stroke: '#ffffff', strokeWidth: 2 }}
            />
            <Tooltip content={<CustomRadarTooltip />} />
          </RadarChart>
        </ResponsiveContainer>
      </div>

      {/* Clickable Dimension Selector Pills */}
      <div className="flex flex-wrap items-center justify-center gap-2 pt-2 border-t border-slate-800/80">
        {chartData.map((d) => {
          const meta = SEVERITY_META[d.severity] || SEVERITY_META.LOW
          const isSelected = d.category === selectedCategory

          return (
            <button
              key={d.category}
              type="button"
              onClick={() => onSelectCategory?.(d.category)}
              className={`px-3 py-1.5 rounded-xl text-xs font-semibold border transition-all flex items-center gap-1.5 cursor-pointer ${
                isSelected
                  ? meta.pillActive
                  : 'bg-slate-950/70 border-slate-800 text-slate-300 hover:border-slate-600'
              }`}
            >
              <span className={`w-2 h-2 rounded-full ${meta.dot}`} />
              <span>{d.dimension}</span>
              <span className="text-[10px] font-mono opacity-80">({d.severity})</span>
            </button>
          )
        })}
      </div>

      {/* Severity Color Legend */}
      <div className="flex flex-wrap items-center justify-center gap-4 text-[11px] text-slate-400">
        {['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].map((lvl) => {
          const meta = SEVERITY_META[lvl]
          return (
            <div key={lvl} className="flex items-center gap-1.5">
              <span className={`w-2.5 h-2.5 rounded-full ${meta.dot}`} />
              <span>
                {lvl} ({meta.score})
              </span>
            </div>
          )
        })}
      </div>
    </div>
  )
}
