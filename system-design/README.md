# Design It: Revolut senior engineer practice

Start with **card issuing**, **hotel booking** and **digital wallet**. In the first two, a partner controls the outcome. In the third, you own both accounts. Try explaining why the same timeout calls for different recovery steps in each design.

Open only the brief, set a **60-minute** timer and draw on a blank canvas. Reveal one numbered requirement at a time. If practising alone, state your assumptions aloud and write them next to the relevant arrows. After the timer, compare your drawing with `suggested-solution.excalidraw` and walk through the failure example in `suggested-solution.md`.

| Brief | Question to settle | Evidence for the topic |
|---|---|---|
| 1. [Physical card orders](interview-card-issuing/README.md) | Can a second printer safely take over? | [Glassdoor: third-party ordering and tracking](https://www.glassdoor.com/Interview/System-design-design-a-system-that-integrates-ordering-tracking-retry-logic-all-the-usual-staff-with-a-third-party-man-QTN_7348293.htm) · [Reddit: printing and delivery](https://www.reddit.com/r/cscareerquestionsEU/comments/1ebrjbt/revolut_system_design_round/) |
| 2. [Hotel booking](interview-hotel-booking/README.md) | Who can promise the last room? | [Taro: senior engineer, Poland](https://jointaro.com/interviews/companies/revolut/experiences/senior-software-engineer-poland-may-8-2025-no-offer-neutral-28813fcd) · [apartment variant, Madrid](https://jointaro.com/interviews/companies/revolut/experiences/senior-java-software-engineer-madrid-community-of-madrid-october-1-2025-declined-offer-positive-5fb10847) |
| 3. [Digital wallet](interview-digital-wallet/README.md) | Where does a transfer become final? | [PracHub: senior backend round](https://prachub.com/interview-experiences/revolut-backend-engineer-interview-sql-and-dsa-oa-tdd-ledger-round-and-digital-wallet-design) · [Hello Interview: wallet](https://hellointerview.com/community/questions/digital-wallet-system/cmudjf1ri47t208ad74gkpjhb?company=Revolut) |
| 4. [ATM withdrawals](interview-atm-withdrawals/README.md) | Did cash actually leave the machine? | [Glassdoor: bank and ATM integration](https://www.glassdoor.ie/Interview/coding-load-balancer-transfer-money-from-A-to-B-system-design-integrate-bank-system-with-ATM-machines-QTN_6850081.htm) · [Interview Query: ATM account access](https://interviewquery.com/guides/revolut-software-engineer/experiences/7712) |
| 5. [ATM refills](interview-atm-refills/README.md) | Which notes should the assigned worker bring? | [Interview Query: detection and estimates](https://interviewquery.com/guides/revolut-software-engineer/experiences/9093) · [Taro: refill design](https://jointaro.com/interviews/companies/revolut/experiences/software-engineer-nigeria-june-1-2024-accepted-offer-positive-68ff7605) |
| 6. [Travel insurance](interview-travel-insurance/README.md) | When may the app say “covered”? | [PracHub: location-based enrolment](https://prachub.com/interview-experiences/revolut-software-engineer-interview-experience-cursor-assisted-coding-insurance-design-and-a-star-round) · [travel variant](https://prachub.com/interview-questions/design-automatic-travel-insurance-enrollment-triggered-by-customer-location) |
| 7. [Seat reservations](interview-seat-reservations/README.md) | Who gets the seats when payment arrives late? | [Taro: senior engineer, seat selection followed by payment](https://jointaro.com/interviews/companies/revolut/experiences/senior-software-engineer-london-england-october-1-2024-no-offer-negative-8dfd181e) |
| 8. [Ordered event log](interview-ordered-log/README.md) | What order survives a writer crash? | [CureBugs: summary of an ordered logging question](https://curebugs.com/interview-process/revolut#round-5) (secondary source) |
| 9. [Multi-region banking](interview-multi-region-banking/README.md) | Can the isolated region approve a debit? | [PracHub: database sync follow-up](https://prachub.com/interview-experiences/revolut-new-grad-software-engineer-interview-experience-rejected-after-a-concurrency-deadlock) expanded into a [full design exercise](https://prachub.com/interview-questions/design-multi-region-banking-data-synchronization) |
| 10. [Deployment portal](interview-deployment-portal/README.md) | Can an older build overwrite a newer release? | [Interview Query: version-controlled CI/CD](https://interviewquery.com/guides/revolut-software-engineer/experiences/5328) |

### How to use the reports

[Revolut's Java interview guide, section 4](https://www.revolut.com/blog/post/how-to-ace-your-java-interview-at-revolut/) describes the distributed design round and its emphasis on scaling, reliability and trade-offs. The links above are public accounts or summaries across roles and levels. Some only expose previews. They establish the topic; the prompts, numbers, policies, timing and solutions here are original practice material.

The [LeetCode London transfer assignment](https://leetcode.com/discuss/post/651695/revolut-backend-engineer-london-sep-2019-ybf3/) and [senior India concurrency exercise](https://leetcode.com/discuss/post/2187343/revolut-senior-software-engineer-india-j-2g3f) are useful wallet warm-ups. Those accounts describe take-home or coding work. For a design round, go further: what survives process loss, who else can write, and how does support prove the outcome?

### Five-minute self-review

- Can you point to the exact write or external fact that makes a promise true?
- Trace a retry from a second device. Which key stays the same, and who checks it?
- Put a crash between two arrows. Show the durable state, what the customer sees, and who resumes the work.
- Use one estimate to defend a design choice. Which bottleneck would make you change it?
- Name a failure that green HTTP dashboards would miss and the metric that would reveal it.

Open a scene in Excalidraw, or preview it locally from the repository root:

```sh
excalidraw render system-design/interview-card-issuing/suggested-solution.excalidraw --out /tmp/card-issuing.svg
```
