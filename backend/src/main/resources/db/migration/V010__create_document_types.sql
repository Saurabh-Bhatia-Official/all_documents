CREATE TABLE document_types (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    category_id UUID NOT NULL,
    code VARCHAR(60) NOT NULL,
    name VARCHAR(200) NOT NULL,
    field_schema JSONB NOT NULL,
    config JSONB NOT NULL DEFAULT '{}'::jsonb,
    config_version INTEGER NOT NULL DEFAULT 1 CHECK (config_version > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','ACTIVE','ARCHIVED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_document_types_org_code UNIQUE (organization_id, code),
    CONSTRAINT uq_document_types_id_org UNIQUE (id, organization_id),
    CONSTRAINT fk_document_types_category_org FOREIGN KEY (category_id, organization_id)
        REFERENCES categories(id, organization_id)
);
CREATE INDEX idx_document_types_org_category_status ON document_types(organization_id, category_id, status);

INSERT INTO permissions(code, description) VALUES
 ('doctype:read', 'View document types'),
 ('doctype:create', 'Create and clone document types'),
 ('doctype:update', 'Update draft document type configuration'),
 ('doctype:archive', 'Archive document types')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, p.code FROM workspace_roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.code LIKE 'doctype:%' ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, 'doctype:read' FROM workspace_roles r WHERE r.name = 'MEMBER' ON CONFLICT DO NOTHING;
