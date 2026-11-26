CREATE TABLE project_baselines (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    snapshot_name VARCHAR(255) NOT NULL,
    baseline_task_count INT NOT NULL DEFAULT 0,
    baseline_total_estimate_hours DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    captured_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    created_by UUID,
    CONSTRAINT fk_project_baselines_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_project_baselines_user FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_project_baselines_project_id ON project_baselines(project_id);
