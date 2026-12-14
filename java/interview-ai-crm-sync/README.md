# Resume a Salesforce sync after a timeout

A worker reads an immutable, ordered feed of synthetic onboarding updates `(offset, caseId, status)`. Offsets are distinct, positive, strictly increasing and may have gaps. A CRM adapter accepts an upsert with a delivery key and either acknowledges it or throws a timeout. Process a single feed sequentially using a fake adapter.

**60 minutes:** 10 to draw the failure sequence with AI, 40 for the tasks, 10 to replay the ambiguous timeout and discuss guarantees. From `java/`: `./gradlew :interview-ai-crm-sync:test`.

1. **Send a page (8 min).** Given a checkpoint (initially 0) and a positive limit, send up to that many later rows, in offset order. Return the last acknowledged offset, or the input checkpoint if nothing was acknowledged. With `[2,5,9]` and limit two the first checkpoint is 5.
2. **Stop on failure (10 min).** After offset 2 is acknowledged and 5 times out, return checkpoint 2 with a retry-needed signal; do not send 9. On the next run from 2, send 5 before 9. A run with no timeout clears the signal.
3. **Handle ambiguous success (12 min).** The fake CRM can apply offset 5 and then time out. On retry it acknowledges the same delivery key without applying the effect twice. Supply a stable key unique **per feed update**, not per case or per attempt. Verify the actual applied changes: two legitimate updates to one case must both count.
4. **Handle restarts (10 min).** Construct a new worker with only the feed, the same CRM and the caller's saved checkpoint. Replaying even from checkpoint 0 must converge to the same CRM state and number of applied updates. Assert delivery attempts separately from effects.

**Work with AI:** Ask for a suggested checkpoint placement before showing it the timeout scenario. Review the proposal against both “timeout before apply” and “apply then timeout”. Explain which guarantee comes from the worker and which comes from the recipient.

[Solution debrief](SOLUTION.md)
