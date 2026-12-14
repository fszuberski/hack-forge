CREATE TABLE invitations (
    id text PRIMARY KEY,
    expires_at bigint NOT NULL,
    redeemed_by text
);
INSERT INTO invitations VALUES ('demo', 4102444800, NULL);
