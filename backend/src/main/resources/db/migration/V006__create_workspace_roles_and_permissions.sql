ALTER TABLE workspace_memberships DROP CONSTRAINT IF EXISTS workspace_memberships_role_check;
ALTER TABLE workspace_memberships ALTER COLUMN role TYPE VARCHAR(80);

CREATE TABLE permissions (
    code VARCHAR(100) PRIMARY KEY,
    description VARCHAR(300) NOT NULL
);

CREATE TABLE workspace_roles (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(300) NOT NULL DEFAULT '',
    system_role BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_workspace_role_name UNIQUE (workspace_id, name),
    CONSTRAINT uq_workspace_role_id_workspace UNIQUE (id, workspace_id)
);

CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES workspace_roles(id) ON DELETE CASCADE,
    permission_code VARCHAR(100) NOT NULL REFERENCES permissions(code) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_code)
);

INSERT INTO permissions(code, description) VALUES
 ('workspace:read', 'View workspace and its members'),
 ('workspace:manage', 'Manage workspace membership and settings'),
 ('role:manage', 'Create roles and assign permissions'),
 ('user:invite', 'Add users to a workspace'),
 ('user:remove', 'Remove users from a workspace'),
 ('document:read', 'View workspace documents'),
 ('document:create', 'Create documents'),
 ('document:update', 'Edit documents'),
 ('document:delete', 'Delete documents'),
 ('template:read', 'View templates'),
 ('template:manage', 'Manage templates');

INSERT INTO workspace_roles(id, workspace_id, name, description, system_role)
SELECT gen_random_uuid(), id, 'ADMIN', 'Workspace administrator', true FROM workspaces
ON CONFLICT (workspace_id, name) DO NOTHING;
INSERT INTO workspace_roles(id, workspace_id, name, description, system_role)
SELECT gen_random_uuid(), id, 'MEMBER', 'Standard workspace member', true FROM workspaces
ON CONFLICT (workspace_id, name) DO NOTHING;
INSERT INTO workspace_roles(id, workspace_id, name, description, system_role)
SELECT gen_random_uuid(), wm.workspace_id, wm.role, wm.role, wm.role IN ('ADMIN', 'MEMBER')
FROM (SELECT DISTINCT workspace_id, role FROM workspace_memberships) wm
ON CONFLICT (workspace_id, name) DO NOTHING;

INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, p.code FROM workspace_roles r CROSS JOIN permissions p WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, p.code FROM workspace_roles r CROSS JOIN permissions p
WHERE r.name = 'MEMBER' AND p.code IN ('workspace:read', 'document:read', 'document:create', 'document:update', 'template:read')
ON CONFLICT DO NOTHING;
