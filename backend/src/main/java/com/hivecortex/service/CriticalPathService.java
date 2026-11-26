package com.hivecortex.service;

import com.hivecortex.dto.CriticalPathResult;
import com.hivecortex.dto.GraphEdgeDto;
import com.hivecortex.dto.GraphNodeDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Deterministic Critical Path calculation through a dependency DAG.
 * Computes the longest directed path weighted by task estimate duration.
 */
@Service
public class CriticalPathService {

    private static final Logger log = LoggerFactory.getLogger(CriticalPathService.class);
    public static final double DEFAULT_ESTIMATE_HOURS = 1.0;

    /**
     * Internal representation of a directed edge.
     */
    private static class EdgeInfo {
        final UUID edgeId;
        final UUID targetId;

        EdgeInfo(UUID edgeId, UUID targetId) {
            this.edgeId = edgeId;
            this.targetId = targetId;
        }
    }

    /**
     * Calculates the critical path through the graph nodes and edges.
     *
     * @param nodes List of graph nodes
     * @param edges List of graph edges (source blocks target)
     * @return CriticalPathResult containing the list of task IDs and edge IDs on the longest path, plus total duration
     */
    public CriticalPathResult calculateCriticalPath(List<GraphNodeDto> nodes, List<GraphEdgeDto> edges) {
        if (nodes == null || nodes.isEmpty()) {
            return new CriticalPathResult(Collections.emptyList(), Collections.emptyList(), 0.0);
        }

        // Map node weights
        Map<UUID, Double> weights = new HashMap<>();
        Set<UUID> nodeIds = new HashSet<>();
        for (GraphNodeDto node : nodes) {
            UUID id = node.getId();
            nodeIds.add(id);
            double weight = (node.getEstimateHours() != null && node.getEstimateHours() > 0.0)
                    ? node.getEstimateHours()
                    : DEFAULT_ESTIMATE_HOURS;
            weights.put(id, weight);
        }

        // Build adjacency list and compute in-degrees
        Map<UUID, List<EdgeInfo>> adj = new HashMap<>();
        Map<UUID, Integer> inDegree = new HashMap<>();
        for (UUID id : nodeIds) {
            adj.put(id, new ArrayList<>());
            inDegree.put(id, 0);
        }

        if (edges != null) {
            for (GraphEdgeDto edge : edges) {
                UUID source = edge.getSourceTaskId();
                UUID target = edge.getTargetTaskId();
                // Ensure edge connects known nodes in the graph
                if (nodeIds.contains(source) && nodeIds.contains(target)) {
                    adj.get(source).add(new EdgeInfo(edge.getId(), target));
                    inDegree.put(target, inDegree.get(target) + 1);
                }
            }
        }

        // Kahn's algorithm for topological sorting
        Queue<UUID> queue = new ArrayDeque<>();
        for (UUID id : nodeIds) {
            if (inDegree.get(id) == 0) {
                queue.add(id);
            }
        }

        List<UUID> topoOrder = new ArrayList<>();
        while (!queue.isEmpty()) {
            UUID u = queue.poll();
            topoOrder.add(u);
            for (EdgeInfo edge : adj.get(u)) {
                int deg = inDegree.get(edge.targetId) - 1;
                inDegree.put(edge.targetId, deg);
                if (deg == 0) {
                    queue.add(edge.targetId);
                }
            }
        }

        // If cycle exists or nodes were skipped, fallback to append remaining nodes
        if (topoOrder.size() < nodeIds.size()) {
            log.warn("Graph contains cycle or unreachable nodes; processing remaining nodes.");
            for (UUID id : nodeIds) {
                if (!topoOrder.contains(id)) {
                    topoOrder.add(id);
                }
            }
        }

        // Dynamic programming for longest path:
        // dist[v]: longest path distance ending at v
        Map<UUID, Double> dist = new HashMap<>();
        Map<UUID, UUID> prevNode = new HashMap<>();
        Map<UUID, UUID> prevEdge = new HashMap<>();

        for (UUID id : nodeIds) {
            dist.put(id, weights.get(id));
            prevNode.put(id, null);
            prevEdge.put(id, null);
        }

        for (UUID u : topoOrder) {
            double currentDist = dist.get(u);
            for (EdgeInfo edge : adj.get(u)) {
                UUID v = edge.targetId;
                double nextDist = currentDist + weights.get(v);
                if (nextDist > dist.get(v)) {
                    dist.put(v, nextDist);
                    prevNode.put(v, u);
                    prevEdge.put(v, edge.edgeId);
                }
            }
        }

        // Find the node with the maximum distance
        UUID maxNode = null;
        double maxDist = -1.0;
        for (UUID id : nodeIds) {
            double d = dist.get(id);
            if (d > maxDist) {
                maxDist = d;
                maxNode = id;
            }
        }

        if (maxNode == null) {
            return new CriticalPathResult(Collections.emptyList(), Collections.emptyList(), 0.0);
        }

        // Reconstruct critical path from maxNode back to the start node
        LinkedList<UUID> pathTaskIds = new LinkedList<>();
        LinkedList<UUID> pathEdgeIds = new LinkedList<>();

        UUID curr = maxNode;
        while (curr != null) {
            pathTaskIds.addFirst(curr);
            UUID edgeId = prevEdge.get(curr);
            if (edgeId != null) {
                pathEdgeIds.addFirst(edgeId);
            }
            curr = prevNode.get(curr);
        }

        return new CriticalPathResult(pathTaskIds, pathEdgeIds, maxDist);
    }
}
