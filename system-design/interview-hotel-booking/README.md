# Design It: the last room is still on screen

Customers search for hotels and book a stay through a travel partner. The partner sells the same rooms elsewhere. You own the app and can reserve, capture and release money in a bank wallet. The partner owns room inventory.

**60 minutes.** Peak traffic is 6,000 searches/s and 60 booking attempts/s. The partner permits 500 searches/s and has a separate booking quota. Search results may be a minute old.

1. **Set expectations (8 min).** Define a stay, a price and a confirmed booking. A guest sees €240 for two nights, but checkout returns €260. What may the app do?
2. **Separate browsing from buying (12 min).** Design search and booking contracts and sketch the data model. Two guests see the same last room. A third customer uses the hotel's own website.
3. **Complete checkout (20 min).** The partner supports an atomic book-if-available at an agreed price, lookup by client reference and cancellation. The wallet hold lasts 10 minutes. Show success, sold out and a lost booking response.
4. **Recover late (20 min).** At minute 11 you learn the room was booked, but the hold expired. Cancellation is free for 15 minutes after booking. What if the partner remains unavailable past that deadline?

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
