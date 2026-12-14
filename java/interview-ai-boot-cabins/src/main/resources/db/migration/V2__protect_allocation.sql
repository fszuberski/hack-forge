ALTER TABLE cabin_booking ADD CONSTRAINT uq_allocation UNIQUE (sailing, deck, cabin);
