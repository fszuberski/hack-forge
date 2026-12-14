ALTER TABLE locker_rental ADD CONSTRAINT uq_allocation UNIQUE (station, locker_number);
