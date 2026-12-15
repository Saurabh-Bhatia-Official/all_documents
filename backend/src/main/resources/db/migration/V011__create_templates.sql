CREATE TABLE templates (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    workspace_id UUID REFERENCES workspaces(id) ON DELETE CASCADE,
    document_type_id UUID NOT NULL,
    owner_id UUID REFERENCES users(id),
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000) NOT NULL DEFAULT '',
    scope VARCHAR(20) NOT NULL CHECK (scope IN ('ORG','WORKSPACE','PERSONAL')),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    current_version_no INTEGER,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_templates_doctype_org FOREIGN KEY (document_type_id, organization_id)
        REFERENCES document_types(id, organization_id),
    CONSTRAINT ck_templates_scope CHECK ((scope='ORG' AND workspace_id IS NULL AND owner_id IS NULL)
        OR (scope='WORKSPACE' AND workspace_id IS NOT NULL AND owner_id IS NULL)
        OR (scope='PERSONAL' AND workspace_id IS NOT NULL AND owner_id IS NOT NULL)),
    CONSTRAINT uq_templates_id_org UNIQUE (id, organization_id)
);
CREATE INDEX idx_templates_org_type_status ON templates(organization_id, document_type_id, status);
CREATE INDEX idx_templates_workspace_scope ON templates(workspace_id, scope);

CREATE TABLE template_versions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    template_id UUID NOT NULL,
    version_no INTEGER NOT NULL CHECK (version_no > 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT','VALIDATED','PUBLISHED','ARCHIVED')),
    layout JSONB NOT NULL,
    schema_version INTEGER NOT NULL DEFAULT 1,
    published_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_template_versions_template FOREIGN KEY (template_id, organization_id)
        REFERENCES templates(id, organization_id) ON DELETE CASCADE,
    CONSTRAINT uq_template_version UNIQUE (template_id, version_no)
);
ALTER TABLE templates ADD CONSTRAINT fk_templates_current_version FOREIGN KEY (id,current_version_no)
    REFERENCES template_versions(template_id,version_no) DEFERRABLE INITIALLY DEFERRED;
CREATE INDEX idx_template_versions_status ON template_versions(template_id,status,version_no DESC);

INSERT INTO permissions(code, description) VALUES
 ('template:read', 'View accessible templates and versions'),
 ('template:create', 'Create and duplicate templates'),
 ('template:update', 'Edit draft template versions'),
 ('template:publish', 'Publish validated template versions'),
 ('template:archive', 'Archive templates')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, p.code FROM workspace_roles r CROSS JOIN permissions p
WHERE r.name='ADMIN' AND p.code LIKE 'template:%' ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id,'template:read' FROM workspace_roles r WHERE r.name='MEMBER' ON CONFLICT DO NOTHING;
