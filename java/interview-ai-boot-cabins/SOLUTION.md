# Debrief: Ferry cabin reservations

**AI review:** With no outer transaction, each call through the service proxy opens a separate transaction. Cabin 7 commits before cabin 8 fails. A 409 can therefore hide a partial booking. A last-cabin collision followed by four successful single bookings verifies that none of the earlier writes survived.

Parse and validate the interval before allocating it. Use one public transactional service method and insert each cabin in increasing order. The same unique key protects singles and groups. Never catch a duplicate inside the loop and return a partial list; let the write transaction roll back before mapping an allocation conflict to 409.

```java
if (count < 2 || count > 5 || first < 1 || first > 21 - count) {
    throw new IllegalArgumentException("Invalid range");
}
```

Translate range errors to 400. Allocate 7–9 with 8 already occupied, then request 7 and 9 separately. Both must succeed. In a race for 8, either the group owns all three or it owns none.

**Follow-up:** The occupied list is sorted as strings. With cabins 2 and 10 the endpoint returns `["10","2"]`. Record a numeric sorting issue; sorting before converting to string fixes the ordering.
