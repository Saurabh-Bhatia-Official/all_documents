CREATE TABLE subscription_plans (
    code VARCHAR(20) PRIMARY KEY,
    display_name VARCHAR(80) NOT NULL,
    tier VARCHAR(20) NOT NULL CHECK (tier IN ('FREE', 'PAID')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE plan_features (
    plan_code VARCHAR(20) NOT NULL REFERENCES subscription_plans(code) ON DELETE CASCADE,
    feature_code VARCHAR(80) NOT NULL,
    PRIMARY KEY (plan_code, feature_code)
);

CREATE TABLE organization_subscriptions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL UNIQUE REFERENCES organizations(id) ON DELETE CASCADE,
    plan_code VARCHAR(20) NOT NULL REFERENCES subscription_plans(code),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'PAST_DUE', 'CANCELLED')),
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO subscription_plans (code, display_name, tier) VALUES
    ('FREE', 'Free', 'FREE'),
    ('PAID', 'Paid', 'PAID');

INSERT INTO plan_features (plan_code, feature_code) VALUES
    ('FREE', 'dashboard.basic'),
    ('FREE', 'document.generate'),
    ('FREE', 'document.preview'),
    ('FREE', 'export.pdf'),
    ('FREE', 'export.docx'),
    ('FREE', 'storage.personal'),
    ('FREE', 'category.standard'),
    ('FREE', 'doctype.standard'),
    ('FREE', 'template.published'),
    ('FREE', 'form.dynamic'),
    ('FREE', 'calculation.basic'),
    ('FREE', 'numbering.basic'),
    ('FREE', 'settings.personal'),
    ('PAID', 'dashboard.basic'),
    ('PAID', 'document.generate'),
    ('PAID', 'document.preview'),
    ('PAID', 'export.pdf'),
    ('PAID', 'export.docx'),
    ('PAID', 'storage.personal'),
    ('PAID', 'category.standard'),
    ('PAID', 'doctype.standard'),
    ('PAID', 'template.published'),
    ('PAID', 'form.dynamic'),
    ('PAID', 'calculation.basic'),
    ('PAID', 'numbering.basic'),
    ('PAID', 'settings.personal'),
    ('PAID', 'organization.manage'),
    ('PAID', 'team.manage'),
    ('PAID', 'users.manage'),
    ('PAID', 'roles.custom'),
    ('PAID', 'category.custom'),
    ('PAID', 'doctype.custom'),
    ('PAID', 'template.builder'),
    ('PAID', 'form.builder'),
    ('PAID', 'validation.advanced'),
    ('PAID', 'ai.assist'),
    ('PAID', 'bulk.generate'),
    ('PAID', 'branding.manage'),
    ('PAID', 'localization.manage'),
    ('PAID', 'approval.workflow'),
    ('PAID', 'signature.capture'),
    ('PAID', 'signature.electronic'),
    ('PAID', 'export.advanced'),
    ('PAID', 'library.search'),
    ('PAID', 'lifecycle.retention'),
    ('PAID', 'versioning.advanced'),
    ('PAID', 'sharing.secure'),
    ('PAID', 'qr.verify'),
    ('PAID', 'notifications.manage'),
    ('PAID', 'analytics.advanced'),
    ('PAID', 'audit.advanced'),
    ('PAID', 'security.advanced');

INSERT INTO organization_subscriptions (id, organization_id, plan_code)
SELECT gen_random_uuid(), id, 'FREE' FROM organizations;

CREATE FUNCTION create_free_organization_subscription() RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO organization_subscriptions (id, organization_id, plan_code)
    VALUES (gen_random_uuid(), NEW.id, 'FREE');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_organization_free_subscription
AFTER INSERT ON organizations
FOR EACH ROW EXECUTE FUNCTION create_free_organization_subscription();

CREATE INDEX ix_organization_subscriptions_plan ON organization_subscriptions(plan_code, status);
