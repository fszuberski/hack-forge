# Debrief: Partner Hub

Start with `applications/PartnerApplicationController`, `SubmissionService`, `PartnerApplication` and the partner-scoped repository. Bring in `evidence/EvidenceStore` and `timeline/TimelineStore` when you reach those tickets. The direct channel has its own table. Registry matches, notes, contacts and portfolio totals are not submission requirements.

**Counterexample:** Harbor's old verified address belongs to revision 2. At revision 3 the newest address is pending. Upload progress correctly reports two kinds but submission must return 422. Sorting only the verified rows first also loses a later replacement.

```java
// EvidenceStore.history is newest first. Filter by revision before choosing winners.
var latest = new HashMap<String, String>();
for (var item : history) {
    if (item.revision() == currentRevision) {
        latest.putIfAbsent(item.kind(), item.verdict());
    }
}
```

In a public write transaction, use a dedicated `@Lock(PESSIMISTIC_WRITE)` repository query by partner and reference. Acquire that lock before reading state or evidence. Avoid making every read-only dashboard lookup acquire a write lock. Validate the requested revision and state, check the latest evidence, then mutate the managed entity and append its new revision through the timeline store on the same datasource. Propagate write failures so the case update rolls back.

Two ordinary transactions can both read revision 3 before either writes. A row lock serializes the reads; the loser observes revision 4 and returns 409. Test with committed fixtures and separate requests. An alternative is an atomic conditional update with a checked affected-row count. If uploads must also respect the decision boundary, coordinate uploads on the same case row and define which states permit uploading.
