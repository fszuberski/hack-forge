# Debrief: Venue Ops

Follow `reservations/ReservationController` to `ReservationService` and `SeatAssignments`. The V1 guest list changes zones, not numbered seats. `Programme.section` knows the performance-specific capacity. `AdmissionLog.find` knows about scans. Pricing checks `saleOpen` for a different use case. Concession orders refer to the unchanged reservation reference.

The original release and each insert commit independently. R1 loses its floor seats, gains box 5, then hits R2 at box 6. The 409 is accurate about the conflict but says nothing about rollback.

```java
// After checking that firstSeat is positive and the party fits the section:
if (request.firstSeat() > section.capacity() - reservation.partySize() + 1) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
}
```

Use one public `@Transactional` service operation for eligibility, release, all inserts and response lookup. The JPA repository and Spring JDBC share the Boot datasource. Let a runtime conflict exception escape the transaction. Releasing inside the transaction permits self-overlap; checking all occupied seats first would incorrectly reject that case unless the current group is excluded.

The primary key arbitrates races between different reservations. Insert in ascending order. If another desk wins after a precheck, the losing transaction must roll back its release as well. Use independent requests and query both groups after the futures finish. Also discuss serializing two edits to the same reservation or coordinating admissions using a shared reservation-row lock; those are separate requirements.
