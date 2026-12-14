CREATE TABLE applications (
    id text PRIMARY KEY,
    approved boolean NOT NULL DEFAULT false
);
CREATE TABLE outbox (
    event_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_id text NOT NULL REFERENCES applications(id),
    sent boolean NOT NULL DEFAULT false
);
INSERT INTO applications(id) VALUES ('demo');
