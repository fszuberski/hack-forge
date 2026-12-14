CREATE TABLE reviews (
    id text PRIMARY KEY,
    reviewer text,
    closed boolean NOT NULL DEFAULT false
);
INSERT INTO reviews(id) VALUES ('demo');
