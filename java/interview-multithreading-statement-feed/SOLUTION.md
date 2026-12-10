# Debrief: publish the sequence and the line together

A separate atomic sequence counter is tempting. But writer A can reserve 4 and pause, writer B can publish 5, and a reader can see a hole. Make a statement version an immutable chain, newest entry first. Allocate the next sequence from the observed head:

```java
record Line(long sequence, String description, Line older) {}

for (;;) {
    var before = head.get();
    var next = new Line(before == null ? 1 : before.sequence() + 1,
            description, before);
    if (head.compareAndSet(before, next)) return next.sequence();
}
```

Here `head` is an `AtomicReference<Line>`. A failed CAS publishes nothing and consumes no sequence number. For the first page, read the head once and follow `older` links for at most the page size. The cursor holds the first unread node, if any. Resuming from it needs no new read of the head. Expose immutable entry values to callers, keeping the chain internal.

This gives constant work per append attempt and work proportional to the entries returned per page. The append-only contract retains the full history. A numeric offset from the **current** head is not a stable cursor: after `[D,C]` and an append E, skipping two starts at C again.

**Test to keep:** read the first two lines, append once, and use the same cursor twice. Both continuations must agree, exclude the new line, and begin immediately after the last line of the first page.
