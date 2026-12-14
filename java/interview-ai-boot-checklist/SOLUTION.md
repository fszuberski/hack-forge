# Debrief: Evidence expiry checklist

For this exercise all uploaded documents are already available. Eliminate unusable rows before aggregating. The latest usable expiry per kind captures replacement coverage:

```sql
SELECT kind, max(expires_on) AS last_expiry FROM evidence
WHERE applicant = ? AND NOT revoked AND expires_on > ? AND kind IN ('ADDRESS', 'ID')
GROUP BY kind;
```

Subtract the returned kinds from the required set. Only for a complete set, take the minimum of the two maxima. A partial index on `(applicant, kind, expires_on)` where `NOT revoked` is one candidate; check the plan with representative data. Test the day before, on and after the derived boundary.
