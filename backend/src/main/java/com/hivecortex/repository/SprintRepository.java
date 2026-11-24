package com.hivecortex.repository;

import com.hivecortex.entity.Sprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, UUID> {

    List<Sprint> findByProjectIdOrderByCreatedAtAsc(UUID projectId);

    Optional<Sprint> findByIdAndProjectId(UUID id, UUID projectId);
}
