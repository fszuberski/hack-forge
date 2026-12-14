# Can these documents satisfy all the checks?

A synthetic checklist names required checks. Each document lists the checks it can satisfy. In this exercise one document may cover **at most one** check. Return an assignment of check ID to document ID. IDs are unique within each input list; only required checks count. No document parsing.

**60 minutes:** 10 to compare assignments by hand, 40 for the tasks, 10 to validate the assistant's algorithm against a small oracle. From `java/`: `./gradlew :interview-ai-evidence-matching:test`.

1. **One check (6 min).** A document eligible for `ADDRESS` can cover it; a document eligible only for `NAME` cannot. An empty checklist produces an empty assignment.
2. **Allocate without reuse (10 min).** Support multiple checks and documents. With two required checks and a single document eligible for both, return one covered check and report the other as missing. Either choice is valid; missing IDs are sorted.
3. **Maximize coverage (14 min).** With `D1:{ADDRESS,NAME}` and `D2:{ADDRESS}`, cover both checks regardless of input order. For any input, cover the maximum possible number, even when full coverage is impossible. Different maximum assignments are acceptable.
4. **Verify and scale (10 min).** Compare the coverage count against exhaustive search on fixtures of up to six checks and six documents. Also exercise a larger fixture: 100 checks each eligible for the same 99 documents. Cover 99 distinct checks without reusing a document. Don't run the exhaustive oracle on that fixture.

**Work with AI:** Ask for a greedy strategy, then test it against a case in which keeping its first choice costs an otherwise coverable check. In review, distinguish checking the assignment's validity from checking its optimality.

[Solution debrief](SOLUTION.md)
