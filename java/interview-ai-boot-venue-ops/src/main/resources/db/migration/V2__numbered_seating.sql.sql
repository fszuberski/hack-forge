CREATE TABLE reservation (
    reference VARCHAR(50) PRIMARY KEY,
    performance VARCHAR(32) NOT NULL,
    party_size INT NOT NULL,
    state VARCHAR(20) NOT NULL,
    FOREIGN KEY (performance) REFERENCES performance(code)
);
CREATE TABLE seat_assignment (
    performance VARCHAR(32) NOT NULL,
    section_code VARCHAR(32) NOT NULL,
    seat_number INT NOT NULL,
    reference VARCHAR(50) NOT NULL,
    PRIMARY KEY (performance, section_code, seat_number),
    FOREIGN KEY (performance, section_code) REFERENCES auditorium_section(performance, section_code),
    FOREIGN KEY (reference) REFERENCES reservation(reference)
);
