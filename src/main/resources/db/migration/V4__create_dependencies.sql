CREATE TABLE IF NOT EXISTS job_dependencies (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES workflows(id) ON DELETE CASCADE,
    job_id BIGINT NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    depends_on_job_id BIGINT NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    UNIQUE (job_id, depends_on_job_id)
);

CREATE INDEX IF NOT EXISTS idx_dependencies_workflow_id ON job_dependencies (workflow_id);
CREATE INDEX IF NOT EXISTS idx_dependencies_job_id ON job_dependencies (job_id);
