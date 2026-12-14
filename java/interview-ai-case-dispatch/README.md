# Give every partner a turn

Reviewers pull cases from one in-memory dispatcher. A busy partner must not monopolize them. Each submission contains a partner ID and a case ID, both case-sensitive. Calls are sequential. Choose the API.

**60 minutes:** 10 to agree on a scheduling trace with AI, 40 for the tasks, 10 to defend fairness and cost. From `java/`: `./gradlew :interview-ai-case-dispatch:test`.

1. **Serve one partner (7 min).** Queue cases FIFO and dispatch one at a time. Return an empty result immediately if none is pending. With P submitting 1 then 2, the first dispatch returns `(P,1)`.
2. **Rotate partners (12 min).** Maintain a turn order for partners with pending work. A newly active partner joins the tail. After one dispatch, move its partner to the tail if it still has work; otherwise remove it. Submissions `P1,P2,Q1,P3,Q2` before dispatch produce `P1,Q1,P2,Q2,P3`.
3. **Accept work between dispatches (10 min).** Adding work to an already active partner must not buy another turn or change its position. An emptied partner that gets new work joins the tail again. With P and Q still active in order `[Q,P]`, submitting R1 then Q3 leaves the turn order `[Q,P,R]`.
4. **Handle repeat submissions (11 min).** Return `DUPLICATE` for a previously accepted `(partner, case)` pair, even after dispatch. Duplicates consume no turn and never make an inactive partner active. Two partners may use the same case ID. Target constant expected work per submission or dispatch, independent of the number of partners.

**Work with AI:** Ask for the output order of a global FIFO queue and of the proposed scheduler on the same input. Hold back the test where a partner empties, submits a duplicate, and only later submits a new case. Check the sequence, not just the set of dispatched cases.

[Solution debrief](SOLUTION.md)
