CREATE TABLE customers (
    partner text NOT NULL,
    reference text NOT NULL,
    country text NOT NULL,
    PRIMARY KEY (partner, reference)
);
