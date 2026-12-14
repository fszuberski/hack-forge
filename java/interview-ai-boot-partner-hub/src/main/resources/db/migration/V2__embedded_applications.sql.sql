CREATE TABLE partner_application (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    partner VARCHAR(32) NOT NULL,
    reference VARCHAR(50) NOT NULL,
    legal_name VARCHAR(100) NOT NULL,
    state VARCHAR(30) NOT NULL,
    revision INT NOT NULL,
    UNIQUE (partner, reference),
    FOREIGN KEY (partner) REFERENCES partner(code)
);

CREATE TABLE evidence (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    revision INT NOT NULL,
    kind VARCHAR(32) NOT NULL,
    verdict VARCHAR(20) NOT NULL,
    FOREIGN KEY (application_id) REFERENCES partner_application(id),
    INDEX ix_evidence (application_id, revision, kind)
);

CREATE TABLE application_event (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    revision INT NOT NULL,
    event_type VARCHAR(40) NOT NULL,
    FOREIGN KEY (application_id) REFERENCES partner_application(id)
);
