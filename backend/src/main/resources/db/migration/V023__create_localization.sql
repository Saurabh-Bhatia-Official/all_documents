CREATE TABLE languages (
    code VARCHAR(10) PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    native_name VARCHAR(80) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    is_default BOOLEAN NOT NULL DEFAULT FALSE
);
INSERT INTO languages(code,name,native_name,enabled,is_default) VALUES
    ('en','English','English',TRUE,TRUE),
    ('hi','Hindi','हिन्दी',TRUE,FALSE),
    ('mr','Marathi','मराठी',TRUE,FALSE);

CREATE TABLE template_translations (
    template_id UUID NOT NULL,
    version_no INTEGER NOT NULL,
    language_code VARCHAR(10) NOT NULL REFERENCES languages(code),
    translated_layout JSONB NOT NULL,
    updated_by UUID NOT NULL REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (template_id, version_no, language_code),
    FOREIGN KEY (template_id, version_no) REFERENCES template_versions(template_id, version_no) ON DELETE CASCADE
);

CREATE TABLE field_label_translations (
    document_type_id UUID NOT NULL REFERENCES document_types(id) ON DELETE CASCADE,
    language_code VARCHAR(10) NOT NULL REFERENCES languages(code),
    field_key VARCHAR(160) NOT NULL,
    label VARCHAR(300) NOT NULL,
    updated_by UUID NOT NULL REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (document_type_id, language_code, field_key)
);
