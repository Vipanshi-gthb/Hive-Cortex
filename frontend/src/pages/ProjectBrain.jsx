import React, { useState, useEffect, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getProject } from '../api/projects'
import {
  listProjectDocuments,
  uploadProjectDocument,
  deleteProjectDocument,
  retryProjectEmbeddings,
  queryProjectBrain,
} from '../api/documents'
import DocumentUploadPanel from '../components/DocumentUploadPanel'
import ChatWindow from '../components/ChatWindow'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'
import { ArrowLeft, Brain } from 'lucide-react'

export default function ProjectBrain() {
  const { id: projectId } = useParams()
  const { role } = useAuth()
  const canUpload = role === 'PROJECT_MANAGER' || role === 'DEVELOPER'

  const [project, setProject] = useState(null)
  const [documents, setDocuments] = useState([])
  const [messages, setMessages] = useState([])
  const [highlightedDocId, setHighlightedDocId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [uploading, setUploading] = useState(false)
  const [retryingEmbeddings, setRetryingEmbeddings] = useState(false)
  const [asking, setAsking] = useState(false)
  const [error, setError] = useState(null)

  const loadInitialData = useCallback(async () => {
    if (!projectId) return
    try {
      setLoading(true)
      setError(null)
      const [proj, docs] = await Promise.all([
        getProject(projectId),
        listProjectDocuments(projectId),
      ])
      setProject(proj)
      setDocuments(Array.isArray(docs) ? docs : [])
    } catch (err) {
      setError(err.message || 'Failed to load Project Brain workspace.')
    } finally {
      setLoading(false)
    }
  }, [projectId])

  useEffect(() => {
    loadInitialData()
  }, [loadInitialData])

  const handleUpload = async (file) => {
    setUploading(true)
    try {
      const created = await uploadProjectDocument(projectId, file)
      setDocuments((prev) => [created, ...prev])
    } finally {
      setUploading(false)
    }
  }

  const handleDeleteDocument = async (docId) => {
    if (!window.confirm('Delete this document and its indexed chunks?')) return
    try {
      await deleteProjectDocument(docId)
      setDocuments((prev) => prev.filter((d) => d.id !== docId))
    } catch (err) {
      alert(err.message || 'Failed to delete document.')
    }
  }

  const handleRetryEmbeddings = async () => {
    setRetryingEmbeddings(true)
    try {
      await retryProjectEmbeddings(projectId)
      const docs = await listProjectDocuments(projectId)
      setDocuments(Array.isArray(docs) ? docs : [])
    } catch (err) {
      alert(err.message || 'Failed to retry embeddings.')
    } finally {
      setRetryingEmbeddings(false)
    }
  }

  const handleSendMessage = async (question) => {
    const userMsg = { id: `u-${Date.now()}`, role: 'user', content: question }
    setMessages((prev) => [...prev, userMsg])
    setAsking(true)

    try {
      const result = await queryProjectBrain(projectId, question)
      setMessages((prev) => [
        ...prev,
        {
          id: `a-${Date.now()}`,
          role: 'assistant',
          content: result.answer,
          grounded: result.grounded,
          citations: result.citations || [],
        },
      ])
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        {
          id: `e-${Date.now()}`,
          role: 'assistant',
          error: true,
          content: err.message || 'Failed to query Project Brain.',
        },
      ])
    } finally {
      setAsking(false)
    }
  }

  const handleCitationClick = (citation) => {
    if (!citation?.documentId) return
    setHighlightedDocId(citation.documentId)
    const el = document.getElementById(`brain-doc-${citation.documentId}`)
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'center' })
    }
  }

  if (loading) {
    return <LoadingState message="Loading Project Brain workspace..." />
  }

  if (error) {
    return (
      <ErrorState
        title="Unable to Load Project Brain"
        message={error}
        onRetry={loadInitialData}
        backTo={`/projects/${projectId}`}
        backLabel="Back to Project"
      />
    )
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <Link
            to={`/projects/${projectId}`}
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-400 hover:text-slate-200 uppercase tracking-wider"
          >
            <ArrowLeft className="w-3.5 h-3.5" /> Back to {project?.name || 'Project'}
          </Link>
        </div>

        <div className="flex items-center gap-2">
          <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-indigo-500/15 border border-indigo-500/30 text-indigo-300 text-xs font-semibold">
            <Brain className="w-3.5 h-3.5" /> Project Brain RAG
          </span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        <div className="lg:col-span-4 lg:h-[620px]">
          <DocumentUploadPanel
            documents={documents}
            canUpload={canUpload}
            uploading={uploading}
            retryingEmbeddings={retryingEmbeddings}
            highlightedDocId={highlightedDocId}
            onUpload={handleUpload}
            onDelete={handleDeleteDocument}
            onRetryEmbeddings={handleRetryEmbeddings}
          />
        </div>

        <div className="lg:col-span-8">
          <ChatWindow
            messages={messages}
            asking={asking}
            onSendMessage={handleSendMessage}
            onCitationClick={handleCitationClick}
          />
        </div>
      </div>
    </div>
  )
}
