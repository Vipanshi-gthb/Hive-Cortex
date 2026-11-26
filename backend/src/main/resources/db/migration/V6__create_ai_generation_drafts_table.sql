-- PROMPT 025: AI Project Builder Staging
-- ARCHITECTURE.md §4.2 ai_generation_drafts table

CREATE TABLE ai_generation_drafts (
    id UUID PRIMARY KEY,
    project_id UUID REFERENCES projects(id) ON DELETE CASCADE,
    prompt_text TEXT NOT NULL,
    generated_payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_ai_generation_drafts_project_id ON ai_generation_drafts(project_id);
CREATE INDEX idx_ai_generation_drafts_created_by ON ai_generation_drafts(created_by);
CREATE INDEX idx_ai_generation_drafts_status ON ai_generation_drafts(status);
