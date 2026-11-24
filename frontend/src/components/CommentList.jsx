import React, { useState, useEffect } from 'react'
import { getComments, addComment, deleteComment } from '../api/tasks'
import { useAuth } from '../context/AuthContext'
import { MessageSquare, Send, Trash2, Clock, AlertCircle } from 'lucide-react'

export default function CommentList({ taskId }) {
  const { user } = useAuth()
  const [comments, setComments] = useState([])
  const [content, setContent] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState(null)

  const loadComments = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getComments(taskId)
      setComments(data || [])
    } catch (err) {
      setError(err.message || 'Failed to load comments.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (taskId) {
      loadComments()
    }
  }, [taskId])

  const handleAddComment = async (e) => {
    e.preventDefault()
    if (!content.trim()) return

    try {
      setSubmitting(true)
      setError(null)
      const newComment = await addComment(taskId, { content: content.trim() })
      setComments((prev) => [...prev, newComment])
      setContent('')
    } catch (err) {
      setError(err.message || 'Failed to post comment.')
    } finally {
      setSubmitting(false)
    }
  }

  const handleDeleteComment = async (commentId) => {
    if (!window.confirm('Are you sure you want to delete this comment?')) return

    try {
      await deleteComment(commentId)
      setComments((prev) => prev.filter((c) => c.id !== commentId))
    } catch (err) {
      alert(err.message || 'Failed to delete comment.')
    }
  }

  const canDelete = (c) => {
    if (!user) return false
    return user.role === 'PROJECT_MANAGER' || user.id === c.authorId || user.email === c.authorEmail
  }

  return (
    <div className="mt-6 border-t border-slate-800 pt-6">
      <div className="flex items-center gap-2 mb-4 text-slate-200">
        <MessageSquare className="w-5 h-5 text-indigo-400" />
        <h4 className="font-semibold text-base">Comments ({comments.length})</h4>
      </div>

      {error && (
        <div className="mb-4 p-3 bg-red-950/40 border border-red-500/30 rounded-lg text-red-300 text-sm flex items-center gap-2">
          <AlertCircle className="w-4 h-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Add comment form */}
      <form onSubmit={handleAddComment} className="mb-6 flex gap-2">
        <input
          type="text"
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="Add a comment or progress update..."
          disabled={submitting}
          className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3.5 py-2 text-sm text-slate-100 placeholder-slate-500 focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 transition-colors"
        />
        <button
          type="submit"
          disabled={submitting || !content.trim()}
          className="bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white px-4 py-2 rounded-lg text-sm font-medium flex items-center gap-1.5 transition-colors cursor-pointer disabled:cursor-not-allowed"
        >
          <Send className="w-3.5 h-3.5" />
          <span>Post</span>
        </button>
      </form>

      {/* Comment list */}
      {loading ? (
        <div className="space-y-3">
          <div className="h-16 bg-slate-900/60 rounded-lg animate-pulse" />
          <div className="h-16 bg-slate-900/60 rounded-lg animate-pulse" />
        </div>
      ) : comments.length === 0 ? (
        <div className="text-center py-6 text-slate-500 text-sm italic bg-slate-900/30 rounded-lg border border-slate-800/50">
          No comments yet. Be the first to share an update.
        </div>
      ) : (
        <div className="space-y-3 max-h-80 overflow-y-auto pr-1">
          {comments.map((comment) => (
            <div
              key={comment.id}
              className="bg-slate-900/80 border border-slate-800 rounded-lg p-3.5 text-sm flex flex-col gap-1.5 transition-colors hover:border-slate-700"
            >
              <div className="flex items-center justify-between text-xs text-slate-400">
                <div className="flex items-center gap-2">
                  <span className="font-semibold text-slate-200">{comment.authorName || comment.authorEmail}</span>
                  <span className="text-[11px] text-slate-500 flex items-center gap-1">
                    <Clock className="w-3 h-3" />
                    {new Date(comment.createdAt).toLocaleString(undefined, {
                      month: 'short',
                      day: 'numeric',
                      hour: '2-digit',
                      minute: '2-digit',
                    })}
                  </span>
                </div>
                {canDelete(comment) && (
                  <button
                    onClick={() => handleDeleteComment(comment.id)}
                    title="Delete comment"
                    className="text-slate-500 hover:text-red-400 transition-colors p-1"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                )}
              </div>
              <p className="text-slate-300 whitespace-pre-wrap leading-relaxed">{comment.content}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
