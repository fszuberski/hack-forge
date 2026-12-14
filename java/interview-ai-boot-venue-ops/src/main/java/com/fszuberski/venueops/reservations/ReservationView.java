package com.fszuberski.venueops.reservations;

import java.util.List;

record ReservationView(String reference, String performance, List<Seat> seats) {}
