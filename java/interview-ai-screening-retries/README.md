# When should the screening provider be called again?

Implement a small in-memory runner for a single verification job. A synchronous provider returns `CLEAR`, `REFER` or `BUSY`, or throws a timeout. `tick(now)` may make **at most one** call. Supply `Instant` explicitly; tests control time and the fake provider. Times are nondecreasing. No threads, sleeps or real requests.

**60 minutes:** 10 to specify the attempt timeline with AI, 40 for the tasks, 10 to replay a missed tick and explain retry safety. From `java/`: `./gradlew :interview-ai-screening-retries:test`.

1. **Start and finish (6 min).** A new job is due on its first tick. `CLEAR` and `REFER` are terminal provider outcomes. Subsequent ticks must make zero provider calls.
2. **Back off (12 min).** `BUSY` and timeout are retryable. After the first failed call, wait 2 seconds; after the second, wait 4 seconds. Measure from the tick that made the call. Before the due instant, return unchanged; at the due instant, try. A late tick never runs several missed attempts at once.
3. **Respect the provider (10 min).** `BUSY` can include a non-negative retry-after duration. Use the longer of this and the local delay. An 8-second hint on attempt one and a call at t=10 followed by a timeout give due times t=8 and t=14 (first tick at t=0).
4. **Stop and inspect (12 min).** Three failed calls exhaust the job; a success on call three still wins. Expose status, calls actually made, and next due instant if waiting for a retry. Terminal jobs have no next due instant. Send the **same job ID** on every attempt so a provider can recognize a replay after a timeout.

**Work with AI:** Ask the assistant to list call times for a late tick. Independently predict `t=0, 1, 10, 10, 13, 14` for the step-three scenario and check the fake's call log as well as the final state.

[Solution debrief](SOLUTION.md)
