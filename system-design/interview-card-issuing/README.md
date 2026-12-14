# Design It: did we order two cards?

A customer orders a physical debit card in the app. A manufacturer prints it and arranges delivery. Design ordering, tracking and activation. An existing card service supplies an opaque card reference and controls whether it can be used.

**60 minutes.** Draw the app, bank and manufacturer boundaries. Assume 100,000 orders/day, a peak of 40 orders/s and a printer quota of 50 requests/s including status checks.

1. **Agree on the promise (8 min).** What does “order received” mean? Which address is used if the customer moves tomorrow? Give the app a durable reference within 300 ms at p95.
2. **Place one order (12 min).** Define the API and records. The app retries after losing the response. Then it reuses the same request ID with another address. Show both results.
3. **Track the parcel (20 min).** The printer accepts a customer-supplied reference, supports lookup and sends callbacks. `DELIVERED` arrives before `SHIPPED`; another parcel gets no callbacks. Show how activation works.
4. **Lose the printer (20 min).** A submission times out after the printer may have accepted it. It goes offline for 30 minutes at peak. A second printer is healthy. Decide which orders you can reroute, estimate recovery time and explain what support can see.

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
