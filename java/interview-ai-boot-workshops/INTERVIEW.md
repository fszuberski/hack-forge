# AI-assisted pair coding: Workshop enrolment

**First 5 minutes:** Use the README prompt. Agree with the interviewer on what a seat count represents and give AI one example of a multi-seat enrolment. Ask for a plan that respects the existing schema. Treat V1 and V2 as deployed.

**Next 50 minutes:** Implement one ticket at a time. Ask AI to help build the test fixture, but calculate the expected availability yourself.

1. **ART-41 · Validate enrolments (10 min).** Require nonblank name and member code, and 1–4 seats. Return 400 on invalid input, 404 for an unknown workshop. Member codes are lowercase slugs. A member can enrol only once per workshop (409).
2. **ART-42 · Enforce capacity (20 min).** Sum seats, not bookings. Return 409 without a partial allocation when there is insufficient space. Implement `GET /v1/workshops/{code}/availability` returning `{"remaining":n}` or 404. Pre-existing bookings count.
3. **ART-43 · Last seats (20 min).** Race two different members each requesting two of the last three seats. Exactly one gets 201 and one gets 409; availability must read one. Demonstrate rollback if a duplicate member request fails after checking capacity.

### AI review during ART-43

An assistant offers this test fragment. Each callable submits a different two-seat request and returns its HTTP status.

```java
int a = pool.submit(first).get();
int b = pool.submit(second).get();
assertThat(List.of(a, b)).contains(201);
```

Tell the interviewer which faulty implementations could pass. Ask AI to revise the test for Java 17, with a coordinated start, bounded waits and worker failures visible to JUnit. Check that the fixture is committed before the workers begin.

**Independent check:** Predict the two statuses, total stored seats and availability. Then retry the winning member's request and check the totals again. Explain why a green test by itself cannot prove every interleaving safe.

**Final 5 minutes:** Demonstrate the revised test and identify the database operation protecting the last seats. Agree on a follow-up ticket for an unrelated defect.

Run `./gradlew interviewTest` in the ZIP or `./gradlew :interview-ai-boot-workshops:interviewTest` from `java/`. The supplied examples start red. Add coverage for the remaining contract and run `test` too. [Debrief after the session](SOLUTION.md).
