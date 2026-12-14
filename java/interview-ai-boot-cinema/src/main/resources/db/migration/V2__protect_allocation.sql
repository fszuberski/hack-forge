ALTER TABLE seat_booking ADD CONSTRAINT uq_allocation UNIQUE (seat_row, seat_number);
