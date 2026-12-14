CREATE TABLE workspaces (
    id              UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    name            VARCHAR(200) NOT NULL,
    slug            VARCHAR(80) NOT NULL,
    is_personal     BOOLEAN NOT NULL DEFAULT false,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'ARCHIVED')),
    settings        JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_workspaces_org_slug UNIQUE (organization_id, slug),
    CONSTRAINT uq_workspaces_id_org UNIQUE (id, organization_id)
);

CREATE TABLE workspace_memberships (
    id              UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    workspace_id    UUID NOT NULL,
    user_id         UUID NOT NULL REFERENCES users(id),
    role            VARCHAR(20) NOT NULL DEFAULT 'MEMBER'
                    CHECK (role IN ('ADMIN', 'MEMBER')),
    joined_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_memberships_workspace_org
        FOREIGN KEY (workspace_id, organization_id)
        REFERENCES workspaces(id, organization_id),
    CONSTRAINT uq_workspace_membership UNIQUE (workspace_id, user_id)
);

CREATE INDEX idx_workspace_memberships_user ON workspace_memberships(user_id);
CREATE INDEX idx_workspaces_org ON workspaces(organization_id);
