package com.fszuberski.partnerhub.direct;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class DirectSubmissionService {
    private final JdbcClient db;

    DirectSubmissionService(JdbcClient db) {
        this.db = db;
    }

    DirectReceipt lookup(String reference) {
        return db.sql("SELECT reference, state FROM direct_application WHERE reference = ?")
                .param(reference).query(DirectReceipt.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public DirectReceipt submit(String reference) {
        db.sql("UPDATE direct_application SET state = 'QUEUED' WHERE reference = ? AND state = 'NEW'")
                .param(reference).update();
        return lookup(reference);
    }
}
