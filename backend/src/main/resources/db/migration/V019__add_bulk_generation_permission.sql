INSERT INTO permissions(code, description) VALUES ('bulk:run', 'Upload, run, monitor, and cancel bulk document generation jobs')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions(role_id, permission_code)
SELECT id, 'bulk:run' FROM workspace_roles WHERE name = 'ADMIN'
ON CONFLICT DO NOTHING;
