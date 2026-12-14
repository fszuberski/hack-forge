# Design It: when does travel cover start?

Customers opt into automatic travel insurance. An existing mobile service supplies country observations. An insurer issues and ends policies. Design a backend that recognises a trip, requests cover and tells the customer when it is actually active.

**60 minutes.** Assume 2 million opted-in customers reporting every five minutes. Home country is fixed for this exercise. Two consecutive foreign observations at least 10 minutes apart qualify a trip. A home observation ends it. Foreign-to-foreign travel is one trip.

1. **Clarify time and consent (8 min).** Can cover be backdated? What if a phone is offline? Distinguish travel detection, enrolment and confirmed coverage. Choose how much location data to retain.
2. **Detect a trip (12 min).** A UK resident reports FR at 09:00, FR at 09:05 and BE at 09:10. Interpret the rule explicitly. Reports can arrive up to two minutes late, twice or in the wrong order.
3. **Enrol once (20 min).** Design the records and insurer contract. A request times out while the traveller changes country. The insurer later sends two confirmations. Prevent duplicate policy purchases.
4. **End the trip (20 min).** The customer opts out during submission. A home report arrives, then a late activation. Explain what happens to cover, the bill and the customer message. What if enrolment never completes?

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
