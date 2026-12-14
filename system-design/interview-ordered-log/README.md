# Design It: a log that stays in order

Several banking services append audit messages. Investigators must be able to replay a customer's stream in the same order every time. Different customers can be independent. Writers may retry after a timeout and two writers may append concurrently.

**60 minutes.** Sustain 50,000 messages/s averaging 1 KB each. Retain seven days online. Keep acknowledged appends through one replica failure. Writers retry for up to 24 hours.

1. **Define order (8 min).** A phone's clock is a minute slow. Two services disagree on which event happened first. What can your API promise? Does a single global sequence help?
2. **Append and read (12 min).** Design the write protocol and a paginated replay API. Show how a customer ID maps to storage. Estimate disk capacity and choose an initial partition count.
3. **Lose the leader (20 min).** Event A commits at customer sequence 41 but its reply is lost. A new leader accepts B, then receives the retry of A. Show the resulting log, responses and what a consumer that crashed at 41 will do.
4. **Find the limit (20 min).** A single customer produces 15,000 messages/s. A replica falls behind and one investigator resumes from an eight-day-old cursor. Explain how each case fails or recovers without silently skipping entries.

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
