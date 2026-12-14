# Debrief: Beneficial owner replacement

Use a public transactional service operation. Lock the **company** (`SELECT id FROM companies WHERE id = ? FOR UPDATE`) even when no owners exist. Validate IDs with a set and total shares with a long. Delete, insert and read the sorted replacement before returning from that same transaction. Returning a later controller read permits another writer to replace the response.

```java
long total = owners.stream().mapToLong(Owner::basisPoints).sum();
```

Validation failures alone do not prove rollback. One approach is a test-only CHECK scoped to a unique company/person pair that rejects the second valid insert. Let the database exception escape the transaction, then query the old rows using a separate request. Avoid a test-managed transaction that would conceal a partial commit.
