# Which verification checks can start together?

A partner supplies a workflow as `check ID → set of prerequisite IDs`. Produce a list of **waves**: all checks in a wave can start together once every earlier wave has finished. You're writing a planner, not an executor. IDs are non-empty case-sensitive strings.

**60 minutes:** 10 to sketch a workflow and compare plans with AI, 40 for the four tasks, 10 to demonstrate cycle handling and explain scaling. From `java/`: `./gradlew :interview-ai-check-planner:test`.

1. **Independent checks (6 min).** An empty plan has no waves. With `IDENTITY: {}` and `REGISTRY: {}`, return `[[IDENTITY, REGISTRY]]`. Sort IDs within a wave by natural string order regardless of input order.
2. **Fan out and join (14 min).** Add `OWNERS: {REGISTRY}` and `DECIDE: {IDENTITY, OWNERS}`. Expect `[[IDENTITY, REGISTRY], [OWNERS], [DECIDE]]`. Each check appears exactly once, in its earliest possible wave.
3. **Reject a broken workflow (10 min).** Reject an undeclared prerequisite, a self-reference or any cycle, even in a disconnected component. Signal invalid input without returning a partial plan. A valid plan need not have a single root or a single final check.
4. **Handle scale (10 min).** Plan a chain of 10,000 checks without stack overflow or rescanning every remaining check per wave. Test the number of waves and both endpoints. Explain the cost of visiting dependencies separately from sorting the results.

**Work with AI:** Ask for two candidate approaches using only the input shape and requirements. Pick one and predict the result for `A: {}, B: {A}, Z: {}` before running it. Review whether the implementation distinguishes “starts now” from “became runnable during this wave”.

[Solution debrief](SOLUTION.md)
