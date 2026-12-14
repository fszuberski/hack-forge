# Who can onboard a nested customer?

An embedded partner can delegate onboarding to a child partner. For this exercise, each partner has at most one parent and declares the countries where it permits onboarding. A root has no parent. IDs and countries are opaque, case-sensitive strings. Answer queries against an in-memory directory.

**60 minutes:** 10 to trace an example with AI, 40 for the tasks, 10 to demonstrate a policy change and explain lookup cost. From `java/`: `./gradlew :interview-ai-partner-permissions:test`.

1. **Root policy (7 min).** A root allowing `{GB, DE}` permits `GB`, denies `US`. An unknown partner or empty allowlist denies. Return a decision with an explanation code.
2. **Delegation (10 min).** A country must be allowed at every level. With root R `{GB, DE}`, child P `{DE, FR}`, grandchild Q `{DE, FR}`, Q permits `DE` and denies `FR`. For a valid chain, identify the nearest partner to the requester that denies the country.
3. **Incomplete directory (12 min).** The directory is imported from independently updated sources. An unknown requester yields `UNKNOWN`; a missing ancestor or a reachable cycle yields `INVALID_CHAIN`, even if a known node already denies the country. No query may hang. A broken unrelated branch must not affect a healthy root.
4. **Replace a policy (11 min).** Upserting a partner replaces its parent and allowlist. Removing `DE` from R immediately changes Q's next decision. Mutating a caller-owned set after upsert must not change stored policy. Support a synthetic chain 10,000 levels deep.

**Work with AI:** Ask for a decision trace rather than code on the first turn. Challenge a proposal to cache effective allowlists: which existing answer becomes stale after one edit? Use the held-out chain `Q denies → P → missing R` to check error precedence.

[Solution debrief](SOLUTION.md)
