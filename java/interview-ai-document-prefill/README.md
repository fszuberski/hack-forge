# Can we prefill this field without overwriting the customer?

A document extractor has already run. Its output is a list of `(field, value, confidence)` suggestions for a **draft** business application. Implement a deterministic merge using synthetic strings; no OCR, model call or real identity documents. Confidence is an integer from 0 to 100. Field names are case-sensitive.

**60 minutes:** 10 to agree on a decision table with the assistant, 40 for the four tasks, 10 to test an unseen field conflict and explain the outcome. From `java/`: `./gradlew :interview-ai-document-prefill:test`.

1. **Prefill (8 min).** Recognize only `legalName` and `country`. Ignore blank values and confidence below 90. Strip surrounding whitespace on accepted values; retain case. `("country"," GB ",90)` fills `GB`; at 89 it does nothing.
2. **Resolve disagreement (12 min).** Group eligible suggestions by field. Use the highest confidence. If top suggestions agree after stripping, fill once; if top values differ, flag that field for review and leave it unfilled. Lower-confidence disagreement doesn't matter. Reversing the input must give the same result.
3. **Preserve user edits (10 min).** Merge against a map of customer-entered fields. A present key is authoritative, even if the customer explicitly cleared it to `""`. Preserve its value exactly and don't flag it for review. Each call recomputes from this map and the current suggestions; never promote an earlier automated fill into a customer edit.
4. **Explain the draft (10 min).** Return an immutable draft and one outcome per recognized field: `CUSTOMER`, `PREFILLED`, `CONFLICT` or `NO_EVIDENCE`. The outcome report contains only field names and codes, never document values. Unknown extractor fields don't appear anywhere. Assume the customer map contains only recognized keys.

**Work with AI:** Give the assistant just the field contract and ask for a decision table before code. Withhold one case: a customer cleared a field for which two high-confidence values disagree. Write your own expected draft and outcome, then use them to review the generated merge.

[Solution debrief](SOLUTION.md)
