# Who owns the applicant?

For one synthetic business application, accept a directory of companies and people. Each company lists its **direct owners** and their shares in integer basis points (10,000 = 100%). People are leaves. An unlisted share is unknown; never redistribute it. Use the fictional review threshold below.

**60 minutes:** 10 to draw an ownership diagram with AI, 40 for the tasks, 10 to explain one disputed result. From `java/`: `./gradlew :interview-ai-ownership-trace:test`.

1. **Direct owners (7 min).** Starting at the applicant company, return person IDs whose total ownership is at least 25%, sorted by ID. With `Ada:2500, Bo:2499`, return `[Ada]`.
2. **Indirect ownership (10 min).** Multiply shares along a chain. A 50% stake in the applicant held by a company half-owned by Ada gives Ada exactly 25%. A company with no listed owners contributes no people.
3. **Converging paths (13 min).** Add contributions for the same person *before* applying the threshold. The applicant is owned equally by L and R, each 40% owned by holding company H, which is 80% owned by Ada. Her total is 32%, not 16%. Expose exact totals for all reachable people, including those below threshold. Never round an intermediate share.
4. **Validate the reachable directory (10 min).** Reject a cycle, missing owner, duplicate owner within one list, non-positive share, or direct shares totaling over 10,000. Return no partial report. Ignore unrelated companies. Assume the root exists, is a company, and there are at most 50 reachable nodes.

**Work with AI:** Ask for a traversal that avoids repeated work. Draw the L/R/H case yourself and use it to test whether the proposal skips work or accidentally skips ownership.

[Solution debrief](SOLUTION.md)
