# Debrief: validate the chain before trusting a denial reason

Index immutable policy records by ID. Copy the set where it enters the directory:

```java
record Policy(String parent, Set<String> countries) {
    Policy {
        countries = Set.copyOf(countries);
    }
}
```

Walk from the requester toward its root using a visited-ID set. Handle unknown requester separately. Record the **first** denying ID, but continue: missing ancestors and cycles override ordinary policy denials. At a real root return the recorded denial or an allow. An iterative walk uses O(depth) time and space and does not depend on the JVM stack.

Try a non-root that names itself as parent and allows the requested country. Try the same chain with an empty allowlist. Both must produce `INVALID_CHAIN`, not two different reasons. A lookup-local visited set keeps later queries independent. Direct traversal makes a parent's edits visible immediately; caching requires descendant invalidation, including after reparenting.
