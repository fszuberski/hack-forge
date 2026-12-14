# Is the onboarding agreement fully signed?

An application needs signatures from a set of opaque signer IDs on the currently offered agreement. Model one application. All versions are positive, signer IDs are non-empty, and commands run sequentially. There is no document storage or cryptography in this exercise.

**60 minutes:** 10 to pin down version and retry semantics, 40 for the tasks, 10 to test a suggested optimization with AI and defend the behavior. From `java/`: `./gradlew :interview-ai-agreement-signing:test`.

1. **Offer terms (8 min).** Publish v1 for `{A,B}`. Report the unsigned signers in natural string order (`[A,B]`) and readiness `false`. Reject an empty required set without changing the existing offer.
2. **Collect signatures (10 min).** Signing the current version as a required signer returns `RECORDED` once, then `ALREADY_SIGNED`. Unknown signers and requests without a current matching offer return `REJECTED`. Readiness is true only when an offer exists and every required signer has signed it.
3. **Amend terms (12 min).** Publishing a higher version invalidates **all** signatures, even for signers still required. Publish v2 for `{B,C}` after B signed v1. A delayed v1 signature by B is rejected, and both B and C must sign v2.
4. **Replay a publication (10 min).** Publishing the current version with the same set of signers is a successful no-op. The same version with different signers, or any older version, is rejected unchanged. Replaying a publication after partial signing must not erase the existing signature. A previously returned unsigned list must remain unchanged.

**Work with AI:** Ask it to propose the smallest data model. Test what happens if its equality check compares the outstanding signers with the original signers. Show the difference between “same offer” and “same progress” to the interviewer.

[Solution debrief](SOLUTION.md)
