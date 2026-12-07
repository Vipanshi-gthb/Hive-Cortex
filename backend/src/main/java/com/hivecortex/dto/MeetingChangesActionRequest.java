package com.hivecortex.dto;

import java.util.List;
import java.util.UUID;

public class MeetingChangesActionRequest {

    private List<UUID> changeIds;

    public MeetingChangesActionRequest() {
    }

    public MeetingChangesActionRequest(List<UUID> changeIds) {
        this.changeIds = changeIds;
    }

    public List<UUID> getChangeIds() {
        return changeIds;
    }

    public void setChangeIds(List<UUID> changeIds) {
        this.changeIds = changeIds;
    }
}
