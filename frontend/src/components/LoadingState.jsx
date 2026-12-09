import React from 'react'
import { Loader2 } from 'lucide-react'

/**
 * Shared accessible loading indicator supporting spinner, skeleton cards, or block layouts.
 */
export default function LoadingState({
  message = 'Loading...',
  variant = 'spinner',
  cards = 3,
  className = '',
}) {
  if (variant === 'cards') {
    return (
      <div
        role="status"
        aria-live="polite"
        aria-label={message}
        className={`grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 ${className}`}
      >
        {Array.from({ length: cards }).map((_, idx) => (
          <div
            key={idx}
            className="h-44 bg-slate-900/60 rounded-2xl border border-slate-800 animate-pulse p-6 space-y-3"
          >
            <div className="h-4 w-24 bg-slate-800 rounded" />
            <div className="h-5 w-3/4 bg-slate-800 rounded" />
            <div className="h-3 w-full bg-slate-800/70 rounded" />
            <div className="h-3 w-2/3 bg-slate-800/70 rounded" />
          </div>
        ))}
        <span className="sr-only">{message}</span>
      </div>
    )
  }

  return (
    <div
      role="status"
      aria-live="polite"
      className={`max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16 flex flex-col items-center justify-center text-slate-300 ${className}`}
    >
      <Loader2 className="w-8 h-8 animate-spin text-indigo-400 mb-3" aria-hidden="true" />
      <p className="text-sm font-medium text-slate-300">{message}</p>
    </div>
  )
}
