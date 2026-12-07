import React, { useState, useRef, useEffect } from 'react'
import {
  Send,
  Bot,
  User,
  FileText,
  Sparkles,
  AlertTriangle,
  Loader2,
  BookOpen,
} from 'lucide-react'

const SUGGESTED_QUESTIONS = [
  'What are the core architectural constraints in our uploaded docs?',
  'Which endpoints or deployment steps are documented?',
  'Are there any known deadlines or rollback procedures mentioned?',
]

export default function ChatWindow({
  messages = [],
  asking = false,
  onSendMessage,
  onCitationClick,
}) {
  const [input, setInput] = useState('')
  const endRef = useRef(null)

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, asking])

  const handleSubmit = async (e) => {
    e.preventDefault()
    const trimmed = input.trim()
    if (!trimmed || asking) return
    setInput('')
    await onSendMessage?.(trimmed)
  }

  return (
    <div className="bg-slate-900/70 border border-slate-800 rounded-2xl flex flex-col h-[620px] overflow-hidden">
      {/* Header */}
      <div className="px-5 py-4 border-b border-slate-800 flex items-center justify-between bg-slate-900/90">
        <div className="flex items-center gap-2.5">
          <div className="w-8 h-8 rounded-xl bg-indigo-500/15 border border-indigo-500/30 flex items-center justify-center text-indigo-400">
            <Bot className="w-4 h-4" />
          </div>
          <div>
            <h2 className="text-sm font-bold text-white flex items-center gap-2">
              Project Brain Q&A
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-mono bg-indigo-500/15 text-indigo-300 border border-indigo-500/30">
                <Sparkles className="w-2.5 h-2.5" /> Cited RAG
              </span>
            </h2>
            <p className="text-[11px] text-slate-400">
              Answers strictly grounded in your project&apos;s uploaded documents
            </p>
          </div>
        </div>
      </div>

      {/* Message Stream */}
      <div className="flex-1 overflow-y-auto p-5 space-y-4">
        {messages.length === 0 ? (
          <div className="h-full flex flex-col items-center justify-center text-center max-w-md mx-auto space-y-4">
            <BookOpen className="w-10 h-10 text-indigo-400/70" />
            <div>
              <h3 className="text-sm font-bold text-slate-200">Ask the Project Brain</h3>
              <p className="text-xs text-slate-400 mt-1 leading-relaxed">
                Questions are embedded and matched against your project documents. Every grounded answer cites the exact source document and chunk.
              </p>
            </div>
            <div className="w-full space-y-2 pt-2">
              {SUGGESTED_QUESTIONS.map((q) => (
                <button
                  key={q}
                  type="button"
                  onClick={() => onSendMessage?.(q)}
                  className="w-full text-left px-3.5 py-2.5 rounded-xl bg-slate-950/70 hover:bg-slate-800/80 border border-slate-800 text-xs text-slate-300 transition-colors cursor-pointer"
                >
                  &ldquo;{q}&rdquo;
                </button>
              ))}
            </div>
          </div>
        ) : (
          messages.map((msg) => {
            const isUser = msg.role === 'user'
            return (
              <div
                key={msg.id}
                className={`flex gap-3 ${isUser ? 'justify-end' : 'justify-start'}`}
              >
                {!isUser && (
                  <div className="w-7 h-7 rounded-lg bg-indigo-500/15 border border-indigo-500/30 flex items-center justify-center shrink-0 mt-1">
                    <Bot className="w-4 h-4 text-indigo-400" />
                  </div>
                )}

                <div
                  className={`max-w-[85%] rounded-2xl p-3.5 text-xs space-y-2.5 ${
                    isUser
                      ? 'bg-indigo-600 text-white rounded-tr-sm'
                      : msg.error
                      ? 'bg-rose-950/40 border border-rose-500/30 text-rose-200 rounded-tl-sm'
                      : 'bg-slate-950/90 border border-slate-800 text-slate-200 rounded-tl-sm'
                  }`}
                >
                  <p className="whitespace-pre-wrap leading-relaxed">{msg.content}</p>

                  {!isUser && !msg.error && (
                    <div className="flex items-center gap-2 pt-1">
                      {msg.grounded ? (
                        <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-500/15 text-emerald-300 border border-emerald-500/30">
                          Document-Grounded
                        </span>
                      ) : (
                        <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-amber-500/15 text-amber-300 border border-amber-500/30">
                          <AlertTriangle className="w-2.5 h-2.5" /> Insufficient Document Context
                        </span>
                      )}
                    </div>
                  )}

                  {/* Clickable Source Citations */}
                  {!isUser && msg.citations && msg.citations.length > 0 && (
                    <div className="pt-2 border-t border-slate-800 space-y-1.5">
                      <span className="text-[10px] font-semibold uppercase tracking-wider text-slate-400 block">
                        Sources ({msg.citations.length})
                      </span>
                      <div className="space-y-1.5">
                        {msg.citations.map((cit, idx) => (
                          <button
                            key={`${cit.chunkId}-${idx}`}
                            type="button"
                            onClick={() => onCitationClick?.(cit)}
                            className="w-full text-left p-2 rounded-lg bg-slate-900 hover:bg-slate-800 border border-slate-800 hover:border-indigo-500/50 transition-colors cursor-pointer group"
                          >
                            <div className="flex items-center justify-between gap-2">
                              <span className="inline-flex items-center gap-1.5 font-semibold text-indigo-300 group-hover:text-indigo-200 truncate">
                                <FileText className="w-3 h-3 shrink-0" />
                                {cit.fileName} (Chunk #{cit.chunkIndex + 1})
                              </span>
                              <span className="text-[10px] font-mono text-slate-500 shrink-0">
                                {Math.round((cit.similarityScore || 0) * 100)}% match
                              </span>
                            </div>
                            <p className="text-[11px] text-slate-400 mt-1 line-clamp-2">
                              {cit.excerpt}
                            </p>
                          </button>
                        ))}
                      </div>
                    </div>
                  )}
                </div>

                {isUser && (
                  <div className="w-7 h-7 rounded-lg bg-slate-800 border border-slate-700 flex items-center justify-center shrink-0 mt-1">
                    <User className="w-4 h-4 text-slate-300" />
                  </div>
                )}
              </div>
            )
          })
        )}

        {asking && (
          <div className="flex items-center gap-3">
            <div className="w-7 h-7 rounded-lg bg-indigo-500/15 border border-indigo-500/30 flex items-center justify-center">
              <Loader2 className="w-4 h-4 text-indigo-400 animate-spin" />
            </div>
            <div className="px-4 py-2.5 rounded-2xl bg-slate-950 border border-slate-800 text-xs text-slate-400">
              Searching vector index and synthesizing cited answer...
            </div>
          </div>
        )}
        <div ref={endRef} />
      </div>

      {/* Input Form */}
      <form onSubmit={handleSubmit} className="p-4 border-t border-slate-800 bg-slate-900/90">
        <div className="flex items-center gap-2">
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask a question about your uploaded project documents..."
            disabled={asking}
            className="flex-1 bg-slate-950 border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-slate-100 placeholder:text-slate-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/50"
          />
          <button
            type="submit"
            disabled={asking || !input.trim()}
            className="px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white text-xs font-semibold inline-flex items-center gap-1.5 transition-colors cursor-pointer"
          >
            <Send className="w-3.5 h-3.5" /> Ask
          </button>
        </div>
      </form>
    </div>
  )
}
