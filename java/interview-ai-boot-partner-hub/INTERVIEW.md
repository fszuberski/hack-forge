# Live pairing: Partner Hub

**60 minutes with an interviewer and a coding assistant.** Run `./gradlew interviewTest` in the extracted build or `./gradlew :interview-ai-boot-partner-hub:interviewTest` from `java/`. Treat the existing migrations as deployed.

## HUB-324 · Resubmissions are reaching review with obsolete evidence

Harbor replaced an address document after a reviewer requested changes. The dashboard showed two uploaded kinds. The partner clicked Submit twice. Operations saw an application in review, no new timeline entry and a revision that advanced twice.

**0–8 min · Find the write path.** Trace `POST /v2/partners/harbor/applications/app-17/submit` with `{"expectedRevision":3}`. Ask AI to identify similarly named code paths before requesting edits. Explain which ones you need and why. Agree with the interviewer on the expected outcome for Harbor's seeded case.

**8–20 min · Enforce the contract.** Missing, null or nonpositive expected revision: 400. Unknown partner/reference pair: 404. Only DRAFT and CHANGES_REQUESTED are eligible and the current revision must equal the supplied one. Otherwise return 409 before checking evidence.

**20–37 min · Check the evidence.** For this application and current revision, require both REGISTRATION and ADDRESS. For each kind only the row with the greatest evidence ID counts. Both must be VERIFIED; missing, pending or rejected evidence returns 422. Other kinds are optional. The existing progress indicator measures uploads and must keep doing so.

**37–53 min · Commit once.** Success returns 200 with the existing response shape, state IN_REVIEW and revision incremented by one. Append one SUBMITTED event at the new revision atomically. Rejections write nothing. Two simultaneous submissions of the same eligible revision must produce one 200, one 409 and one event. Evidence does not change during this race.

**53–60 min · Review and demo.** A proposed assistant patch reuses the upload-progress count and adds `@Transactional` to the submit method. Give one failing history and one concurrent schedule for that proposal. Demonstrate a case you kept out of the prompt. Run both test tasks and explain the scope of the final diff. Identify a separate follow-up if uploads can race submission.

[Debrief after pairing](SOLUTION.md)
