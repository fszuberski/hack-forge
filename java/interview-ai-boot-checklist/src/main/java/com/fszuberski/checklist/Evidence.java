package com.fszuberski.checklist;

import java.time.LocalDate;

record Evidence(String kind, LocalDate expiresOn, boolean revoked) {}
