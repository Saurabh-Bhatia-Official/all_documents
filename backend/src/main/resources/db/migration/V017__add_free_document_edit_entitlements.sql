INSERT INTO plan_features (plan_code, feature_code) VALUES
    ('FREE', 'document.edit'),
    ('PAID', 'document.edit')
ON CONFLICT DO NOTHING;
