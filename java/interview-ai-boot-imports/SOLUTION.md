# Debrief: Embedded customer batch import

The batch size is a request constraint; a bad country is a row outcome. Keep those different from a database exception. In a transaction iterate rows in order. Validate first, then use the existing unique key and conflict-tolerant insert. For an insert that returned zero:

```sql
SELECT country FROM customers WHERE partner = ? AND reference = ?;
```

Compare the stored country with the current input. Do not catch database failures as INVALID. If optimizing, track the first valid occurrence of each stripped reference and keep the original row indexes. Fetch existing records in bulk and account for concurrent inserts before assigning final statuses. A map that keeps only the last occurrence destroys the per-row contract.
