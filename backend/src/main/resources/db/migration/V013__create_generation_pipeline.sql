CREATE TABLE documents (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    document_type_id UUID NOT NULL,
    template_id UUID NOT NULL,
    template_version_no INTEGER NOT NULL,
    document_number VARCHAR(120),
    state VARCHAR(30) NOT NULL CHECK (state IN ('GENERATED','DRAFT','FINALIZED','VOIDED')),
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_documents_id_org UNIQUE (id, organization_id),
    CONSTRAINT fk_documents_type_org FOREIGN KEY (document_type_id, organization_id)
        REFERENCES document_types(id, organization_id),
    CONSTRAINT fk_documents_template_version FOREIGN KEY (template_id, template_version_no)
        REFERENCES template_versions(template_id, version_no)
);
CREATE UNIQUE INDEX uq_documents_number ON documents(organization_id, document_type_id, document_number) WHERE document_number IS NOT NULL;
CREATE INDEX idx_documents_workspace_state ON documents(workspace_id, state, created_at DESC);

CREATE TABLE document_versions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    document_id UUID NOT NULL,
    version_no INTEGER NOT NULL CHECK (version_no > 0),
    content JSONB NOT NULL,
    field_values JSONB NOT NULL,
    content_hash CHAR(64) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_document_version UNIQUE (document_id, version_no),
    CONSTRAINT fk_document_version_document FOREIGN KEY (document_id, organization_id)
        REFERENCES documents(id, organization_id) ON DELETE CASCADE
);

CREATE TABLE generation_jobs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    document_type_id UUID NOT NULL,
    template_id UUID NOT NULL,
    template_version_no INTEGER NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    idempotency_key VARCHAR(128),
    status VARCHAR(20) NOT NULL CHECK (status IN ('QUEUED','RUNNING','SUCCEEDED','FAILED')),
    input_values JSONB NOT NULL,
    result JSONB,
    error_code VARCHAR(40),
    error_message VARCHAR(1000),
    retry_count INTEGER NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,
    CONSTRAINT fk_generation_job_type_org FOREIGN KEY (document_type_id, organization_id)
        REFERENCES document_types(id, organization_id),
    CONSTRAINT fk_generation_job_template_version FOREIGN KEY (template_id, template_version_no)
        REFERENCES template_versions(template_id, version_no)
);
CREATE INDEX idx_generation_jobs_workspace ON generation_jobs(workspace_id, created_by, created_at DESC);

CREATE TABLE generation_errors (
    id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES generation_jobs(id) ON DELETE CASCADE,
    error_code VARCHAR(40) NOT NULL,
    error_path VARCHAR(500),
    message VARCHAR(1000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE idempotency_keys (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    response_status INTEGER,
    response JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_idempotency_scope UNIQUE (organization_id, workspace_id, idempotency_key)
);
CREATE INDEX idx_idempotency_expiry ON idempotency_keys(expires_at);

CREATE TABLE numbering_sequences (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    document_type_id UUID NOT NULL,
    period_key VARCHAR(20) NOT NULL,
    last_value BIGINT NOT NULL DEFAULT 0 CHECK (last_value >= 0),
    CONSTRAINT uq_numbering_sequence UNIQUE (document_type_id, period_key),
    CONSTRAINT fk_numbering_type_org FOREIGN KEY (document_type_id, organization_id)
        REFERENCES document_types(id, organization_id) ON DELETE CASCADE
);

INSERT INTO permissions(code, description) VALUES
    ('generate:run', 'Validate and generate documents')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, 'generate:run' FROM workspace_roles r WHERE r.name IN ('ADMIN','MEMBER')
ON CONFLICT DO NOTHING;
