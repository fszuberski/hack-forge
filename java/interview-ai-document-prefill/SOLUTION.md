# Debrief: absence and an explicit blank are different

Work one recognized field at a time. Settle customer ownership before resolving extractor evidence:

```java
if (customerFields.containsKey(field)) {
    draft.put(field, customerFields.get(field));
    outcomes.put(field, Outcome.CUSTOMER);
    continue;
}
```

For an unowned field, discard ineligible suggestions. Find the maximum remaining score and collect the **distinct stripped values at that score**. Zero values gives `NO_EVIDENCE`; one gives `PREFILLED`; more than one gives `CONFLICT` and no draft key. `max(comparingInt(...))` alone quietly chooses a winner on a tie. Use `Map.copyOf` on both results before returning; a read-only view over a reused mutable map isn't a snapshot.

**Small evaluation set:** at scores `89,90` only the second value counts. At `95,95`, `"GB"` and `" GB "` agree but `"GB"` and `"gb"` conflict. With customer input `country=""`, both pairs yield an empty-string draft value and `CUSTOMER`. Assert the *whole* outcome map, including `legalName=NO_EVIDENCE`; this catches reports that accidentally include extracted values or omit empty fields. These checks evaluate the merge policy, not the extractor's accuracy.
