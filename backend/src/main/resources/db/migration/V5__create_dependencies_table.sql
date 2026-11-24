-- PROMPT 018: Task Dependencies
-- ARCHITECTURE.md §4.2 dependencies table

CREATE TABLE dependencies (
    id UUID PRIMARY KEY,
    source_task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    target_task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uq_dependencies_source_target UNIQUE (source_task_id, target_task_id)
);

CREATE INDEX idx_dependencies_source_task_id ON dependencies(source_task_id);
CREATE INDEX idx_dependencies_target_task_id ON dependencies(target_task_id);
