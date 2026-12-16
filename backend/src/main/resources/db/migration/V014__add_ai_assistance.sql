ALTER TABLE organizations ADD COLUMN ai_enabled BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO permissions (code, description)
VALUES ('ai:use', 'Use optional AI drafting assistance'), ('ai:configure', 'Enable or disable AI drafting for the organization')
ON CONFLICT (code) DO NOTHING;

CREATE TABLE ai_generation_requests (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    operation VARCHAR(32) NOT NULL,
    provider VARCHAR(80) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_ai_requests_org_created ON ai_generation_requests(organization_id, created_at DESC);

CREATE TABLE ai_usage_records (
    id UUID PRIMARY KEY,
    request_id UUID NOT NULL UNIQUE REFERENCES ai_generation_requests(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    input_tokens INTEGER NOT NULL DEFAULT 0,
    output_tokens INTEGER NOT NULL DEFAULT 0,
    estimated_cost NUMERIC(12,6) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_ai_usage_org_created ON ai_usage_records(organization_id, created_at DESC);
