CREATE TABLE evidence (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    applicant text NOT NULL,
    kind text NOT NULL,
    expires_on date NOT NULL,
    revoked boolean NOT NULL DEFAULT false
);
INSERT INTO evidence(applicant, kind, expires_on) VALUES ('demo', 'ID', '2027-01-01');
