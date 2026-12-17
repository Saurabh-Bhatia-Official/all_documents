CREATE TABLE export_jobs (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    document_id UUID NOT NULL,
    document_version_no INTEGER NOT NULL,
    content_hash CHAR(64) NOT NULL,
    format VARCHAR(12) NOT NULL CHECK (format IN ('HTML')),
    print_settings JSONB NOT NULL DEFAULT '{}',
    status VARCHAR(12) NOT NULL CHECK (status IN ('SUCCEEDED','FAILED')),
    requested_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (document_id, organization_id) REFERENCES documents(id, organization_id) ON DELETE CASCADE
);
CREATE INDEX ix_export_jobs_document_history ON export_jobs(document_id,created_at DESC);
CREATE INDEX ix_export_jobs_workspace ON export_jobs(workspace_id,requested_by,created_at DESC);

CREATE TABLE export_files (
    id UUID PRIMARY KEY,
    export_job_id UUID NOT NULL UNIQUE REFERENCES export_jobs(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    media_type VARCHAR(100) NOT NULL,
    content BYTEA NOT NULL,
    file_size BIGINT NOT NULL CHECK (file_size >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO permissions(code,description) VALUES ('export:run','Create and download document exports') ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id,permission_code)
SELECT id,'export:run' FROM workspace_roles WHERE name IN ('ADMIN','MEMBER') ON CONFLICT DO NOTHING;
