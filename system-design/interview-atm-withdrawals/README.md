# Design It: the ATM went dark

Connect a fleet of ATMs to existing bank accounts. Customers can check their balance and withdraw euros. Assume the network already authenticates the terminal and customer. Terminals can reconnect and replay messages. Cash delivery is a physical action.

**60 minutes.** There are 20,000 machines and up to 800 withdrawal requests/s. The network waits two seconds for authorisation. An ATM must not dispense offline.

1. **Define the boundary (8 min).** Which system knows the available balance? Which knows whether notes reached the customer? What should the receipt and app show?
2. **Authorise (12 min).** A customer with €100 asks for €80 while a €40 card purchase arrives. Define stable message identities, responses and the balance that each channel checks.
3. **Dispense (20 min).** Model full delivery, no delivery and only €60 delivered. The ATM retries its authorisation and later sends the same completion twice. Where does each duplicate stop?
4. **Disconnect (20 min).** Power fails after the cash motor starts. The bank sees no completion for 15 minutes. A network reversal and a late delivery report disagree. Describe investigation, customer treatment and recovery after restart.

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
