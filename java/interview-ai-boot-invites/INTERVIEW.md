# Live brief: Onboarding invitations

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Expire (10 min).** A nonblank applicant is required (400). Unknown invitation: 404. Reject an unused invitation with 410 at or after `expires_at`. Test the last valid second and exact boundary with a supplied clock.
2. **Preserve the receipt (12 min).** Persist `redeemedAt` with the first claimant. A repeat by that applicant returns 200 with the original receipt, even after expiry. Another applicant gets 409 even after expiry.
3. **Revoke (12 min).** Add `POST /invitations/{id}/revoke` without a body. Revoke any unclaimed invitation, even an expired one; repeated revocation returns 204. Claimed: 409, unknown: 404. Redeeming a revoked invitation returns 410.
4. **Race (16 min).** Race revocation and redemption of a fresh invitation. The only possible status pairs (revoke, redeem) are (204,410) and (409,200). Check persisted state. Explain which time is used if a request waits for the row.

Ask AI for the order of the guards. Replay yesterday's successful redemption after the deadline and compare the entire receipt.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-invites:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
