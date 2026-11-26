import React, { useState, useEffect, useMemo, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import {
  ReactFlow,
  MiniMap,
  Controls,
  Background,
  useNodesState,
  useEdgesState,
  MarkerType
} from '@xyflow/react'
import '@xyflow/react/dist/style.css'

import { getProjectDependencyGraph } from '../api/tasks'
import { getProjectRisks } from '../api/ai'
import TaskNode from '../components/graph/TaskNode'
import TaskDetailsPanel from '../components/graph/TaskDetailsPanel'
import {
  ArrowLeft,
  GitBranch,
  Activity,
  AlertCircle,
  HelpCircle,
  Sparkles,
  Layers,
  Info,
  Flame
} from 'lucide-react'

const nodeTypes = {
  taskNode: TaskNode
}

export default function DependencyGraph() {
  const { id: projectId } = useParams()

  const [nodes, setNodes, onNodesChange] = useNodesState([])
  const [edges, setEdges, onEdgesChange] = useEdgesState([])
  const [rawNodes, setRawNodes] = useState([])
  const [rawEdges, setRawEdges] = useState([])
  const [selectedTask, setSelectedTask] = useState(null)
  const [cachedRisks, setCachedRisks] = useState(null)
  const [criticalPathInfo, setCriticalPathInfo] = useState({ taskIds: [], edgeIds: [], duration: 0 })
  const [highlightCriticalPath, setHighlightCriticalPath] = useState(true)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    async function fetchData() {
      try {
        setLoading(true)
        setError(null)

        const [graphData, riskData] = await Promise.all([
          getProjectDependencyGraph(projectId),
          getProjectRisks(projectId).catch(() => null)
        ])

        const cpInfo = {
          taskIds: graphData.criticalPathTaskIds || [],
          edgeIds: graphData.criticalPathEdgeIds || [],
          duration: graphData.criticalPathDuration != null ? graphData.criticalPathDuration : 0
        }

        setCachedRisks(riskData)
        setRawNodes(graphData.nodes || [])
        setRawEdges(graphData.edges || [])
        setCriticalPathInfo(cpInfo)

        // Build simple layered/deterministic graph layout
        layoutAndSetGraph(graphData.nodes || [], graphData.edges || [], cpInfo, true)
      } catch (err) {
        setError(err.message || 'Failed to load project dependency graph.')
      } finally {
        setLoading(false)
      }
    }

    if (projectId) {
      fetchData()
    }
  }, [projectId])

  // Simple deterministic topological grid layout with Critical Path highlight support
  const layoutAndSetGraph = (dataNodes, dataEdges, cp = criticalPathInfo, highlightCp = highlightCriticalPath) => {
    if (!dataNodes || dataNodes.length === 0) {
      setNodes([])
      setEdges([])
      return
    }

    // Map incoming blocker count per node to establish horizontal ranks (layers)
    const incomingCount = {}
    const outgoingMap = {}

    dataNodes.forEach((n) => {
      incomingCount[n.id] = 0
      outgoingMap[n.id] = []
    })

    dataEdges.forEach((e) => {
      if (incomingCount[e.targetTaskId] !== undefined) {
        incomingCount[e.targetTaskId] += 1
      }
      if (outgoingMap[e.sourceTaskId]) {
        outgoingMap[e.sourceTaskId].push(e.targetTaskId)
      }
    })

    // Assign rank: nodes with 0 incoming blockers are rank 0
    const rankMap = {}
    const queue = []

    dataNodes.forEach((n) => {
      if (incomingCount[n.id] === 0) {
        rankMap[n.id] = 0
        queue.push(n.id)
      }
    })

    while (queue.length > 0) {
      const curr = queue.shift()
      const currRank = rankMap[curr] || 0
      const nextRank = currRank + 1

      for (const target of outgoingMap[curr] || []) {
        if (rankMap[target] === undefined || rankMap[target] < nextRank) {
          rankMap[target] = nextRank
          queue.push(target)
        }
      }
    }

    // Default unranked nodes to rank 0
    dataNodes.forEach((n) => {
      if (rankMap[n.id] === undefined) {
        rankMap[n.id] = 0
      }
    })

    // Group nodes by rank to calculate X and Y coordinates
    const rankBuckets = {}
    dataNodes.forEach((n) => {
      const r = rankMap[n.id]
      if (!rankBuckets[r]) rankBuckets[r] = []
      rankBuckets[r].push(n)
    })

    const flowNodes = []
    const HORIZONTAL_GAP = 320
    const VERTICAL_GAP = 140

    Object.entries(rankBuckets).forEach(([rankStr, nodesInRank]) => {
      const rank = parseInt(rankStr, 10)
      nodesInRank.forEach((n, idx) => {
        const isNodeCritical = (cp.taskIds && cp.taskIds.includes(n.id)) || Boolean(n.criticalPath)
        const isDimmed = highlightCp && !isNodeCritical && cp.taskIds && cp.taskIds.length > 0

        flowNodes.push({
          id: n.id,
          type: 'taskNode',
          position: {
            x: rank * HORIZONTAL_GAP + 50,
            y: idx * VERTICAL_GAP + 50
          },
          data: {
            ...n,
            criticalPath: isNodeCritical,
            dimmed: isDimmed
          }
        })
      })
    })

    const flowEdges = dataEdges.map((e) => {
      const isEdgeCritical = (cp.edgeIds && cp.edgeIds.includes(e.id)) || Boolean(e.criticalPath)
      const isHighlightedCritical = highlightCp && isEdgeCritical
      const isDimmed = highlightCp && !isEdgeCritical && cp.edgeIds && cp.edgeIds.length > 0

      return {
        id: e.id,
        source: e.sourceTaskId,
        target: e.targetTaskId,
        type: 'smoothstep',
        animated: isHighlightedCritical || e.type === 'BLOCKS',
        label: isHighlightedCritical ? 'CRITICAL PATH' : e.type,
        style: {
          stroke: isHighlightedCritical
            ? '#f59e0b'
            : isDimmed
            ? '#334155'
            : e.type === 'BLOCKS'
            ? '#f43f5e'
            : '#818cf8',
          strokeWidth: isHighlightedCritical ? 3.5 : isDimmed ? 1 : 2,
          opacity: isDimmed ? 0.35 : 1
        },
        labelStyle: {
          fill: isHighlightedCritical ? '#f59e0b' : isDimmed ? '#475569' : e.type === 'BLOCKS' ? '#f43f5e' : '#818cf8',
          fontWeight: isHighlightedCritical ? 800 : 600,
          fontSize: isHighlightedCritical ? 10 : 9
        },
        markerEnd: {
          type: MarkerType.ArrowClosed,
          color: isHighlightedCritical ? '#f59e0b' : isDimmed ? '#334155' : e.type === 'BLOCKS' ? '#f43f5e' : '#818cf8'
        },
        data: { type: e.type, criticalPath: isEdgeCritical }
      }
    })

    setNodes(flowNodes)
    setEdges(flowEdges)
  }

  const onNodeClick = useCallback(
    (_, node) => {
      const raw = rawNodes.find((n) => n.id === node.id)
      setSelectedTask(raw || node.data)
    },
    [rawNodes]
  )

  const onPaneClick = useCallback(() => {
    setSelectedTask(null)
  }, [])

  return (
    <div className="h-[calc(100vh-4rem)] flex flex-col bg-slate-950 text-slate-100">
      {/* Top Bar Navigation */}
      <div className="h-14 border-b border-slate-800 px-6 flex items-center justify-between bg-slate-900/60 backdrop-blur-md z-10">
        <div className="flex items-center gap-4">
          <Link
            to={`/projects/${projectId}`}
            className="p-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition-colors flex items-center gap-1.5 text-xs font-semibold"
          >
            <ArrowLeft className="w-4 h-4" />
            <span className="hidden sm:inline">Back to Project</span>
          </Link>
          <div className="h-4 w-px bg-slate-800" />
          <div className="flex items-center gap-2">
            <GitBranch className="w-5 h-5 text-indigo-400" />
            <h1 className="text-sm font-bold text-white tracking-tight">Dependency DAG Graph</h1>
          </div>
        </div>

        <div className="flex items-center gap-3 text-xs text-slate-400">
          {criticalPathInfo.taskIds.length > 0 && (
            <button
              type="button"
              onClick={() => {
                const nextState = !highlightCriticalPath
                setHighlightCriticalPath(nextState)
                layoutAndSetGraph(rawNodes, rawEdges, criticalPathInfo, nextState)
              }}
              className={`px-3 py-1.5 rounded-lg border text-xs font-semibold flex items-center gap-1.5 transition-all cursor-pointer ${
                highlightCriticalPath
                  ? 'bg-amber-500/20 text-amber-300 border-amber-500/40 shadow-sm shadow-amber-500/20'
                  : 'bg-slate-800 text-slate-400 border-slate-700 hover:text-slate-200'
              }`}
              title="Toggle Critical Path Highlighting"
            >
              <Flame className={`w-3.5 h-3.5 ${highlightCriticalPath ? 'text-amber-400 fill-amber-400 animate-pulse' : 'text-slate-400'}`} />
              <span>Critical Path ({criticalPathInfo.duration}h)</span>
              <span className={`text-[10px] px-1 py-0.2 rounded font-mono ${highlightCriticalPath ? 'bg-amber-500/30 text-amber-200' : 'bg-slate-700 text-slate-300'}`}>
                {highlightCriticalPath ? 'ON' : 'OFF'}
              </span>
            </button>
          )}

          <div className="h-4 w-px bg-slate-800 hidden sm:block" />

          <div className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-amber-400 ring-2 ring-amber-400/30" />
            <span className="hidden md:inline">Critical Path</span>
          </div>

          <div className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-rose-500 animate-pulse" />
            <span className="hidden sm:inline">BLOCKS</span>
          </div>
          <div className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-indigo-500" />
            <span className="hidden sm:inline">RELATES_TO</span>
          </div>
        </div>
      </div>

      {/* Main Canvas Area */}
      <div className="flex-1 relative flex overflow-hidden">
        {loading && (
          <div className="absolute inset-0 flex flex-col items-center justify-center bg-slate-950/80 z-20 space-y-2">
            <Activity className="w-6 h-6 animate-spin text-indigo-500" />
            <p className="text-xs text-slate-400">Rendering interactive graph topology...</p>
          </div>
        )}

        {error && (
          <div className="m-6 p-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 text-xs flex items-center gap-2">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {!loading && !error && rawNodes.length === 0 ? (
          <div className="flex-1 flex flex-col items-center justify-center p-8 text-center text-slate-400 space-y-3">
            <div className="w-12 h-12 rounded-2xl bg-slate-900 border border-slate-800 flex items-center justify-center text-slate-500">
              <Layers className="w-6 h-6" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-slate-200">No Tasks in Project</h3>
              <p className="text-xs text-slate-500 max-w-sm mt-1">
                Add tasks and dependencies to this project to visualize its dependency graph and critical blockers.
              </p>
            </div>
            <Link
              to={`/projects/${projectId}`}
              className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-semibold transition-colors"
            >
              Go to Project Tasks
            </Link>
          </div>
        ) : (
          <div className="flex-1 h-full w-full">
            <ReactFlow
              nodes={nodes}
              edges={edges}
              onNodesChange={onNodesChange}
              onEdgesChange={onEdgesChange}
              onNodeClick={onNodeClick}
              onPaneClick={onPaneClick}
              nodeTypes={nodeTypes}
              fitView
              minZoom={0.2}
              maxZoom={2}
            >
              <Background color="#1e293b" gap={20} size={1} />
              <Controls className="!bg-slate-900 !border-slate-800 !fill-slate-400" />
              <MiniMap
                nodeColor={(n) => {
                  if (n.data?.status === 'DONE') return '#10b981'
                  if (n.data?.status === 'BLOCKED') return '#f43f5e'
                  if (n.data?.status === 'IN_PROGRESS') return '#3b82f6'
                  return '#64748b'
                }}
                className="!bg-slate-900/90 !border-slate-800 rounded-xl overflow-hidden"
              />
            </ReactFlow>
          </div>
        )}

        {/* Selected Task Details Panel */}
        {selectedTask && (
          <TaskDetailsPanel
            taskNode={selectedTask}
            allNodes={rawNodes}
            allEdges={rawEdges}
            cachedRiskData={cachedRisks}
            onClose={() => setSelectedTask(null)}
          />
        )}
      </div>
    </div>
  )
}
