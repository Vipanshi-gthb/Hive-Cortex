package com.hivecortex.repository;

import com.hivecortex.entity.ProjectBaseline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectBaselineRepository extends JpaRepository<ProjectBaseline, UUID> {

    List<ProjectBaseline> findByProjectIdOrderByCapturedAtDesc(UUID projectId);

    Optional<ProjectBaseline> findFirstByProjectIdOrderByCapturedAtAsc(UUID projectId);

    Optional<ProjectBaseline> findFirstByProjectIdOrderByCapturedAtDesc(UUID projectId);
}
