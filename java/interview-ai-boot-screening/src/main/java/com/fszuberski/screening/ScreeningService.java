package com.fszuberski.screening;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ScreeningService {
    private final ScreeningProvider provider;
    private final JdbcClient db;

    ScreeningService(ScreeningProvider provider, JdbcClient db) {
        this.provider = provider;
        this.db = db;
    }

    record Decision(String outcome) {}

    Decision screen(String id, String identityRef, String registryRef) {
        var result = provider.identity(identityRef);
        var outcome = result == ScreeningProvider.Result.MATCH ? "REVIEW" : "CLEAR";
        db.sql("""
                INSERT INTO screenings VALUES (?, ?)
                ON CONFLICT (applicant) DO UPDATE SET outcome = EXCLUDED.outcome
                """).params(id, outcome).update();
        return new Decision(outcome);
    }
}
