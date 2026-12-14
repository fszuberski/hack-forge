CREATE TABLE companies (id text PRIMARY KEY);
CREATE TABLE owners (
    company text NOT NULL REFERENCES companies(id),
    person text NOT NULL,
    basis_points integer NOT NULL,
    PRIMARY KEY (company, person)
);
INSERT INTO companies VALUES ('demo');
INSERT INTO owners VALUES ('demo', 'Ada', 6000);
