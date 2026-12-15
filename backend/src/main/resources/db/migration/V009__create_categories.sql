CREATE TABLE categories (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    parent_id UUID,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(120) NOT NULL,
    icon VARCHAR(80),
    sort_order INTEGER NOT NULL DEFAULT 0,
    visibility_roles JSONB NOT NULL DEFAULT '["ALL"]'::jsonb,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','ARCHIVED')),
    system_category BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_categories_org_code UNIQUE (organization_id, code),
    CONSTRAINT uq_categories_id_org UNIQUE (id, organization_id),
    CONSTRAINT fk_categories_parent_org FOREIGN KEY (parent_id, organization_id)
        REFERENCES categories(id, organization_id)
);
CREATE INDEX idx_categories_org_parent_order ON categories(organization_id, parent_id, sort_order);

INSERT INTO categories(id, organization_id, code, name, icon, sort_order, visibility_roles, system_category)
SELECT gen_random_uuid(), o.id, seed.code, seed.name, seed.icon, seed.sort_order, '["ALL"]'::jsonb, true
FROM organizations o
CROSS JOIN (VALUES
 ('HR','HR Documents','badge',1),('BUS','Business','briefcase',2),('FIN','Finance','calculator',3),
 ('LEG','Legal','scale',4),('EDU','Education','graduation-cap',5),('ITS','IT and Software','monitor',6),
 ('PER','Personal','user',7),('COR','Corporate','building',8),('GOV','Government-related','landmark',9),
 ('CUS','Custom Documents','folder',10)
) AS seed(code,name,icon,sort_order)
ON CONFLICT (organization_id, code) DO NOTHING;

INSERT INTO permissions(code, description) VALUES
 ('category:read', 'View visible document categories'),
 ('category:create', 'Create categories and subcategories'),
 ('category:update', 'Update category configuration and order'),
 ('category:archive', 'Archive and restore categories')
ON CONFLICT (code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, p.code FROM workspace_roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.code LIKE 'category:%' ON CONFLICT DO NOTHING;
INSERT INTO role_permissions(role_id, permission_code)
SELECT r.id, 'category:read' FROM workspace_roles r WHERE r.name = 'MEMBER' ON CONFLICT DO NOTHING;
