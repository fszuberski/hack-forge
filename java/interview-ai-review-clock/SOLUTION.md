# Debrief: subtract covered time once

Clip each pause to the window and discard empty intersections. Sort by start, keep one current interval, and extend its end when the next interval overlaps or touches it. For a gap, add the current interval's duration and start a new one. Account for the final interval once after the loop. This is O(n log n) for n pauses and does not depend on window length.

```java
Duration active = Duration.between(opened, asOf).minus(totalPaused);
Duration difference = budget.minus(active);
Duration remaining = difference.isNegative() ? Duration.ZERO : difference;
boolean breached = active.compareTo(budget) > 0;
```

The incident has a 30-minute **union** of pauses. Independent subtraction yields 20 active minutes and a plausible-looking report. A nested pause also tests the merge: `[10:10,10:40)` followed by `[10:20,10:25)` must not shorten the merged interval's end. Keep the 30-minute scenario, then move `asOf` one nanosecond later to test the first breach.
