# Approve the evidence the reviewer actually saw

Model one application in memory. An automated check proposes `CLEAR` or `REFER`; only a human decision can approve an account in this exercise. Evidence versions are positive, strictly increasing integers, but need not be consecutive. Calls are sequential.

**60 minutes:** 10 to model transitions with the assistant, 40 for the four tasks, 10 to walk through the audit history and discuss competing reviewers. From `java/`: `./gradlew :interview-ai-review-decisions:test`.

1. **Submit evidence (7 min).** Start at `EMPTY`. Either proposal creates `AWAITING_REVIEW` with its version. A `CLEAR` proposal alone cannot approve. Reject equal or older versions without changing anything.
2. **Decide (10 min).** A reviewer supplies an opaque reviewer ID, the version on their screen and `APPROVE` or `DECLINE`. Accept only while awaiting review of exactly that version. Record the corresponding `APPROVED` or `DECLINED` state. A second decision on the same evidence fails.
3. **Reopen (10 min).** Newer evidence reopens review from any state. Approve v2, submit v5 and attempt a decline from the old v2 screen: it fails and v5 remains pending. A fresh decision on v5 may succeed independently of the proposal.
4. **Explain the history (13 min).** Expose an immutable ordered snapshot of accepted transitions: version, previous and next state, actor (`SYSTEM` or reviewer ID), and reason code (the proposal or decision). Rejections add no entries. A previously returned history must not grow when another decision is accepted. Reviewer IDs never equal `SYSTEM`.

**Work with AI:** Ask it to enumerate legal transitions. Pick a transition it omitted or one it allowed too broadly and test it through the public API. Explain to an operations reviewer why yesterday's approval no longer applies using only the history.

[Solution debrief](SOLUTION.md)
