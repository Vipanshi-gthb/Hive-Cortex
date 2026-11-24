package com.hivecortex.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

class GraphCycleDetectorTest {

    @Test
    @DisplayName("Self dependency A -> A is detected as a cycle")
    void detectsSelfLoop() {
        UUID a = UUID.randomUUID();
        Map<UUID, Set<UUID>> adj = new HashMap<>();

        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(adj, a, a);

        assertThat(cycle).isPresent();
        assertThat(cycle.get()).containsExactly(a, a);
    }

    @Test
    @DisplayName("Adding edge in DAG without cycles succeeds")
    void noCycleInSimpleDAG() {
        // A -> B -> C. Now add A -> C
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();

        Map<UUID, Set<UUID>> adj = new HashMap<>();
        adj.computeIfAbsent(a, k -> new HashSet<>()).add(b);
        adj.computeIfAbsent(b, k -> new HashSet<>()).add(c);

        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(adj, a, c);

        assertThat(cycle).isEmpty();
    }

    @Test
    @DisplayName("Direct 2-node cycle: A -> B already exists, candidate B -> A detects cycle")
    void detectsDirectCycle() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();

        Map<UUID, Set<UUID>> adj = new HashMap<>();
        adj.computeIfAbsent(a, k -> new HashSet<>()).add(b);

        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(adj, b, a);

        assertThat(cycle).isPresent();
        assertThat(cycle.get()).containsExactly(b, a, b);
    }

    @Test
    @DisplayName("3-node chain A -> B -> C, candidate C -> A detects cycle A -> B -> C -> A")
    void detects3NodeChainCycle() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();

        Map<UUID, Set<UUID>> adj = new HashMap<>();
        adj.computeIfAbsent(a, k -> new HashSet<>()).add(b);
        adj.computeIfAbsent(b, k -> new HashSet<>()).add(c);

        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(adj, c, a);

        assertThat(cycle).isPresent();
        assertThat(cycle.get()).containsExactly(c, a, b, c);
    }

    @Test
    @DisplayName("Complex diamond graph A -> B -> D, A -> C -> D, adding D -> A detects cycle")
    void detectsCycleInDiamondGraph() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        UUID d = UUID.randomUUID();

        Map<UUID, Set<UUID>> adj = new HashMap<>();
        adj.computeIfAbsent(a, k -> new HashSet<>()).addAll(List.of(b, c));
        adj.computeIfAbsent(b, k -> new HashSet<>()).add(d);
        adj.computeIfAbsent(c, k -> new HashSet<>()).add(d);

        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(adj, d, a);

        assertThat(cycle).isPresent();
        assertThat(cycle.get().get(0)).isEqualTo(d);
        assertThat(cycle.get().get(cycle.get().size() - 1)).isEqualTo(d);
    }

    @Test
    @DisplayName("Disconnected components: adding edge between components without cycle succeeds")
    void crossComponentEdgeNoCycle() {
        // Comp 1: A -> B
        // Comp 2: C -> D
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        UUID d = UUID.randomUUID();

        Map<UUID, Set<UUID>> adj = new HashMap<>();
        adj.computeIfAbsent(a, k -> new HashSet<>()).add(b);
        adj.computeIfAbsent(c, k -> new HashSet<>()).add(d);

        // Add B -> C
        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(adj, b, c);
        assertThat(cycle).isEmpty();
    }
}
