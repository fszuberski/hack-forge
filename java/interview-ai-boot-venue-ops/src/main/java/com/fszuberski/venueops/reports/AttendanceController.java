package com.fszuberski.venueops.reports;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AttendanceController {
    private final AttendanceService attendance;

    AttendanceController(AttendanceService attendance) {
        this.attendance = attendance;
    }

    @GetMapping("/ops/attendance/{performance}")
    AttendanceReport report(@PathVariable String performance) {
        return attendance.report(performance);
    }
}
