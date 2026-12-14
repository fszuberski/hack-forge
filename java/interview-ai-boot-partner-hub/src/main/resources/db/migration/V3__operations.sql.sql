CREATE TABLE case_note (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    author VARCHAR(40) NOT NULL,
    body VARCHAR(500) NOT NULL,
    internal_only BOOLEAN NOT NULL,
    FOREIGN KEY (application_id) REFERENCES partner_application(id)
);

CREATE TABLE registry_snapshot (
    company_number VARCHAR(50) PRIMARY KEY,
    legal_name VARCHAR(100) NOT NULL,
    country VARCHAR(2) NOT NULL,
    registry_state VARCHAR(20) NOT NULL
);
