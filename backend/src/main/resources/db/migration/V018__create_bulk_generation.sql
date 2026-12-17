CREATE TABLE bulk_jobs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    document_type_id UUID NOT NULL,
    template_id UUID NOT NULL,
    template_version_no INTEGER,
    created_by UUID NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL CHECK (status IN ('MAPPING_REQUIRED','READY','RUNNING','CANCEL_REQUESTED','SUCCEEDED','PARTIAL','FAILED','CANCELLED')),
    mapping JSONB,
    total_rows INTEGER NOT NULL DEFAULT 0,
    completed_rows INTEGER NOT NULL DEFAULT 0,
    failed_rows INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_bulk_job_type_org FOREIGN KEY (document_type_id, organization_id) REFERENCES document_types(id, organization_id),
    CONSTRAINT fk_bulk_job_template_org FOREIGN KEY (template_id, organization_id) REFERENCES templates(id, organization_id)
);

CREATE TABLE bulk_job_records (
    id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES bulk_jobs(id) ON DELETE CASCADE,
    row_number INTEGER NOT NULL,
    raw_data JSONB NOT NULL,
    mapped_values JSONB,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','SUCCEEDED','FAILED','SKIPPED')),
    attempt_count INTEGER NOT NULL DEFAULT 0 CHECK (attempt_count >= 0),
    error_message VARCHAR(1000),
    generated_document_id UUID REFERENCES documents(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (job_id, row_number)
);
CREATE INDEX ix_bulk_job_records_status ON bulk_job_records(job_id, status, row_number);
CREATE INDEX ix_bulk_jobs_workspace ON bulk_jobs(workspace_id, created_at DESC);
