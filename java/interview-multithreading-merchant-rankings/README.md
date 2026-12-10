# Build It: which merchants lead?

Build an in-memory spending leaderboard in one currency. Purchases have a unique ID, a merchant name, and a positive amount in cents. Assume sums fit in a `long`.

**40 minutes, tests first.** From `java/`: `./gradlew :interview-multithreading-merchant-rankings:test`.

1. **Record (6 min).** Accept a purchase once. Repeating an ID, even with a different payload, fails and preserves the original. Unknown merchants have zero spend.
2. **Rank (9 min).** Return the first `k` merchants by total descending, breaking ties by merchant name in natural string order. Omit merchants with no purchases. `k=0` returns empty; oversized `k` returns all.
3. **Correct (10 min).** Replace an existing purchase's merchant and amount. Unknown IDs fail unchanged. Move the only purchase at A (700 cents) to B for 500: A disappears and B gains 500.
4. **Read during updates (15 min).** A ranking racing the correction must match the complete old or new ranking, never both or neither for that purchase. Concurrent recordings of different IDs for one merchant must both count. Previously returned rankings remain unchanged.

Make reads and writes thread-safe without locks. Original Revolut-style practice. [Solution notes](SOLUTION.md).
