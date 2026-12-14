INSERT INTO partner VALUES ('harbor', 'Harbor Markets', 'PLUS'), ('orbit', 'Orbit Pay', 'BASIC');
INSERT INTO partner_contact VALUES ('harbor', 'EMAIL', 'ops@example.invalid');
INSERT INTO direct_application VALUES ('app-17', 'NEW');
INSERT INTO partner_application (id, partner, reference, legal_name, state, revision) VALUES
    (11, 'harbor', 'app-17', 'Northwind Trading', 'CHANGES_REQUESTED', 3),
    (12, 'orbit', 'app-17', 'Beacon Studio', 'DRAFT', 1),
    (13, 'harbor', 'app-18', 'Windmill Co', 'APPROVED', 2),
    (14, 'harbor', 'app-19', 'Hilltop', 'DRAFT', 1);
INSERT INTO evidence (application_id, revision, kind, verdict) VALUES
    (11, 2, 'ADDRESS', 'VERIFIED'), (11, 3, 'REGISTRATION', 'VERIFIED'),
    (11, 3, 'ADDRESS', 'PENDING'), (12, 1, 'ADDRESS', 'VERIFIED'),
    (14, 1, 'REGISTRATION', 'VERIFIED'), (14, 1, 'ADDRESS', 'VERIFIED');
INSERT INTO application_event (application_id, revision, event_type) VALUES
    (11, 2, 'SUBMITTED'), (11, 3, 'CHANGES_REQUESTED'), (13, 2, 'APPROVED');
INSERT INTO case_note (application_id, author, body, internal_only) VALUES
    (11, 'reviewer', 'Replace address evidence', false),
    (11, 'reviewer', 'Check registry again', true);
INSERT INTO registry_snapshot VALUES
    ('GB100', 'Northwind Trading', 'GB', 'ACTIVE'), ('DE200', 'Hilltop', 'DE', 'DISSOLVED');
