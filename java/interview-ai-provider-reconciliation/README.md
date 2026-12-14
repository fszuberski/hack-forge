# Which identity cases need reconciliation?

An operations engineer suspects missing webhooks. Compare two lists of historical observations, one from the application and one from its verification provider. A row is `(partnerId, caseId, observedAt, status)`, where time is an `Instant` and status is `CLEAR` or `REVIEW`. All identifiers are case-sensitive. Produce a **read-only report**; don't repair data.

**60 minutes:** 10 to work through one report by hand and plan with AI, 40 for the four tasks, 10 to compare both implementations and defend the complexity. From `java/`: `./gradlew :interview-ai-provider-reconciliation:test`.

1. **Compare one partner (8 min).** Initially each side has at most one row per case. Emit a finding for `LOCAL_ONLY`, `PROVIDER_ONLY` or `DISAGREE`; omit matches. Local `A:CLEAR, B:REVIEW`, provider `B:CLEAR, C:REVIEW` gives `A:LOCAL_ONLY, B:DISAGREE, C:PROVIDER_ONLY`.
2. **Compare as of a cutoff (12 min).** On each side independently select the latest observation **at or before** the cutoff per `(partnerId, caseId)`. Input order is arbitrary. A side with only future rows counts as missing. Never match different partners' cases. A status that arrives exactly at the cutoff counts.
3. **Report ambiguous evidence (10 min).** Identical rows at the winning timestamp collapse. Conflicting statuses on the same side at its winning timestamp produce one `AMBIGUOUS` finding, even if the other side is missing. Older conflicts cease to matter once a later eligible row exists. Sort findings by partner ID, then case ID in natural string order.
4. **Scale while preserving the report (10 min).** Aim for one pass per input plus sorting the findings. Check an optimized implementation against a simple grouping/scanning oracle on small shuffled histories. For a larger fixture with 10,000 matching cases and one extra provider case, assert the single finding; explain runtime and space without a stopwatch threshold.

**Work with AI:** Ask for an optimization only after the cutoff tests pass. Give the assistant the existing tests; keep one hand-calculated history for independent verification. Ask which property of its merge makes the result independent of input order.

[Solution debrief](SOLUTION.md)
