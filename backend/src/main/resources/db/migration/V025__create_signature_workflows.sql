ALTER TABLE documents DROP CONSTRAINT IF EXISTS ck_documents_state;
ALTER TABLE documents ADD CONSTRAINT ck_documents_state
    CHECK (state IN ('GENERATED','DRAFT','APPROVAL_PENDING','CHANGES_REQUESTED','REJECTED','FINALIZED','SIGNATURE_PENDING','SIGNED','VOIDED'));

CREATE TABLE signature_requests (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    document_id UUID NOT NULL,
    document_version_no INTEGER NOT NULL,
    content_hash CHAR(64) NOT NULL,
    signature_level VARCHAR(24) NOT NULL CHECK (signature_level IN ('CAPTURED_IMAGE','ELECTRONIC')),
    consent_statement VARCHAR(2000) NOT NULL,
    signing_ordered BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','SIGNED','DECLINED','VOIDED')),
    requested_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (document_id, organization_id) REFERENCES documents(id, organization_id) ON DELETE CASCADE,
    UNIQUE (document_id, document_version_no)
);
CREATE INDEX ix_signature_requests_workspace ON signature_requests(workspace_id,status,created_at DESC);

CREATE TABLE signature_evidence (
    id UUID PRIMARY KEY,
    request_id UUID NOT NULL REFERENCES signature_requests(id) ON DELETE CASCADE,
    signer_id UUID NOT NULL REFERENCES users(id),
    signer_order INTEGER NOT NULL CHECK (signer_order > 0),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','SIGNED','DECLINED','SKIPPED')),
    consent_text VARCHAR(2000),
    signature_image BYTEA,
    signed_content_hash CHAR(64),
    signed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (request_id, signer_id),
    UNIQUE (request_id, signer_order)
);
CREATE INDEX ix_signature_evidence_signer ON signature_evidence(signer_id,status,request_id);

INSERT INTO permissions(code,description) VALUES
    ('signature:configure','Configure signature requests'),
    ('signature:request','Request signatures'),
    ('signature:sign','Sign assigned documents')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id,permission_code)
SELECT id,'signature:configure' FROM workspace_roles WHERE name='ADMIN' ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id,permission_code)
SELECT id,'signature:request' FROM workspace_roles WHERE name IN ('ADMIN','MEMBER') ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id,permission_code)
SELECT id,'signature:sign' FROM workspace_roles WHERE name IN ('ADMIN','MEMBER') ON CONFLICT DO NOTHING;
