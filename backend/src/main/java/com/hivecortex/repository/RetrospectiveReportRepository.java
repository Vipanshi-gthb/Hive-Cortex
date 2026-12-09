package com.hivecortex.repository;

import com.hivecortex.entity.RetrospectiveReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RetrospectiveReportRepository extends JpaRepository<RetrospectiveReportEntity, UUID> {
    List<RetrospectiveReportEntity> findByProjectIdOrderByGeneratedAtDesc(UUID projectId);
}
