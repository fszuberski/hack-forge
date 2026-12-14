# Design It: ship the right revision

Build an internal developer portal for a bank. A team puts a pipeline definition in its repository. A merge should run tests, build an artefact, deploy to staging and promote to production if automated checks pass. Developers need progress, logs, cancellation and rollback.

**60 minutes.** There are 2,000 services. During a burst, 300 merges/minute each require six runner-minutes of build and test work. The initial pool has 600 single-job runners. Production changes must be attributable to a commit and pipeline version.

1. **Follow one merge (8 min).** Which inputs are fixed for the run? What exactly gets promoted? Define the production success condition and the failure seen by the developer.
2. **Schedule at scale (12 min).** Design the trigger, run model and worker protocol. Estimate queue growth over ten minutes. A team submits 1,000 jobs at once. Keep other teams moving.
3. **Race two releases (20 min).** Revision B follows A on the main branch. B finishes first. A's worker loses its lease and later reports success. The source control system redelivers B's webhook. Show the resulting production version.
4. **Roll back (20 min).** B passes staging but production errors rise during rollout. The controller crashes after changing traffic. Recover automatically and show the audit trail. Explain what happens if B also ran a database migration.

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
