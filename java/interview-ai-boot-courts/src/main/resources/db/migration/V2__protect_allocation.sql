ALTER TABLE court_reservation ADD CONSTRAINT uq_allocation UNIQUE (court, play_date, start_minute);
