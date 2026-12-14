CREATE TABLE admission (
    reference VARCHAR(50) PRIMARY KEY,
    gate VARCHAR(20) NOT NULL,
    FOREIGN KEY (reference) REFERENCES reservation(reference)
);
CREATE TABLE menu_item (
    sku VARCHAR(32) PRIMARY KEY,
    label VARCHAR(100) NOT NULL,
    unit_price INT NOT NULL
);
CREATE TABLE snack_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL,
    sku VARCHAR(32) NOT NULL,
    quantity INT NOT NULL,
    total_cents INT NOT NULL,
    FOREIGN KEY (reference) REFERENCES reservation(reference),
    FOREIGN KEY (sku) REFERENCES menu_item(sku)
);
