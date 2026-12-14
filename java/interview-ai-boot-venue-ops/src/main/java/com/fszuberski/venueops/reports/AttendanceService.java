package com.fszuberski.venueops.reports;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class AttendanceService {
    private final JdbcClient db;

    AttendanceService(JdbcClient db) {
        this.db = db;
    }

    AttendanceReport report(String performance) {
        var sections = db.sql("""
                SELECT s.section_code, s.capacity, count(a.reference) AS occupied
                FROM auditorium_section s LEFT JOIN seat_assignment a
                  ON s.performance = a.performance AND s.section_code = a.section_code
                WHERE s.performance = ?
                GROUP BY s.section_code, s.capacity ORDER BY s.section_code
                """).param(performance).query(SectionLoad.class).list();
        if (sections.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        int admitted = db.sql("""
                SELECT coalesce(sum(r.party_size), 0)
                FROM reservation r JOIN admission a ON a.reference = r.reference
                WHERE r.performance = ?
                """).param(performance).query(Integer.class).single();
        return new AttendanceReport(admitted, sections);
    }
}
