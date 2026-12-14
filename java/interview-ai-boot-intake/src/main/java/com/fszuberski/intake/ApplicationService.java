package com.fszuberski.intake;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ApplicationService {
    private final JdbcClient db;

    ApplicationService(JdbcClient db) {
        this.db = db;
    }

    Receipt create(String partner, String reference, String name) {
        return db.sql("""
                INSERT INTO applications(partner, reference, name) VALUES (?, ?, ?)
                RETURNING id, partner, reference, name
                """).params(partner, reference, name).query(Receipt.class).single();
    }

    Optional<Receipt> find(String partner, long id) {
        return db.sql("SELECT * FROM applications WHERE partner = ? AND id = ?")
                .params(partner, id).query(Receipt.class).optional();
    }
}
