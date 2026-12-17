ALTER TABLE documents DROP CONSTRAINT IF EXISTS documents_state_check;
ALTER TABLE documents ADD CONSTRAINT ck_documents_state
    CHECK (state IN ('GENERATED','DRAFT','APPROVAL_PENDING','CHANGES_REQUESTED','REJECTED','FINALIZED','VOIDED'));

CREATE TABLE approval_workflows (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    document_type_id UUID,
    name VARCHAR(160) NOT NULL,
    creator_cannot_approve BOOLEAN NOT NULL DEFAULT TRUE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (id, organization_id),
    UNIQUE (workspace_id, name),
    FOREIGN KEY (document_type_id, organization_id) REFERENCES document_types(id, organization_id)
);
CREATE INDEX ix_approval_workflows_match ON approval_workflows(workspace_id, document_type_id, enabled);

CREATE TABLE approval_stages (
    id UUID PRIMARY KEY,
    workflow_id UUID NOT NULL REFERENCES approval_workflows(id) ON DELETE CASCADE,
    stage_order INTEGER NOT NULL CHECK (stage_order > 0),
    name VARCHAR(120) NOT NULL,
    completion_rule VARCHAR(10) NOT NULL CHECK (completion_rule IN ('ALL','ANY')),
    UNIQUE (workflow_id, stage_order)
);

CREATE TABLE approval_stage_approvers (
    stage_id UUID NOT NULL REFERENCES approval_stages(id) ON DELETE CASCADE,
    approver_id UUID NOT NULL REFERENCES users(id),
    PRIMARY KEY (stage_id, approver_id)
);

CREATE TABLE approval_requests (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    workflow_id UUID NOT NULL,
    document_id UUID NOT NULL UNIQUE REFERENCES documents(id) ON DELETE CASCADE,
    submitted_by UUID NOT NULL REFERENCES users(id),
    current_stage_order INTEGER NOT NULL,
    status VARCHAR(24) NOT NULL CHECK (status IN ('PENDING','APPROVED','REJECTED','CHANGES_REQUESTED','CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (workflow_id, organization_id) REFERENCES approval_workflows(id, organization_id)
);
CREATE INDEX ix_approval_requests_inbox ON approval_requests(workspace_id,status,current_stage_order,created_at DESC);

CREATE TABLE approval_assignments (
    id UUID PRIMARY KEY,
    request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
    stage_id UUID NOT NULL REFERENCES approval_stages(id),
    stage_order INTEGER NOT NULL,
    assigned_to UUID NOT NULL REFERENCES users(id),
    delegated_by UUID REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED','REQUEST_CHANGES','SKIPPED')),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (request_id, stage_id, assigned_to)
);
CREATE INDEX ix_approval_assignments_inbox ON approval_assignments(assigned_to,status,request_id);

CREATE TABLE approval_actions (
    id UUID PRIMARY KEY,
    request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
    stage_order INTEGER NOT NULL,
    actor_id UUID NOT NULL REFERENCES users(id),
    action_code VARCHAR(24) NOT NULL CHECK (action_code IN ('APPROVE','REJECT','REQUEST_CHANGES','DELEGATE')),
    delegate_to UUID REFERENCES users(id),
    comment VARCHAR(2000) NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_approval_actions_history ON approval_actions(request_id,created_at);

INSERT INTO permissions(code,description) VALUES
    ('approval:manage','Create and manage approval workflow definitions'),
    ('approval:approve','Review assigned approval requests')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id,permission_code)
SELECT id,'approval:manage' FROM workspace_roles WHERE name='ADMIN' ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id,permission_code)
SELECT id,'approval:approve' FROM workspace_roles WHERE name IN ('ADMIN','MEMBER') ON CONFLICT DO NOTHING;
