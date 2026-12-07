package com.hivecortex.repository;

import com.hivecortex.entity.MeetingExtractedChange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MeetingExtractedChangeRepository extends JpaRepository<MeetingExtractedChange, UUID> {
    List<MeetingExtractedChange> findByMeetingId(UUID meetingId);
}
