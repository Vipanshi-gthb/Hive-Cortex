-- PROMPT 038 & 039: Meeting Transcript Extraction and Change Review
-- ARCHITECTURE.md §4.2 meetings and meeting_extracted_changes tables

CREATE TABLE meetings (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    raw_transcript TEXT NOT NULL,
    summary TEXT,
    created_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    processed_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_meetings_project_id ON meetings(project_id);

CREATE TABLE meeting_extracted_changes (
    id UUID PRIMARY KEY,
    meeting_id UUID NOT NULL REFERENCES meetings(id) ON DELETE CASCADE,
    change_type VARCHAR(50) NOT NULL,
    human_summary VARCHAR(500) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    resolution_note TEXT,
    applied_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX idx_meeting_changes_meeting_id ON meeting_extracted_changes(meeting_id);
CREATE INDEX idx_meeting_changes_status ON meeting_extracted_changes(status);
