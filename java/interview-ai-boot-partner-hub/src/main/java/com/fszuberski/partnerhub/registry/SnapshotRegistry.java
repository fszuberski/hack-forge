package com.fszuberski.partnerhub.registry;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class SnapshotRegistry implements CompanyRegistry {
    private final JdbcClient db;

    SnapshotRegistry(JdbcClient db) {
        this.db = db;
    }

    @Override
    public Optional<CompanyProfile> find(String companyNumber) {
        return db.sql("SELECT * FROM registry_snapshot WHERE company_number = ?")
                .param(companyNumber).query(CompanyProfile.class).optional();
    }
}
