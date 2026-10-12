package com.hivecortex.repository;

import com.hivecortex.entity.Epic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EpicRepository extends JpaRepository<Epic, UUID> {

    List<Epic> findByProjectIdOrderByCreatedAtAsc(UUID projectId);

    Optional<Epic> findByIdAndProjectId(UUID id, UUID projectId);
}
