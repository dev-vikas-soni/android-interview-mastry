# Five timed mock interview scripts

Run each prompt without notes. Interviewer follow-ups are deliberately adversarial but realistic.

## 1. Architecture deep dive — 60 minutes

**Prompt (45 min):** You own a 7-year-old Android app with 80 feature modules, slow builds, duplicated networking/data layers, and a new iOS app. Propose a 12-month architecture evolution without pausing feature delivery.

Follow-ups:
- Which module boundary do you change first, and what data supports that choice?
- How do you prevent a shared KMP module from becoming a dumping ground?
- How do you migrate persisted data and public SDK contracts safely?
- A team refuses the proposed ownership model. How do you resolve it?
- What do you explicitly not migrate?

Review (15 min): score decision quality, migration safety, team leverage, and measurable build/quality outcomes.

## 2. Mobile system design — 60 minutes

**Prompt (45 min):** Design the mobile client architecture for a food-delivery app. It must support search, live order tracking, cart, checkout, push notifications, and unreliable connectivity at high traffic.

Follow-ups:
- What is the source of truth for an order and what can be stale?
- How do you handle duplicate checkout requests and payment uncertainty?
- How does the app recover after 30 minutes offline?
- How do you roll out a breaking API change across old app versions?
- What happens during a regional outage?

Review (15 min): score requirements, data contracts, consistency, scale assumptions, failure analysis, and rollout.

## 3. Android/Kotlin coding — 60 minutes

**Prompt (40 min):** Implement a bounded-concurrency repository that fetches 100 item details while preserving input order. The caller can cancel. One child failure must cancel siblings. The maximum in-flight calls must never exceed the configured limit.

Follow-ups:
- What happens for empty input and invalid parallelism?
- How do you prove the concurrency bound in a deterministic test?
- Why not launch 100 async jobs and gate only the network call?
- How would you add partial success without weakening structured cancellation?

Review (20 min): compile/test correctness, cancellation, race conditions, API design, complexity, and explanation.

## 4. Production incident — 60 minutes

**Prompt (35 min):** A release causes checkout success to fall by 4%, ANRs to double, and retry traffic to triple. The issue is concentrated on older Android devices and one region. Lead the incident.

Follow-ups:
- What do you do in the first 10 minutes?
- Which dashboards and slices do you inspect?
- What is your rollback/kill-switch decision threshold?
- How do you distinguish client regression from backend degradation?
- What data must be captured without logging sensitive payloads?
- What changes prevent recurrence?

Review (25 min): score triage order, mitigation, communication, evidence, blast-radius control, and postmortem quality.

## 5. KMP + leadership — 60 minutes

**Prompt (45 min):** Two Android and iOS teams disagree about sharing business logic in KMP. Android wants maximum sharing; iOS wants native APIs and predictable Swift ergonomics. You are accountable for the decision and delivery.

Follow-ups:
- Which code belongs in commonMain and which stays platform-specific?
- How do you design coroutine cancellation and error mapping for Swift?
- How do you validate framework/API compatibility?
- How do you handle a platform-specific performance regression?
- How do you get agreement without relying on org authority?
- What measurable outcome determines whether the KMP investment was successful?

Review (15 min): score platform understanding, API design, technical judgment, influence, and measurable outcome.
