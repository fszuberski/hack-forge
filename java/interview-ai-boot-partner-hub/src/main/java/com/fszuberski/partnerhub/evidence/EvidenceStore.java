package com.fszuberski.partnerhub.evidence;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EvidenceStore {
    private final JdbcClient db;

    public EvidenceStore(JdbcClient db) {
        this.db = db;
    }

    public List<EvidenceItem> history(long applicationId) {
        return db.sql("""
                SELECT id, revision, kind, verdict FROM evidence
                WHERE application_id = ? ORDER BY id DESC
                """).param(applicationId).query(EvidenceItem.class).list();
    }

    void upload(long applicationId, int revision, String kind) {
        db.sql("INSERT INTO evidence(application_id, revision, kind, verdict) VALUES (?, ?, ?, 'PENDING')")
                .params(applicationId, revision, kind).update();
    }
}
