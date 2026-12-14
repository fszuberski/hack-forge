package com.fszuberski.callbacks;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class CaseStore {
    private final JdbcClient db;

    CaseStore(JdbcClient db) {
        this.db = db;
    }

    Optional<Snapshot> overwrite(String id, long revision, String verdict) {
        return db.sql("UPDATE cases SET revision = ?, verdict = ? WHERE id = ? RETURNING *")
                .params(revision, verdict, id).query(Snapshot.class).optional();
    }

    Optional<Snapshot> find(String id) {
        return db.sql("SELECT * FROM cases WHERE id = ?").param(id).query(Snapshot.class).optional();
    }
}
