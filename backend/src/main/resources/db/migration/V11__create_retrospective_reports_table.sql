-- PROMPT 042: Retrospective Reports History Persistence
CREATE TABLE retrospective_reports (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    sprint_id UUID REFERENCES sprints(id) ON DELETE SET NULL,
    scope_label VARCHAR(255) NOT NULL,
    sufficient_data BOOLEAN NOT NULL,
    report_payload TEXT NOT NULL,
    generated_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    generated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_retrospective_reports_project_id ON retrospective_reports(project_id);
CREATE INDEX idx_retrospective_reports_sprint_id ON retrospective_reports(sprint_id);
