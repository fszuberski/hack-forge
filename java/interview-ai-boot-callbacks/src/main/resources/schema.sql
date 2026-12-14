CREATE TABLE cases (
    id text PRIMARY KEY,
    revision bigint NOT NULL DEFAULT 0,
    verdict text NOT NULL DEFAULT 'PENDING'
);
INSERT INTO cases(id) VALUES ('demo');
