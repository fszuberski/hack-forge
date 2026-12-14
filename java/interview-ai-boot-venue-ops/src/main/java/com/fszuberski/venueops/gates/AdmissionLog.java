package com.fszuberski.venueops.gates;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdmissionLog {
    private final JdbcClient db;

    public AdmissionLog(JdbcClient db) {
        this.db = db;
    }

    public Optional<Admission> find(String reference) {
        return db.sql("SELECT reference, gate FROM admission WHERE reference = ?")
                .param(reference).query(Admission.class).optional();
    }

    void record(String reference, String gate) {
        db.sql("INSERT INTO admission(reference, gate) VALUES (?, ?)").params(reference, gate).update();
    }
}
