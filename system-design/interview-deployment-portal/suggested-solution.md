# Debrief: build once, reconcile production separately

[Open the drawing](suggested-solution.excalidraw). Trace a merge all the way to serving traffic. A green build establishes that an artefact passed tests. Only observed rollout health establishes production success.

## Freeze the inputs

Authenticate `POST /hooks/merge`, deduplicate delivery IDs and create a unique automatic run for `(repo, branch, commit, pipelineDigest)`. Resolve the pipeline at that commit, pin dependencies and record the triggering actor. Establish revision order from the protected branch history, not webhook arrival time. Reconcile missed events against the branch head.

Validate the pipeline as an acyclic task graph. Store `run(id, revision, pipelineDigest, status)` and `task(run, name, dependencies, attempt, leaseUntil, status, logRef)`. Commit ready work with the transition that unlocks it. `GET /runs/{id}` returns task states and authorised log links. Stream logs to object storage by attempt so failed retries remain inspectable.

## Lease compute, fence results

Pull from per-team queues with weighted fair scheduling, concurrency caps and reserved rollback capacity. Isolate build jobs from production permissions. Each claim increments an attempt number. Heartbeats extend only a current lease. Accept completion only for the active, unexpired attempt on a non-cancelled run. Requeue expired work; late results cannot unlock tasks.

Demand is **1,800 runner-minutes/minute** versus 600 available. After ten minutes the backlog grows by 12,000 runner-minutes, about 2,000 builds at six minutes each. Scaling to 1,800 just keeps pace. Bound queues, scale on oldest ready age and supersede obsolete unstarted builds where permitted.

## Promote by digest

Publish an immutable artefact and provenance. Test that digest in staging. A release controller alone can update `target(service, env, generation, desiredDigest, stableDigest, observedDigest, step)`. Check current branch eligibility, staging evidence and target generation in a conditional transaction. Each desired change increases the generation. The deployment target must reject stale generations too; a database lease alone cannot stop a delayed external call.

B wins because it is the eligible head, not because it finished first. B's webhook replay finds the same run. A's expired attempt cannot complete; even a legitimate retry of A cannot replace B. Cancellation stops new tasks and invalidates leases. If already deploying, issue a new desired generation to return to the stable digest.

## Crash during a canary

Record a 5% traffic target, apply it idempotently and read actual weights after restart. Compare error rate and latency to the stable cohort over a minimum sample window. Pause on missing data. On regression create a **new generation** targeting the last healthy digest, restore traffic and verify recovery. Log actor, reason, generations, digests and metric evidence for every transition.

**Interview tip:** rollback changes the running binary, not the database history. Use expand–migrate–contract so old and new binaries coexist during rollout. For an incompatible migration stop automatic reversal and invoke a tested recovery or forward-fix plan.
