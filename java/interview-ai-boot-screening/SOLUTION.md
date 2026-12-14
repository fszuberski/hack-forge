# Debrief: Two-provider screening

Normalize each provider response at its boundary, catching only the expected offline exception. Compute the decision with a small pure function:

```java
if (identity == MATCH || registry == MATCH) return REVIEW;
if (identity == UNAVAILABLE || registry == UNAVAILABLE) return PENDING;
return CLEAR;
```

Keep network work outside database transactions. Write the two codes and decision in one upsert only after both results are available. Update the explicit column list as well as `ON CONFLICT`. A broad catch returning CLEAR would turn a provider outage into a false clearance. A mock throwing an unrelated exception is useful for proving that the previous row survives.
