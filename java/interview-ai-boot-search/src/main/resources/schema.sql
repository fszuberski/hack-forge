CREATE TABLE applications (
    partner text NOT NULL,
    id bigint NOT NULL,
    submitted_at bigint NOT NULL,
    state text NOT NULL,
    PRIMARY KEY (partner, id)
);
INSERT INTO applications VALUES
    ('demo', 1, 100, 'PENDING'), ('demo', 2, 100, 'CLEAR'),
    ('demo', 3, 110, 'PENDING'), ('other', 3, 120, 'CLEAR');
