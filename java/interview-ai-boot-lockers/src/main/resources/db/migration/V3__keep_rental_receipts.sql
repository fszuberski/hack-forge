ALTER TABLE locker_rental
    ADD COLUMN state VARCHAR(9) NOT NULL DEFAULT 'ACTIVE',
    ADD CONSTRAINT chk_locker_rental_state
        CHECK (CAST(state AS BINARY) IN ('ACTIVE', 'COLLECTED')),
    DROP INDEX uq_allocation,
    ADD UNIQUE INDEX uq_allocation (
        station,
        locker_number,
        (CASE WHEN state = 'ACTIVE' THEN 'ACTIVE' ELSE NULL END)
    );
