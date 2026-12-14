ALTER TABLE enrolment ADD CONSTRAINT uq_allocation UNIQUE (workshop, member_code);
