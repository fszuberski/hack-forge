# Should operations adopt the new review policy?

An onboarding team wants fewer manual reviews. Compare a baseline policy with a candidate using labeled synthetic cases. The human label is `SAFE` or `NEEDS_REVIEW`; each policy predicts `CLEAR` or `REVIEW`. Assess offline results only. The rollout rule below is fictional and intentionally conservative.

**60 minutes:** 10 to work out an evaluation table with AI, 40 for the tasks, 10 to explain a release decision to operations. From `java/`: `./gradlew :interview-ai-screening-evaluation:test`.

1. **Count outcomes (8 min).** For one policy return total, number sent to review, and false clears (`NEEDS_REVIEW` predicted `CLEAR`). A policy that clears every case has zero reviews, not necessarily zero errors.
2. **Pair by case ID (12 min).** Labels, baseline predictions and candidate predictions arrive as three unordered lists of `(caseId, value)`. Require exactly one row per ID in each and identical ID sets. Any duplicate, missing or extra ID makes the evaluation invalid; return no partial metrics. Input permutation cannot change the report.
3. **Find new mistakes (10 min).** Return the sorted IDs that baseline correctly sent to review but candidate falsely cleared. In a set of two `NEEDS_REVIEW` cases A and B, baseline clearing A and candidate clearing B produces `[B]`, even though both policies have one false clear.
4. **Make a decision (10 min).** Return `ADOPT` only for non-empty valid data, at least one fewer candidate review overall and **zero newly false-cleared cases**. Otherwise return `HOLD` for valid data, including empty data. Invalid data remains an error. Include both policies' counts so operations can explain the result.

**Work with AI:** Ask the assistant to propose a rollout gate from aggregate counts, then give it the actual rule. Build a case where total false clears are unchanged and workload falls but the decision must still be `HOLD`. Demonstrate why inspecting IDs matters.

[Solution debrief](SOLUTION.md)
