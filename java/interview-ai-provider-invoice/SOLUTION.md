# Debrief: split units before pricing them

Compare instants to UTC month boundaries `[start, nextStart)`. Group unique in-month check IDs by partner. Work in integer cents: there is no rounding step. Given one partner's unique count:

```java
long standard = Math.min(count, 100L);
long discounted = Math.min(count - standard, 100L);
long excess = count - standard - discounted;
long subtotal = 30L * standard + 20L * discounted + 10L * excess;
```

Use the tier counts for both the line and its price, then sum line subtotals for the invoice. Sorting only the P emitted lines gives expected O(N + P log P) time for N input rows with hash-based grouping. Grouping by check ID alone underbills when two partners use ID 1.

**Boundary check:** 99, 100, 101 and 201 checks cost 2,970; 3,000; 3,020; and 5,010 cents. A useful property of the tariff is that *one more distinct in-month check* raises only its partner's subtotal, by that unit's marginal price. A duplicate raises nothing. These properties catch mistakes hidden by one hand-picked invoice total.
