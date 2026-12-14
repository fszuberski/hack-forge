# Is the verification provider's invoice correct?

A provider charges for completed identity checks. Compute an invoice from synthetic usage rows `(partner, checkId, completedAt)` with UTC instants. Prices below are fictional, in whole cents. All amounts and counts fit in a `long`. No taxes, currency conversion or external calls.

**60 minutes:** 10 to work one invoice by hand, 40 for the tasks, 10 to explain a discrepancy to finance. From `java/`: `./gradlew :interview-ai-provider-invoice:test`.

1. **Select the billing month (7 min).** Bill only completions in a requested UTC `YearMonth`, initially at 30 cents each. A February invoice includes February 1 at midnight but excludes March 1 at midnight. Empty input costs zero.
2. **Bill each check once (9 min).** Duplicate rows for the same `(partner, checkId)` denote one completion and have identical timestamps. Different partners can use the same check ID. Input order and repeating a row must not affect the invoice.
3. **Apply marginal prices per partner (14 min).** Within the month, a partner's first 100 completions cost 30 cents each, the next 100 cost 20 each, and every later completion costs 10. The count resets each month. At 101 checks A owes 3,020 cents, not 2,020. If B had one check, the invoice total is 3,050.
4. **Explain the charge (10 min).** For each billed partner return units in each of the three tiers, the subtotal, and the invoice grand total. Order partner lines by ID. With 201 unique checks, a single line must read `(100,100,1)` and 5,010 cents. A partner with only out-of-month events has no line.

**Work with AI:** Have the assistant translate the tariff into a formula. Before giving it your test cases, calculate the charge for 99, 100, 101 and 201 checks. Use both tier counts and subtotals to catch a retroactive discount or a threshold shared across partners.

[Solution debrief](SOLUTION.md)
