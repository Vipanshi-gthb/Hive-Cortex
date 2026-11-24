package com.hivecortex.repository;

import com.hivecortex.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID>, JpaSpecificationExecutor<Task> {

    List<Task> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<Task> findByProjectIdAndEpicIdOrderByCreatedAtDesc(UUID projectId, UUID epicId);

    List<Task> findByProjectIdAndSprintIdOrderByCreatedAtDesc(UUID projectId, UUID sprintId);

    List<Task> findByProjectIdAndMilestoneIdOrderByCreatedAtDesc(UUID projectId, UUID milestoneId);

    Optional<Task> findByIdAndProjectId(UUID id, UUID projectId);
}
