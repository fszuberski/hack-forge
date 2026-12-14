package com.fszuberski.search;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class CaseSearch {
    private final JdbcClient db;

    CaseSearch(JdbcClient db) {
        this.db = db;
    }

    record Row(long id, long submittedAt, String state) {}
    record Page(List<Row> items) {}

    Page firstPage(String partner, int limit) {
        var items = db.sql("""
                SELECT id, submitted_at, state FROM applications
                WHERE partner = ? ORDER BY submitted_at DESC LIMIT ?
                """).params(partner, limit).query(Row.class).list();
        return new Page(items);
    }
}
