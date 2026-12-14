# Design It: one account, three regions

A digital bank operates in Europe, North America and Asia. A customer travelling abroad wants a fast balance screen and can initiate payments from any region. Design data placement, replication and failover. Assume the three regions may store the account data for this exercise.

**60 minutes.** Peak load is 120,000 balance reads/s and 8,000 debits/s globally. A local read takes 15 ms; inter-region round trips take 90–180 ms. The product asks for a 50 ms p95 balance screen and no loss of acknowledged debits after any one region fails.

1. **Classify reads (8 min).** Is a balance used for display equivalent to one used for approval? Negotiate a freshness contract and a latency target for each.
2. **Route operations (12 min).** Place account A in Europe. The owner spends €30 from North America, then immediately refreshes in Asia. Show the request, response and version seen on screen.
3. **Partition the network (20 min).** A has €100. Europe becomes isolated as Europe and Asia each receive an €80 debit. Decide what each region may acknowledge, how leadership changes and what happens to retries.
4. **Transfer between homes (20 min).** A sends €40 to B on another shard. The source survives but the destination is unreachable for an hour. Explain conservation of funds, status, recovery and the cost of requiring instant atomic visibility instead.

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
