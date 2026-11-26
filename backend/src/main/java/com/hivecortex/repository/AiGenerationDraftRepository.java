package com.hivecortex.repository;

import com.hivecortex.entity.AiGenerationDraft;
import com.hivecortex.entity.DraftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AiGenerationDraftRepository extends JpaRepository<AiGenerationDraft, UUID> {

    List<AiGenerationDraft> findByCreatedByIdOrderByCreatedAtDesc(UUID userId);

    List<AiGenerationDraft> findByStatus(DraftStatus status);
}
