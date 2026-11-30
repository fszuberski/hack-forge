# Live coding: design a rate limiter

**Opening prompt:** Design an in-memory rate limiter for an API used by multiple clients. Requests can arrive concurrently. Choose a Java API, implement it, and demonstrate correctness with tests.

**60 minutes, tests first.** Before reading the stages, ask what “two requests per second” means to the caller. Then reveal one stage at a time. Use Java 21-compatible APIs on the Java 25 toolchain. From `java/`, run `./gradlew :interview-multithreading-rate-limiter:test`. The supplied test checks JUnit and Mockito wiring only.

1. **Decide admission (10 min).** For one client with a positive limit of two, accept two requests at the same instant. Reject the third without waiting for capacity. A rejection consumes no quota.
2. **Enforce a rolling window (15 min).** Control time in tests. With a one-second window, accept requests at `0 ms` and `900 ms`; reject at `999 ms`. At `1000 ms`, accept one request and reject a second: the request at `0 ms` has expired, but the one at `900 ms` still counts. Assume the time source never goes backwards.
3. **Isolate clients (10 min).** Apply the same limit and window independently to each client. After A exhausts its quota, B still has its full allowance. A request by B must not change when A can next succeed. Assume nonblank client IDs.
4. **Race for capacity (15 min).** Within one JVM, freeze time with one permit left for A. Of 20 concurrent attempts for A, exactly one succeeds. Also race 20 first requests for a previously unseen client with a limit of two: exactly two succeed. Neither test should depend on which caller wins.

### Low-level design questions (final 10 min; pick two or three)

- Before choosing a design, what would you ask about the quota key, boundary bursts, and whether callers can wait?
- How would the observable behavior change with a fixed window or a token bucket? Give a request sequence that distinguishes it from this contract.
- Two threads both see one permit left. At exactly what point is the winner decided? Which operations, if any, does a concurrent map protect?
- How would you test the expiry boundary and the contested last permit without sleeps?
- What is the worst-case cost of one admission? What is the amortized cost over many admissions? How much memory does a client retain?
- How would you reclaim an idle client's state without accidentally giving the same client two independent quotas?
- If three service instances receive requests from one client, what guarantee survives? What should happen if a shared limiter is unavailable?

This is an original practice brief inspired by a candidate-reported Capital.com interview topic. [Solution notes — open after the timer](SOLUTION.md).
