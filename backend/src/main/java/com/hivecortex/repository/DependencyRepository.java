package com.hivecortex.repository;

import com.hivecortex.entity.Dependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DependencyRepository extends JpaRepository<Dependency, UUID> {

    List<Dependency> findBySourceTaskId(UUID sourceTaskId);

    List<Dependency> findByTargetTaskId(UUID targetTaskId);

    @Query("SELECT d FROM Dependency d WHERE d.sourceTask.id = :taskId OR d.targetTask.id = :taskId")
    List<Dependency> findAllByTaskId(@Param("taskId") UUID taskId);

    Optional<Dependency> findBySourceTaskIdAndTargetTaskId(UUID sourceTaskId, UUID targetTaskId);

    boolean existsBySourceTaskIdAndTargetTaskId(UUID sourceTaskId, UUID targetTaskId);

    @Query("SELECT d FROM Dependency d WHERE d.sourceTask.project.id = :projectId")
    List<Dependency> findAllByProjectId(@Param("projectId") UUID projectId);

    void deleteBySourceTaskIdOrTargetTaskId(UUID sourceTaskId, UUID targetTaskId);
}
