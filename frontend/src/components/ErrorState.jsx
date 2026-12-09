import React from 'react'
import { Link } from 'react-router-dom'
import { AlertCircle, RefreshCw, ArrowLeft } from 'lucide-react'

/**
 * Shared accessible error state with retry action and optional back navigation.
 */
export default function ErrorState({
  title = 'Something went wrong',
  message = 'Unable to load the requested data.',
  onRetry,
  backTo,
  backLabel = 'Go Back',
  className = '',
}) {
  return (
    <div
      role="alert"
      className={`max-w-2xl mx-auto my-12 px-6 py-10 bg-slate-900/70 border border-rose-500/30 rounded-2xl text-center space-y-4 ${className}`}
    >
      <AlertCircle className="w-11 h-11 text-rose-400 mx-auto" aria-hidden="true" />
      <div className="space-y-1">
        <h2 className="text-lg font-bold text-white">{title}</h2>
        <p className="text-sm text-slate-300 max-w-md mx-auto">{message}</p>
      </div>
      <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
        {onRetry && (
          <button
            type="button"
            onClick={onRetry}
            className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors"
          >
            <RefreshCw className="w-3.5 h-3.5" aria-hidden="true" />
            Try Again
          </button>
        )}
        {backTo && (
          <Link
            to={backTo}
            className="px-4 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold inline-flex items-center gap-1.5 transition-colors"
          >
            <ArrowLeft className="w-3.5 h-3.5" aria-hidden="true" />
            {backLabel}
          </Link>
        )}
      </div>
    </div>
  )
}
