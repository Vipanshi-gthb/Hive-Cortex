import React, { useRef, useState } from 'react'
import {
  FileText,
  Upload,
  Trash2,
  CheckCircle2,
  AlertCircle,
  Clock,
  RefreshCw,
  FileUp,
} from 'lucide-react'

const ALLOWED_EXTENSIONS = ['.pdf', '.txt', '.md']
const MAX_SIZE_BYTES = 10 * 1024 * 1024 // 10 MB

function formatBytes(bytes) {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return `${parseFloat((bytes / Math.pow(k, i)).toFixed(1))} ${sizes[i]}`
}

export default function DocumentUploadPanel({
  documents = [],
  canUpload = true,
  uploading = false,
  retryingEmbeddings = false,
  highlightedDocId = null,
  onUpload,
  onDelete,
  onRetryEmbeddings,
}) {
  const fileInputRef = useRef(null)
  const [clientError, setClientError] = useState(null)

  const handleFileChange = async (e) => {
    const file = e.target.files?.[0]
    e.target.value = ''
    if (!file) return

    setClientError(null)
    const lowerName = file.name.toLowerCase()
    if (!ALLOWED_EXTENSIONS.some((ext) => lowerName.endsWith(ext))) {
      setClientError('Unsupported file type. Please upload a .pdf, .txt, or .md file.')
      return
    }
    if (file.size === 0) {
      setClientError('Selected file is empty.')
      return
    }
    if (file.size > MAX_SIZE_BYTES) {
      setClientError('File exceeds the 10 MB upload limit.')
      return
    }

    try {
      await onUpload?.(file)
    } catch (err) {
      setClientError(err.message || 'Upload failed.')
    }
  }

  return (
    <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-5 flex flex-col h-full space-y-4">
      <div className="flex items-center justify-between gap-2">
        <div>
          <h2 className="text-sm font-bold text-white flex items-center gap-2">
            <FileText className="w-4 h-4 text-indigo-400" /> Knowledge Documents
          </h2>
          <p className="text-[11px] text-slate-400 mt-0.5">
            PDF, TXT, or Markdown files indexed with pgvector
          </p>
        </div>

        {canUpload && documents.length > 0 && (
          <button
            type="button"
            onClick={onRetryEmbeddings}
            disabled={retryingEmbeddings}
            title="Re-index any pending document chunks"
            className="px-2.5 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300 border border-slate-700 text-[11px] font-medium inline-flex items-center gap-1 cursor-pointer disabled:opacity-50"
          >
            <RefreshCw className={`w-3 h-3 ${retryingEmbeddings ? 'animate-spin' : ''}`} />
            Re-index
          </button>
        )}
      </div>

      {/* Upload Dropzone */}
      {canUpload && (
        <div>
          <input
            ref={fileInputRef}
            type="file"
            accept=".pdf,.txt,.md,application/pdf,text/plain,text/markdown"
            onChange={handleFileChange}
            className="hidden"
          />
          <button
            type="button"
            disabled={uploading}
            onClick={() => fileInputRef.current?.click()}
            className="w-full p-4 rounded-xl border border-dashed border-indigo-500/40 bg-indigo-950/15 hover:bg-indigo-950/30 transition-colors flex flex-col items-center justify-center gap-1.5 text-center cursor-pointer disabled:opacity-60"
          >
            {uploading ? (
              <>
                <RefreshCw className="w-5 h-5 text-indigo-400 animate-spin" />
                <span className="text-xs font-semibold text-indigo-300">
                  Extracting text & generating embeddings...
                </span>
              </>
            ) : (
              <>
                <FileUp className="w-5 h-5 text-indigo-400" />
                <span className="text-xs font-semibold text-slate-200">
                  Click to upload project document
                </span>
                <span className="text-[10px] text-slate-400">
                  Supports .pdf, .txt, .md up to 10 MB
                </span>
              </>
            )}
          </button>

          {clientError && (
            <div className="mt-2 p-2.5 rounded-lg bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs flex items-center gap-2">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{clientError}</span>
            </div>
          )}
        </div>
      )}

      {/* Documents List */}
      <div className="flex-1 overflow-y-auto space-y-2.5 pr-1 min-h-[220px]">
        {documents.length === 0 ? (
          <div className="h-full min-h-[180px] flex flex-col items-center justify-center text-center p-4 border border-dashed border-slate-800 rounded-xl text-slate-500">
            <Upload className="w-7 h-7 mb-2 text-slate-600" />
            <p className="text-xs font-medium text-slate-300">No documents uploaded yet</p>
            <p className="text-[11px] text-slate-500 mt-1">
              Upload specs, architecture docs, or notes to ground Project Brain answers.
            </p>
          </div>
        ) : (
          documents.map((doc) => {
            const isHighlighted = highlightedDocId === doc.id
            const status = doc.processingStatus

            return (
              <div
                key={doc.id}
                id={`brain-doc-${doc.id}`}
                className={`p-3 rounded-xl border transition-all text-xs space-y-1.5 ${
                  isHighlighted
                    ? 'bg-indigo-950/40 border-indigo-400 ring-2 ring-indigo-500/40 shadow-lg shadow-indigo-500/10'
                    : 'bg-slate-950/70 border-slate-800/90 hover:border-slate-700'
                }`}
              >
                <div className="flex items-start justify-between gap-2">
                  <div className="min-w-0">
                    <p className="font-semibold text-slate-100 truncate" title={doc.fileName}>
                      {doc.fileName}
                    </p>
                    <p className="text-[10px] text-slate-500 font-mono mt-0.5">
                      {formatBytes(doc.fileSize)} &bull; {doc.chunkCount} chunks
                    </p>
                  </div>

                  <div className="flex items-center gap-1.5 shrink-0">
                    {status === 'EXTRACTED' && (
                      <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-500/15 text-emerald-300 border border-emerald-500/30">
                        <CheckCircle2 className="w-3 h-3" /> Indexed
                      </span>
                    )}
                    {status === 'FAILED' && (
                      <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-rose-500/15 text-rose-300 border border-rose-500/30">
                        <AlertCircle className="w-3 h-3" /> Failed
                      </span>
                    )}
                    {status === 'PENDING' && (
                      <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold bg-amber-500/15 text-amber-300 border border-amber-500/30">
                        <Clock className="w-3 h-3" /> Pending
                      </span>
                    )}

                    {canUpload && (
                      <button
                        type="button"
                        onClick={() => onDelete?.(doc.id)}
                        title="Delete document"
                        className="p-1 rounded hover:bg-rose-950/50 text-slate-500 hover:text-rose-400 transition-colors cursor-pointer"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </div>

                {status === 'FAILED' && doc.errorMessage && (
                  <p className="text-[10px] text-rose-400 bg-rose-950/30 px-2 py-1 rounded border border-rose-500/20">
                    {doc.errorMessage}
                  </p>
                )}
              </div>
            )
          })
        )}
      </div>
    </div>
  )
}
