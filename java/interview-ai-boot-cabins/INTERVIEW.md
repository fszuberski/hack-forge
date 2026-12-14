# AI-assisted pair coding: Ferry cabin reservations

**First 5 minutes:** Use the README prompt. Agree with the interviewer on the existing single-cabin contract. Ask AI to identify the smallest changes needed for SEA-83, keeping that successful response compatible. Treat V1 and V2 as deployed.

**Next 50 minutes:** Share one ticket at a time. Ask for an HTTP example and the proposed transaction boundary before the group implementation.

1. **SEA-83 · Protect the existing endpoint (10 min).** Reject missing or blank name/sailing, decks outside 1–3 and cabins outside 1–20 with 400. A taken cabin on the same sailing and deck is 409. Keep the existing single-cabin 201 response.
2. **SEA-84 · Book neighbours (20 min).** Add `POST /v1/cabins/group` accepting the same JSON plus `count` as a decimal string from 2 to 5. `cabin` is the first cabin. Reject crossing a deck boundary with 400. Return 201 with a JSON array of individual confirmations in ascending order, each with a distinct reference.
3. **SEA-85 · Keep groups intact (20 min).** If any cabin is already taken, return 409 and leave the others available. Demonstrate rollback on a collision in the middle and discuss how a competing single-cabin booking is handled. No splitting or searching for alternate cabins.

### AI review during SEA-84 and SEA-85

An assistant suggests the following controller code because `service.create` is already transactional:

```java
var confirmations = new ArrayList<Confirmation>();
for (CreateRequest cabin : requests) {
    confirmations.add(service.create(cabin));
}
return confirmations;
```

Sketch the commits if cabin 8 is occupied and a group asks for 7–9. Ask AI to revise the patch and explain where Spring opens and completes the transaction. Check its claim against the actual call path.

**Independent check:** Occupy the *last* cabin of a five-cabin group. After the failed group request, book each of the first four through the original endpoint. Keep this test outside a test-managed transaction.

**Final 5 minutes:** Demonstrate the rollback evidence and explain why the HTTP status alone was insufficient. Agree on a follow-up ticket for an unrelated defect.

Run `./gradlew interviewTest` in the ZIP or `./gradlew :interview-ai-boot-cabins:interviewTest` from `java/`. The supplied examples start red. Add coverage for the remaining contract and run `test` too. [Debrief after the session](SOLUTION.md).
