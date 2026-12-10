# Build It: one-shot price alerts

A customer arms an alert for an instrument at a target price. A price tick returns the IDs it fires; there are no callbacks. Prices are positive whole units. Each registration attempt uses a new alert ID.

**40 minutes, tests first.** From `java/`: `./gradlew :interview-multithreading-price-alerts:test`.

1. **Trigger (6 min).** Arm A for EUR at 105. A tick at 104 fires nothing; a tick at 105 returns A. A later tick at 110 does not return A again. Registration considers only future ticks.
2. **Select alerts (8 min).** A tick fires *all* armed alerts for its instrument whose target is at most the tick price. Returned IDs are unordered. Alerts for other instruments or higher targets remain armed.
3. **Cancel (10 min).** Cancelling an armed alert succeeds once. Cancelling an unknown, fired, or already cancelled alert fails. A cancelled alert never fires.
4. **Race ticks and cancellation (16 min).** Two qualifying ticks racing for the same set of alerts must give the whole set to one caller and an empty set to the other. When cancellation races a qualifying tick for a single alert, either the cancellation succeeds or the tick returns its ID, never both.

Calls must finish without waiting for another price or taking a lock. Original Revolut-style practice. [Solution notes](SOLUTION.md).
