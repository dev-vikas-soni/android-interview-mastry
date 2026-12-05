# Coroutines & Flow — Interview Scenarios

## Scenario 1: Search requests return out of order

**Prompt:** A slow earlier request overwrites the result of a later query.

**Strong approach:** Clarify whether newest query supersedes old work; model query changes as a stream; debounce if product requirements call for it; use flatMapLatest for obsolete inner work; ensure the client cooperates with cancellation; test ordering with virtual time and controllable fakes.

**Follow-ups:** What if the server continues after client cancellation? What if results should be cached? What if requests cannot safely be cancelled?

## Scenario 2: Dashboard has independent panels

**Prompt:** Profile, recommendations, and promotions load concurrently. One failure should not blank the others.

**Strong approach:** Define required versus optional data, load independent work concurrently, isolate optional failures, preserve cancellation, and represent partial success explicitly. Consider latency budgets and stale cached content.

A supervisor boundary prevents sibling cancellation; it does not turn failures into values. Each child still needs an explicit failure policy.

## Scenario 3: Duplicate API requests after navigation

Investigate multiple collectors of a cold Flow, multiple ViewModel instances, repeated effect keys, duplicate event delivery, or repository calls from more than one owner.

Possible remedies include sharing upstream work at the correct scope, explicit request ownership, and deduplication where semantically valid. Do not add global caching without defining invalidation and account boundaries.

## Scenario 4: Upload must survive screen exit

Clarify whether it must survive screen exit, process death, or reboot; whether it is deferrable; and what retry, constraints, idempotency, and cancellation mean.

A ViewModel scope is usually too short for durable work. Consider a platform-managed background-work mechanism when work must survive process lifecycle, and persist enough state to resume safely. For user-visible long-running work, evaluate foreground-work requirements for target Android versions.

## Scenario 5: Flow pipeline leaks memory

Investigate unbounded buffers, retained replay cache, never-ending upstream with an application scope, collectors retaining UI references, and high-frequency emissions. Profile allocations and inspect subscriber lifetime before changing operators.

## Staff-level answer structure

1. Clarify product semantics and lifecycle requirements.
2. State invariants: latest wins, every event matters, partial success allowed, etc.
3. Draw scope and data-flow ownership.
4. Explain cancellation, failure, and concurrency limits.
5. Define tests for timing, lifecycle, and failure.
6. Add production observability and rollout/rollback considerations.

## Evaluation rubric

A strong answer distinguishes coroutine from thread, knows cancellation is cooperative, explains parent-child failure semantics, chooses operators based on delivery requirements, and treats scope ownership as architecture. A weak answer uses GlobalScope, Dispatchers.IO, or collectLatest as universal fixes without explaining why.
