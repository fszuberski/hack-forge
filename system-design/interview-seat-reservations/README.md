# Design It: five minutes to pay for two seats

Sell assigned seats for a show. Unlike a hotel aggregator, you control all inventory. Customers select up to six seats, hold them for five minutes and pay through an external payment provider. A group must get all requested seats or none.

**60 minutes.** A popular show has 20,000 seats. At launch 100,000 people open the map in ten seconds and 5,000 hold requests/s hit one show. The map can lag by two seconds.

1. **Define the clock (8 min).** When do the five minutes begin? Can a customer win by starting payment before expiry? Define success and what other viewers see.
2. **Hold together (12 min).** Ana asks for A1 and A2; Ben asks for A2 and A3. Design the API, records and concurrency control. The winner's phone retries after losing the response.
3. **Finish checkout (20 min).** The payment provider can authorise, capture and void. Authorisation for Ana arrives just as her hold expires and Ben tries again. Trace the winning transaction at the deadline.
4. **Handle launch traffic (20 min).** The expiry worker is ten minutes behind, the map is stale and payment callbacks are duplicated. Keep the sale moving. What if a capture succeeds but its reply never reaches you?

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
