CREATE TABLE branding_profiles (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    company_info JSONB NOT NULL DEFAULT '{}'::jsonb,
    colors JSONB NOT NULL DEFAULT '{}'::jsonb,
    header_text VARCHAR(2000) NOT NULL DEFAULT '',
    footer_text VARCHAR(2000) NOT NULL DEFAULT '',
    watermark_text VARCHAR(500) NOT NULL DEFAULT '',
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (id, organization_id),
    UNIQUE (organization_id, name)
);
CREATE UNIQUE INDEX uq_branding_profile_default ON branding_profiles(organization_id) WHERE is_default;

CREATE TABLE branding_assets (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL REFERENCES branding_profiles(id) ON DELETE CASCADE,
    kind VARCHAR(20) NOT NULL CHECK (kind IN ('LOGO','LETTERHEAD','WATERMARK','FONT')),
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    content BYTEA NOT NULL,
    size_bytes BIGINT NOT NULL CHECK (size_bytes > 0),
    sha256 CHAR(64) NOT NULL,
    licensed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_branding_assets_profile ON branding_assets(profile_id, kind, created_at DESC);
