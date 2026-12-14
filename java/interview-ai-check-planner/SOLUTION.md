# Debrief: freeze the current wave

Count each check's prerequisites and index dependents by prerequisite. Reject references to missing keys while building the index. Start with **all** zero-count checks. Process each completed wave into a fresh list; a check reaching zero belongs to the *next* wave.

```java
while (!ready.isEmpty()) {
    ready.sort(Comparator.naturalOrder());
    waves.add(List.copyOf(ready));
    var next = new ArrayList<String>();
    for (String id : ready) {
        for (String dependent : dependents.getOrDefault(id, List.of())) {
            if (remaining.merge(dependent, -1, Integer::sum) == 0) {
                next.add(dependent);
            }
        }
    }
    processed += ready.size();
    ready = next;
}
```

If `processed` differs from the declared check count, reject the entire plan. Returning the waves so far would let a valid root conceal a separate cycle. With `A` and `Z` ready and `B` depending on `A`, draining one live priority queue can yield the valid topological *order* `A,B,Z` but the wrong first *wave*. The oracle is `[[A,Z],[B]]`.

For V checks and E prerequisite references, building and traversing the indexes costs O(V+E); sorting costs the sum of `w log w` over wave sizes, at most O(V log V). A chain has singleton waves. Recursion depth and wall-clock timing assertions are unnecessary.
