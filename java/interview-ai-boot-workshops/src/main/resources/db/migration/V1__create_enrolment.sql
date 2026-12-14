CREATE TABLE workshop (
    code VARCHAR(50) PRIMARY KEY,
    capacity INT NOT NULL
);
INSERT INTO workshop VALUES ('ceramics', 8), ('pottery', 4), ('printmaking', 6);

CREATE TABLE enrolment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    workshop VARCHAR(50) NOT NULL,
    member_code VARCHAR(50) NOT NULL,
    seats INT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);
