# Debrief: Onboarding invitations

Store a nullable redemption time and a revocation marker alongside the applicant. Under a transaction, lock by ID and handle an existing claimant before checking time. For a fresh claim, sample the injected clock once after acquiring the lock:

```java
long now = clock.instant().getEpochSecond();
if (revoked || now >= expiresAt) return GONE;
```

Use the same `now` for persistence and the response. Apply the same row lock to revocation, and reject it if a claimant exists. A check constraint can prevent simultaneous redeemed and revoked state. Two requests that each check an unlocked snapshot can otherwise both report success.
