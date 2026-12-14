package com.fszuberski.venueops.reports;

import java.util.List;

record AttendanceReport(int admittedGuests, List<SectionLoad> sections) {}
