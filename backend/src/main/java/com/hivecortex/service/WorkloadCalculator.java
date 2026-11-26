package com.hivecortex.service;

import com.hivecortex.dto.MemberWorkloadDto;
import com.hivecortex.dto.WorkloadAnalysisResponse;

import java.util.*;

/**
 * Pure, deterministic calculation utility for Workload Analysis.
 *
 * <p>Threshold Definitions:</p>
 * <ul>
 *   <li><b>OVERLOADED:</b> Active Tasks >= 5 OR Estimated Hours >= 30.0</li>
 *   <li><b>UNDERUTILIZED:</b> Active Tasks <= 1 AND Estimated Hours <= 5.0 (and member is not overloaded)</li>
 *   <li><b>BALANCED:</b> All other workloads between underutilized and overloaded.</li>
 * </ul>
 *
 * <p>Imbalance Metric:</p>
 * <pre>
 *   workloadImbalanceRatio = (overloadedCount + underutilizedCount) / totalMembers
 * </pre>
 */
public class WorkloadCalculator {

    public static final long OVERLOAD_TASK_COUNT = 5L;
    public static final double OVERLOAD_HOURS = 30.0;

    public static final long UNDERUTILIZED_TASK_COUNT = 1L;
    public static final double UNDERUTILIZED_HOURS = 5.0;

    public record MemberRawWorkload(
            UUID userId,
            String fullName,
            String email,
            String projectRole,
            long activeTasksCount,
            double totalEstimatedHours
    ) {}

    public static WorkloadAnalysisResponse calculate(
            UUID projectId,
            String projectName,
            List<MemberRawWorkload> rawMembers
    ) {
        int totalMembers = rawMembers.size();
        if (totalMembers == 0) {
            Map<String, Object> thresholds = getThresholdsMap();
            return new WorkloadAnalysisResponse(
                    projectId,
                    projectName,
                    0,
                    0,
                    0,
                    0,
                    0.0,
                    thresholds,
                    Collections.emptyList()
            );
        }

        int overloadedCount = 0;
        int underutilizedCount = 0;
        int balancedCount = 0;

        List<MemberWorkloadDto> memberDtos = new ArrayList<>(totalMembers);

        for (MemberRawWorkload m : rawMembers) {
            String status = determineStatus(m.activeTasksCount(), m.totalEstimatedHours());
            if ("OVERLOADED".equals(status)) {
                overloadedCount++;
            } else if ("UNDERUTILIZED".equals(status)) {
                underutilizedCount++;
            } else {
                balancedCount++;
            }

            memberDtos.add(new MemberWorkloadDto(
                    m.userId(),
                    m.fullName(),
                    m.email(),
                    m.projectRole(),
                    m.activeTasksCount(),
                    roundToTwoDecimals(m.totalEstimatedHours()),
                    status
            ));
        }

        double imbalanceRatio = (double) (overloadedCount + underutilizedCount) / totalMembers;
        imbalanceRatio = roundToTwoDecimals(imbalanceRatio);

        return new WorkloadAnalysisResponse(
                projectId,
                projectName,
                totalMembers,
                overloadedCount,
                balancedCount,
                underutilizedCount,
                imbalanceRatio,
                getThresholdsMap(),
                memberDtos
        );
    }

    public static String determineStatus(long activeTasks, double estimatedHours) {
        if (activeTasks >= OVERLOAD_TASK_COUNT || estimatedHours >= OVERLOAD_HOURS) {
            return "OVERLOADED";
        }
        if (activeTasks <= UNDERUTILIZED_TASK_COUNT && estimatedHours <= UNDERUTILIZED_HOURS) {
            return "UNDERUTILIZED";
        }
        return "BALANCED";
    }

    private static Map<String, Object> getThresholdsMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("overloadTaskThreshold", OVERLOAD_TASK_COUNT);
        map.put("overloadHoursThreshold", OVERLOAD_HOURS);
        map.put("underutilizedTaskThreshold", UNDERUTILIZED_TASK_COUNT);
        map.put("underutilizedHoursThreshold", UNDERUTILIZED_HOURS);
        return map;
    }

    private static double roundToTwoDecimals(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
