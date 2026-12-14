# Design It: where did the €70 go?

Design a digital wallet for instant transfers between existing customers. Each has one euro account. Funds are already loaded. Users can check their balance, send money and page through their history. No overdrafts, fees or external payment networks.

**60 minutes.** Assume 10 million accounts, 5 million successful transfers/day, 2,000 peak transfers/s and ten balance reads per transfer. Target p99 under 250 ms for an in-region transfer.

1. **Define success (8 min).** When can the recipient spend the funds? Which screens may lag? What must remain true of the total balance?
2. **Choose the write model (12 min).** Specify a transfer, balance query and statement page. Explain the keys and indexes. Estimate a year of ledger storage at 200 bytes per posting.
3. **Race two phones (20 min).** Ana has €100. Requests K and L each send €70 to different people. Meanwhile another user sends money back in the opposite direction. Show where the database makes each decision.
4. **Lose the response (20 min).** K commits, its HTTP response disappears and the process dies before notifying the recipient. Replay K, then change its amount. A popular account now receives 40% of peak traffic. What breaks first?

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
