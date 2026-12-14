package com.fszuberski.venueops.programme;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class Programme {
    private final JdbcClient db;

    public Programme(JdbcClient db) {
        this.db = db;
    }

    public Performance performance(String code) {
        return db.sql("SELECT * FROM performance WHERE code = ?").param(code)
                .query(Performance.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Section section(String performance, String code) {
        return db.sql("""
                SELECT section_code, capacity, price_cents FROM auditorium_section
                WHERE performance = ? AND section_code = ?
                """).params(performance, code).query(Section.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    List<Performance> listings() {
        return db.sql("SELECT * FROM performance ORDER BY code").query(Performance.class).list();
    }
}
