package com.fszuberski.partnerhub.timeline;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TimelineStore {
    private final JdbcClient db;

    public TimelineStore(JdbcClient db) {
        this.db = db;
    }

    public List<TimelineEntry> entries(long applicationId) {
        return db.sql("SELECT revision, event_type FROM application_event WHERE application_id = ? ORDER BY id")
                .param(applicationId).query(TimelineEntry.class).list();
    }
}
