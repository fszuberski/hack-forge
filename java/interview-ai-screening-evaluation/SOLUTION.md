# Debrief: compare the same applicant across both policies

Index all three inputs, rejecting duplicates as you build each index. Check key-set equality before counting. Iterate the labels once, looking up both predictions for each ID. Count workload on all cases and false clears only on human-labeled `NEEDS_REVIEW` cases.

```java
if (label == Label.NEEDS_REVIEW
        && baseline == Prediction.REVIEW
        && candidate == Prediction.CLEAR) {
    newlyFalseCleared.add(caseId);
}
```

Sort that list and use it in the decision together with the workload comparison. No percentages or rounding are needed. For A and B labeled `NEEDS_REVIEW` and C labeled `SAFE`, let baseline review B,C and candidate review A only. Workload falls from 2 to 1, false clears stay at 1, but B is newly false-cleared: hold. Changing candidate to review B only gives the same aggregate counts and an **adopt** under the exercise rule.

Check that swapping row order has no effect, that an extra prediction is rejected even when the report would otherwise be empty, and that identical policies never justify adoption. The decision evaluates a fixed labeled set; it says nothing by itself about future traffic or whether the labels are representative.
