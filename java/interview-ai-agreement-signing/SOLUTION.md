# Debrief: requirements and progress answer different questions

Keep the offered version and an immutable copy of its **full** required set. Track signatures for only that version in a separate set. For an equal-version publication compare the new required set with the full set, never with the unsigned remainder. A valid higher version replaces the offer and starts with an empty signed set.

```java
var unsigned = required.stream()
        .filter(id -> !signed.contains(id))
        .sorted()
        .toList();
```

Check version and membership before adding to `signed`. The boolean returned by `Set.add` distinguishes a first signature from a replay. An empty initial set must not make an application ready before terms were offered.

**Regression sequence:** offer `{A,B}`, sign A, republish `{B,A}` at the same version, then sign B. The last call makes the application ready. Now republish `{A}` at the same version: it must fail and the application stays ready. A model that stores only a count cannot tell a duplicate signer from the missing signer.
