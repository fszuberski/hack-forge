CREATE TABLE court_reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    court VARCHAR(50) NOT NULL,
    play_date DATE NOT NULL,
    start_minute INT NOT NULL,
    end_minute INT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);
