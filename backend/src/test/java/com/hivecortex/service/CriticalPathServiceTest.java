package com.hivecortex.service;

import com.hivecortex.dto.CriticalPathResult;
import com.hivecortex.dto.GraphEdgeDto;
import com.hivecortex.dto.GraphNodeDto;
import com.hivecortex.entity.DependencyType;
import com.hivecortex.entity.TaskPriority;
import com.hivecortex.entity.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CriticalPathServiceTest {

    private CriticalPathService criticalPathService;

    @BeforeEach
    void setUp() {
        criticalPathService = new CriticalPathService();
    }

    private GraphNodeDto createNode(UUID id, String title, Double estimateHours) {
        GraphNodeDto node = new GraphNodeDto();
        node.setId(id);
        node.setTitle(title);
        node.setStatus(TaskStatus.TODO);
        node.setPriority(TaskPriority.MEDIUM);
        node.setEstimateHours(estimateHours);
        return node;
    }

    private GraphEdgeDto createEdge(UUID edgeId, UUID sourceId, UUID targetId) {
        return new GraphEdgeDto(edgeId, sourceId, targetId, DependencyType.BLOCKS);
    }

    @Test
    @DisplayName("Empty graph returns empty path and 0.0 duration")
    void emptyGraphReturnsEmptyPath() {
        CriticalPathResult result = criticalPathService.calculateCriticalPath(Collections.emptyList(), Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.getPathTaskIds().isEmpty());
        assertTrue(result.getPathEdgeIds().isEmpty());
        assertEquals(0.0, result.getTotalDuration(), 0.001);
    }

    @Test
    @DisplayName("Single task graph returns single task with no edges")
    void singleTaskGraphReturnsSingleTask() {
        UUID taskId = UUID.randomUUID();
        GraphNodeDto node = createNode(taskId, "Sole Task", 6.5);

        CriticalPathResult result = criticalPathService.calculateCriticalPath(List.of(node), Collections.emptyList());
        assertEquals(1, result.getPathTaskIds().size());
        assertEquals(taskId, result.getPathTaskIds().get(0));
        assertTrue(result.getPathEdgeIds().isEmpty());
        assertEquals(6.5, result.getTotalDuration(), 0.001);
    }

    @Test
    @DisplayName("Linear chain computes exact sum of node estimates")
    void linearChainComputesExactSum() {
        UUID t1 = UUID.randomUUID();
        UUID t2 = UUID.randomUUID();
        UUID t3 = UUID.randomUUID();

        GraphNodeDto node1 = createNode(t1, "Task 1", 4.0);
        GraphNodeDto node2 = createNode(t2, "Task 2", 6.0);
        GraphNodeDto node3 = createNode(t3, "Task 3", 8.0);

        UUID e1 = UUID.randomUUID();
        UUID e2 = UUID.randomUUID();
        GraphEdgeDto edge1 = createEdge(e1, t1, t2);
        GraphEdgeDto edge2 = createEdge(e2, t2, t3);

        CriticalPathResult result = criticalPathService.calculateCriticalPath(
                Arrays.asList(node1, node2, node3),
                Arrays.asList(edge1, edge2)
        );

        assertEquals(List.of(t1, t2, t3), result.getPathTaskIds());
        assertEquals(List.of(e1, e2), result.getPathEdgeIds());
        assertEquals(18.0, result.getTotalDuration(), 0.001);
    }

    @Test
    @DisplayName("Branching diamond DAG selects path with maximum cumulative estimate")
    void branchingDiamondDagSelectsLongestDurationPath() {
        // A(4) -> B(8) -> D(5) = 17 hrs
        // A(4) -> C(3) -> D(5) = 12 hrs
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        UUID d = UUID.randomUUID();

        GraphNodeDto nodeA = createNode(a, "Task A", 4.0);
        GraphNodeDto nodeB = createNode(b, "Task B", 8.0);
        GraphNodeDto nodeC = createNode(c, "Task C", 3.0);
        GraphNodeDto nodeD = createNode(d, "Task D", 5.0);

        UUID eAB = UUID.randomUUID();
        UUID eAC = UUID.randomUUID();
        UUID eBD = UUID.randomUUID();
        UUID eCD = UUID.randomUUID();

        GraphEdgeDto edgeAB = createEdge(eAB, a, b);
        GraphEdgeDto edgeAC = createEdge(eAC, a, c);
        GraphEdgeDto edgeBD = createEdge(eBD, b, d);
        GraphEdgeDto edgeCD = createEdge(eCD, c, d);

        CriticalPathResult result = criticalPathService.calculateCriticalPath(
                Arrays.asList(nodeA, nodeB, nodeC, nodeD),
                Arrays.asList(edgeAB, edgeAC, edgeBD, edgeCD)
        );

        // Longest path is A -> B -> D
        assertEquals(List.of(a, b, d), result.getPathTaskIds());
        assertEquals(List.of(eAB, eBD), result.getPathEdgeIds());
        assertEquals(17.0, result.getTotalDuration(), 0.001);
    }

    @Test
    @DisplayName("Disconnected components correctly identify global critical path")
    void disconnectedComponentsIdentifiesGlobalCriticalPath() {
        // Component 1: T1(2) -> T2(3) = 5
        UUID t1 = UUID.randomUUID();
        UUID t2 = UUID.randomUUID();
        GraphNodeDto node1 = createNode(t1, "C1-1", 2.0);
        GraphNodeDto node2 = createNode(t2, "C1-2", 3.0);
        UUID e1 = UUID.randomUUID();
        GraphEdgeDto edge1 = createEdge(e1, t1, t2);

        // Component 2: T3(10) -> T4(15) = 25
        UUID t3 = UUID.randomUUID();
        UUID t4 = UUID.randomUUID();
        GraphNodeDto node3 = createNode(t3, "C2-1", 10.0);
        GraphNodeDto node4 = createNode(t4, "C2-2", 15.0);
        UUID e2 = UUID.randomUUID();
        GraphEdgeDto edge2 = createEdge(e2, t3, t4);

        CriticalPathResult result = criticalPathService.calculateCriticalPath(
                Arrays.asList(node1, node2, node3, node4),
                Arrays.asList(edge1, edge2)
        );

        assertEquals(List.of(t3, t4), result.getPathTaskIds());
        assertEquals(List.of(e2), result.getPathEdgeIds());
        assertEquals(25.0, result.getTotalDuration(), 0.001);
    }

    @Test
    @DisplayName("Tasks with missing or zero estimates default to 1.0 hour")
    void missingEstimatesDefaultTo1Hour() {
        UUID t1 = UUID.randomUUID();
        UUID t2 = UUID.randomUUID();

        // null estimate and zero estimate
        GraphNodeDto node1 = createNode(t1, "T1", null);
        GraphNodeDto node2 = createNode(t2, "T2", 0.0);

        UUID e1 = UUID.randomUUID();
        GraphEdgeDto edge1 = createEdge(e1, t1, t2);

        CriticalPathResult result = criticalPathService.calculateCriticalPath(
                Arrays.asList(node1, node2),
                List.of(edge1)
        );

        assertEquals(List.of(t1, t2), result.getPathTaskIds());
        assertEquals(List.of(e1), result.getPathEdgeIds());
        assertEquals(2.0, result.getTotalDuration(), 0.001);
    }
}
