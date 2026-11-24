package com.hivecortex.repository;

import com.hivecortex.entity.Task;
import com.hivecortex.entity.TaskPriority;
import com.hivecortex.entity.TaskStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TaskSpecification {

    public static Specification<Task> withFilters(
            UUID projectId,
            TaskStatus status,
            TaskPriority priority,
            UUID assigneeId,
            UUID epicId,
            UUID sprintId,
            UUID milestoneId,
            String query
    ) {
        return (root, criteriaQuery, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Project scoping is mandatory
            predicates.add(builder.equal(root.get("project").get("id"), projectId));

            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }

            if (priority != null) {
                predicates.add(builder.equal(root.get("priority"), priority));
            }

            if (assigneeId != null) {
                predicates.add(builder.equal(root.get("assignee").get("id"), assigneeId));
            }

            if (epicId != null) {
                predicates.add(builder.equal(root.get("epic").get("id"), epicId));
            }

            if (sprintId != null) {
                predicates.add(builder.equal(root.get("sprint").get("id"), sprintId));
            }

            if (milestoneId != null) {
                predicates.add(builder.equal(root.get("milestone").get("id"), milestoneId));
            }

            if (query != null && !query.trim().isEmpty()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                Predicate titleLike = builder.like(builder.lower(root.get("title")), pattern);
                Predicate descLike = builder.like(builder.lower(root.get("description")), pattern);
                predicates.add(builder.or(titleLike, descLike));
            }

            criteriaQuery.orderBy(builder.desc(root.get("createdAt")));

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
