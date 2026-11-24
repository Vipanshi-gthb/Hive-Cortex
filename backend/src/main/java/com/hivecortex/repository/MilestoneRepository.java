package com.hivecortex.repository;

import com.hivecortex.entity.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MilestoneRepository extends JpaRepository<Milestone, UUID> {

    List<Milestone> findByProjectIdOrderByCreatedAtAsc(UUID projectId);

    Optional<Milestone> findByIdAndProjectId(UUID id, UUID projectId);
}
