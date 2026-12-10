# Build It: a statement that holds its place

Build an append-only statement for one account. Each line contains a caller-supplied description; two identical descriptions are still distinct entries. Readers page newest first while writers keep appending.

**40 minutes, tests first.** From `java/`: `./gradlew :interview-multithreading-statement-feed:test`.

1. **Append (6 min).** Start empty. Assign each appended line a sequence number starting at 1. Return that number. The latest entry after appending A then B is B, sequence 2.
2. **Page (8 min).** Request the first page with a positive size. After A,B,C,D, size two returns `[D,C]` and a continuation cursor. Following it returns `[B,A]` and no cursor. An empty statement yields an empty page and no cursor.
3. **Continue after an append (12 min).** Between those pages append E. The original cursor still yields `[B,A]`, even if used twice. A fresh first page sees `[E,D]`. An exactly full final page has no continuation.
4. **Race publishers and readers (14 min).** Concurrent appends receive distinct, gap-free sequences. If the first-page read races an append, its pages must describe exactly one committed prefix of the statement. A reader must never see a newer entry while a lower sequence is still missing.

Use immutable returned pages and non-blocking operations. Cursors stay within this account; no persistence or cursor signing. Original Revolut-style practice. [Solution notes](SOLUTION.md).
