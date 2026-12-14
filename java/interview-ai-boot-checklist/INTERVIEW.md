# Live brief: Evidence expiry checklist

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Honor expiry (10 min).** A document is usable only before `expires_on` and while not revoked. The report uses the requested `on` date, not today. Keep missing kinds sorted.
2. **Handle replacements (10 min).** One usable row satisfies its kind even when a newer upload was revoked. Unknown kinds never count. A case with no evidence returns both missing kinds, not 404. Demonstrate isolation between applicants.
3. **Explain readiness (15 min).** Add `validUntil` to the response: null if incomplete; otherwise the first date the checklist becomes incomplete if nothing changes. ID expires Jan 1 and Mar 1, ADDRESS Feb 1: the complete checklist expires Feb 1.
4. **Scale (15 min).** Return at most one database result row per required kind instead of loading every document. Preserve the previous examples and propose an index for a large evidence table.

Have AI predict the result of taking the earliest date across every upload. Challenge it with overlapping replacements and a revoked future document.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-checklist:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
