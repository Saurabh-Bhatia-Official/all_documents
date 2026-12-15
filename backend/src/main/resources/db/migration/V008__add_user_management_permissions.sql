INSERT INTO permissions(code, description) VALUES
 ('user:read', 'View workspace member profiles'),
 ('user:update', 'Update member profile information'),
 ('user:deactivate', 'Deactivate or reactivate member accounts')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, p.code FROM workspace_roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.code IN ('user:read', 'user:update', 'user:deactivate')
ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, 'user:read' FROM workspace_roles r WHERE r.name = 'MEMBER'
ON CONFLICT DO NOTHING;
