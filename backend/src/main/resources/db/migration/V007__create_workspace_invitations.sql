CREATE TABLE workspace_invitations (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    email_normalized VARCHAR(320) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    invited_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at TIMESTAMPTZ NOT NULL,
    accepted_at TIMESTAMPTZ,
    CONSTRAINT uq_pending_workspace_invite UNIQUE (workspace_id, email_normalized, accepted_at)
);
CREATE INDEX idx_workspace_invitations_expiry ON workspace_invitations(expires_at);
