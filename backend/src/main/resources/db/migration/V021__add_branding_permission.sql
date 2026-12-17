INSERT INTO permissions(code, description) VALUES ('branding:manage', 'Create and manage organization branding profiles and assets')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions(role_id, permission_code)
SELECT id, 'branding:manage' FROM workspace_roles WHERE name = 'ADMIN'
ON CONFLICT DO NOTHING;
