# Debrief: approval belongs to a version

Store current state and evidence version. A submission guard checks only that the version advances. Its destination is always `AWAITING_REVIEW`, even for `CLEAR` and even after approval. The decision guard is different:

```java
if (state != State.AWAITING_REVIEW || reviewedVersion != currentVersion) {
    return false;
}
```

After a guard succeeds, capture the old state and apply one transition with its actor and reason. Return `List.copyOf(history)` with immutable history entries. The entry for replacing pending v2 with pending v5 is meaningful even though both state labels are identical: the evidence under review changed.

**Trace:** submit v2 `CLEAR` → approve v2 → submit v5 `REFER` → decline v2 → approve v5. There are four history entries. The last identifies the human who approved v5; the stale decline has no entry. Check an earlier history snapshot as well as the final count. Comparing only the final state would miss a stale decision that was accepted and subsequently overwritten.

If two reviewers run on different service instances, a read followed by an unconditional write is insufficient. A conditional update on application ID, state **and evidence version**, committed with its audit insert, preserves this exercise's acceptance rule.
