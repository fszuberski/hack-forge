# Build It: capture or reverse?

A debit card has a posted balance; a merchant can reserve part of it before settlement. Model one card in memory. All amounts are positive whole cents and fit in a `long`. Choose your API.

**40 minutes, tests first.** From `java/`: `./gradlew :interview-multithreading-card-holds:test`. The starter test checks JUnit and Mockito only.

1. **Reserve (6 min).** Start with 100 cents. Authorizing 70 under hold ID A leaves 100 posted and 30 available. Authorizing another 40 fails without changing either balance.
2. **Release (8 min).** Reversing A restores availability without changing posted funds. Only active holds can be reversed. A successfully authorized ID can never be reused; an insufficient-funds rejection does not consume an ID.
3. **Capture (11 min).** Capture an active hold for a positive amount up to its reserved amount. Debit the capture amount, release the entire hold, and make its ID terminal. Capturing 50 against a hold of 70 leaves 50 posted and 50 available. An oversized capture fails and leaves the hold active.
4. **Race settlement (15 min).** Two authorizations for 70 against 100 cannot both succeed. Race capture of 50 against reversal of the same active 70-cent hold: exactly one succeeds. A balance snapshot must show one complete state, even during settlement.

Final operations must be thread-safe without locks or waiting for funds. Original Revolut-style practice. [Solution notes](SOLUTION.md).
