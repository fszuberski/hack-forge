package com.fszuberski.claims;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ReviewStore {
    private final JdbcClient db;

    ReviewStore(JdbcClient db) {
        this.db = db;
    }

    Optional<Review> assign(String id, String reviewer) {
        return db.sql("UPDATE reviews SET reviewer = ? WHERE id = ? RETURNING *")
                .params(reviewer, id).query(Review.class).optional();
    }

    Optional<Review> find(String id) {
        return db.sql("SELECT * FROM reviews WHERE id = ?").param(id).query(Review.class).optional();
    }
}
