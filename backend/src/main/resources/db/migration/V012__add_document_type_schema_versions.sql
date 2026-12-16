ALTER TABLE document_types ADD COLUMN schema_version INTEGER NOT NULL DEFAULT 1 CHECK (schema_version > 0);

CREATE TABLE document_type_schema_versions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    document_type_id UUID NOT NULL,
    schema_version INTEGER NOT NULL CHECK (schema_version > 0),
    field_schema JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_doctype_schema_version UNIQUE (document_type_id, schema_version),
    CONSTRAINT fk_doctype_schema_version_type FOREIGN KEY (document_type_id, organization_id)
        REFERENCES document_types(id, organization_id) ON DELETE CASCADE
);

INSERT INTO document_type_schema_versions(id, organization_id, document_type_id, schema_version, field_schema)
SELECT gen_random_uuid(), organization_id, id, schema_version, field_schema FROM document_types;

INSERT INTO permissions(code, description) VALUES
    ('form:manage', 'Create and update document type form schemas')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, 'form:manage' FROM workspace_roles r WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;
