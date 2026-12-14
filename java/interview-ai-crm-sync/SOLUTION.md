# Debrief: an acknowledgement advances the checkpoint

Skip offsets at or before the checkpoint. Track the last acknowledged offset as a local variable; don't derive the next offset using list position or arithmetic. One feed means the source offset alone identifies a delivery. For multiple feeds the namespace would matter:

```java
record DeliveryKey(String feedId, long offset) {}
```

Stop at the first timeout and return the previous acknowledgement. A timeout does not say whether the effect happened. In the fake CRM, remember applied keys and apply the update once, then simulate losing the acknowledgement. On repeat, acknowledge without applying again. Store that memory in the fake CRM, not in the worker being restarted.

**Check the trace:** rows `2/C/NEW`, `5/C/READY`, `9/D/NEW`; apply 5 then time out. After retry from 2 the attempt log is `[2,5,5,9]`, the effect log `[2,5,9]`, and C is `READY`. A key derived only from C loses its second update. A random key per retry duplicates it. Without recipient-side idempotency, checkpointing alone cannot promise one remote effect.
