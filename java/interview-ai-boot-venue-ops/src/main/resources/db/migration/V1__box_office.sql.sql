CREATE TABLE performance (
    code VARCHAR(32) PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    sale_open BOOLEAN NOT NULL
);
CREATE TABLE auditorium_section (
    performance VARCHAR(32) NOT NULL,
    section_code VARCHAR(32) NOT NULL,
    capacity INT NOT NULL,
    price_cents INT NOT NULL,
    PRIMARY KEY (performance, section_code),
    FOREIGN KEY (performance) REFERENCES performance(code)
);
CREATE TABLE guest_pass (
    reference VARCHAR(50) PRIMARY KEY,
    performance VARCHAR(32) NOT NULL,
    zone VARCHAR(32) NOT NULL
);
