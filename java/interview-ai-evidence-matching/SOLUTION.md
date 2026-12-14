# Debrief: let a check change documents

This is maximum bipartite matching. Keep a map from assigned document to check. For each check try its eligible documents. If one is occupied, try moving the occupant to another eligible document. Mark documents visited **for this attempt**, so the search terminates without excluding them from later attempts.

```java
for (String doc : eligibleDocs.getOrDefault(check, List.of())) {
    if (!visited.add(doc)) continue;
    String occupant = owner.get(doc);
    if (occupant == null || assign(occupant, visited)) {
        owner.put(doc, check);
        return true;
    }
}
return false;
```

Writes occur only when a free endpoint is found and success returns through the call chain. Each successful search increases coverage by one. With ADDRESS on D1, NAME can take D1 by moving ADDRESS to D2. Sorting by fewest choices may help typical inputs, but doesn't establish optimality.

For the tiny oracle, branch on leaving a check unmet or assigning each unused eligible document; take the largest count. Verify actual pairs are eligible, documents are unique and missing IDs complement the assignment, then compare counts. Comparing one exact map incorrectly rejects alternative optima. The augmenting search costs O(checks × (edges + 1)) after indexing eligibility.
