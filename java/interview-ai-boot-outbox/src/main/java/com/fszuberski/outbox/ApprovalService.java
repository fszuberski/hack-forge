package com.fszuberski.outbox;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ApprovalService {
    private final JdbcClient db;
    private final PartnerClient client;

    ApprovalService(JdbcClient db, PartnerClient client) {
        this.db = db;
        this.client = client;
    }

    boolean approve(String id) {
        int updated = db.sql("UPDATE applications SET approved = true WHERE id = ?").param(id).update();
        if (updated == 0) return false;
        client.notifyApproved(id);
        return true;
    }
}
