package com.fszuberski.checklist;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ChecklistService {
    private final JdbcClient db;

    ChecklistService(JdbcClient db) {
        this.db = db;
    }

    record Report(boolean complete, List<String> missing) {}

    Report evaluate(String applicant, LocalDate on) {
        var documents = db.sql("SELECT kind, expires_on, revoked FROM evidence WHERE applicant = ?")
                .param(applicant).query(Evidence.class).list();
        var missing = List.of("ADDRESS", "ID").stream()
                .filter(kind -> documents.stream().noneMatch(doc -> doc.kind().equals(kind)))
                .toList();
        return new Report(missing.isEmpty(), missing);
    }
}
