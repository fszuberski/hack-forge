# Did operations miss the review deadline?

A review clock runs from `opened` up to `asOf` and pauses while waiting for evidence. Inputs are UTC `Instant`s. Every interval includes its start and excludes its end. Compute elapsed active time, not business hours; `asOf >= opened`.

**60 minutes:** 10 to trace the incident with AI, 40 for the tasks, 10 to demonstrate a boundary case and explain the fix. From `java/`: `./gradlew :interview-ai-review-clock:test`.

1. **Start the clock (6 min).** With no pauses, return the whole window as a `Duration`, including zero for an empty window. Preserve subsecond precision.
2. **Clip a pause (10 min).** Accept a list of pauses. For now use disjoint intervals. Count only the part inside the window; a missing end means the pause is still open. In window `[10:00,11:00)`, pauses `[09:50,10:10)` and `[10:50,open)` leave 40 active minutes. Assume closed pauses have end >= start.
3. **Repair double subtraction (14 min).** A legacy calculation subtracts each clipped pause independently. Reproduce the incident: pauses `[10:10,10:30)` and `[10:20,10:40)` in the same one-hour window leave **30** active minutes. Fix overlap, nesting, duplicates and unordered inputs. Adding an exact duplicate pause must never change elapsed time.
4. **Report a breach (10 min).** Given a positive duration budget, report active time, remaining time (floored at zero) and whether active time is **strictly greater** than the budget. At exactly 30 active minutes on a 30-minute budget, remaining time is zero but there is no breach.

**Work with AI:** Have the assistant propose a repair for a negative elapsed time. Withhold the incident above: the legacy result there is wrong but positive. Run it before accepting a fix that merely clamps negatives to zero.

[Solution debrief](SOLUTION.md)
