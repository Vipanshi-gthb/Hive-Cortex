package com.hivecortex.service;

import java.util.*;

/**
 * Pure, isolated graph cycle detection utility for directed task dependencies.
 * Capable of detecting if adding a directed edge (source -> target) creates a cycle
 * in an existing directed graph.
 */
public class GraphCycleDetector {

    /**
     * Checks if adding an edge from source to target would create a cycle.
     * In a directed graph, adding edge source -> target creates a cycle IF AND ONLY IF
     * there is already a directed path from target to source (or source == target).
     *
     * @param adjacencyList Map of task UUID to set/list of tasks it points to (source -> targets).
     * @param candidateSource The proposed source task ID
     * @param candidateTarget The proposed target task ID
     * @return Optional containing the cycle path if a cycle is detected, or empty Optional if safe.
     */
    public static Optional<List<UUID>> detectCycleOnAddEdge(
            Map<UUID, Set<UUID>> adjacencyList,
            UUID candidateSource,
            UUID candidateTarget
    ) {
        // Self-loop
        if (candidateSource.equals(candidateTarget)) {
            return Optional.of(List.of(candidateSource, candidateTarget));
        }

        // We need to check if there is an existing path from candidateTarget to candidateSource
        // Using DFS with path tracking
        Deque<UUID> currentPath = new ArrayDeque<>();
        Set<UUID> visited = new HashSet<>();

        if (findPathDfs(adjacencyList, candidateTarget, candidateSource, visited, currentPath)) {
            // Path found from target -> ... -> source.
            // With proposed edge source -> target, cycle is: source -> target -> ... -> source.
            List<UUID> cycle = new ArrayList<>();
            cycle.add(candidateSource);
            cycle.addAll(currentPath);
            return Optional.of(cycle);
        }

        return Optional.empty();
    }

    private static boolean findPathDfs(
            Map<UUID, Set<UUID>> adj,
            UUID current,
            UUID destination,
            Set<UUID> visited,
            Deque<UUID> path
    ) {
        visited.add(current);
        path.addLast(current);

        if (current.equals(destination)) {
            return true;
        }

        Set<UUID> neighbors = adj.getOrDefault(current, Collections.emptySet());
        for (UUID neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                if (findPathDfs(adj, neighbor, destination, visited, path)) {
                    return true;
                }
            }
        }

        path.removeLast();
        return false;
    }

    /**
     * General cycle detection for an entire graph using standard 3-color DFS (WHITE, GRAY, BLACK).
     */
    public static boolean hasAnyCycle(Map<UUID, Set<UUID>> adj) {
        Set<UUID> visited = new HashSet<>();
        Set<UUID> visiting = new HashSet<>();

        for (UUID node : adj.keySet()) {
            if (!visited.contains(node)) {
                if (dfsHasCycle(adj, node, visited, visiting)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dfsHasCycle(
            Map<UUID, Set<UUID>> adj,
            UUID node,
            Set<UUID> visited,
            Set<UUID> visiting
    ) {
        visiting.add(node);

        for (UUID neighbor : adj.getOrDefault(node, Collections.emptySet())) {
            if (visiting.contains(neighbor)) {
                return true; // Back-edge found -> cycle!
            }
            if (!visited.contains(neighbor)) {
                if (dfsHasCycle(adj, neighbor, visited, visiting)) {
                    return true;
                }
            }
        }

        visiting.remove(node);
        visited.add(node);
        return false;
    }
}
