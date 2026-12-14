package com.fszuberski.partnerhub.notes;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class NoteService {
    private final JdbcClient db;

    NoteService(JdbcClient db) {
        this.db = db;
    }

    void add(long applicationId, NewNote note) {
        db.sql("INSERT INTO case_note(application_id, author, body, internal_only) VALUES (?, ?, ?, ?)")
                .params(applicationId, note.author(), note.body(), note.internalOnly()).update();
    }

    List<CaseNote> visibleNotes(long applicationId) {
        return db.sql("""
                SELECT author, body FROM case_note
                WHERE application_id = ? AND internal_only = false ORDER BY id
                """).param(applicationId).query(CaseNote.class).list();
    }
}
