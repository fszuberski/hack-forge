CREATE TABLE partner (
    code VARCHAR(32) PRIMARY KEY,
    display_name VARCHAR(80) NOT NULL,
    plan_code VARCHAR(20) NOT NULL
);

CREATE TABLE partner_contact (
    partner VARCHAR(32) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    destination VARCHAR(120) NOT NULL,
    PRIMARY KEY (partner, channel),
    FOREIGN KEY (partner) REFERENCES partner(code)
);

CREATE TABLE direct_application (
    reference VARCHAR(50) PRIMARY KEY,
    state VARCHAR(30) NOT NULL
);
