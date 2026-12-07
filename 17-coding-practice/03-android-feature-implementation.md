# Android Coding Practice — Feature Implementation Under Time Pressure

## A 60–90 minute execution plan
1. Spend 5–10 minutes clarifying behavior, states, data source, lifecycle, and constraints.
2. Sketch state and repository contracts before UI.
3. Implement the smallest vertical slice that compiles.
4. Add loading/content/empty/error states and cancellation.
5. Test core policy and one critical UI journey.
6. Explain trade-offs, missing production concerns, and next steps.

## State model
Prefer explicit state over unrelated booleans that permit impossible combinations. For a search screen, model idle, loading(query), content(query, items), empty(query), and error(query, cause, staleItems). Keep query identity with results so old responses cannot masquerade as current results.

## Lifecycle and ownership
ViewModel owns screen-level work and state; UI collects with lifecycle-aware APIs. A repository owns data access and caching policy. Durable operations belong in persistent storage plus a scheduler, not only in a ViewModel coroutine. Do not retain Activity/View references in long-lived objects.

## Production concerns interviewers probe
- Rapid input and stale responses.
- Process death and state restoration.
- Offline cache and account isolation.
- Duplicate submit and idempotency.
- Accessibility and semantic actions.
- Configuration changes and cancellation.
- Testability and dependency injection.
- Performance on low-end devices.

## Code review checklist
Names express intent; public APIs are minimal; state transitions are explicit; errors are typed; cancellation is preserved; dispatcher ownership is clear; no blocking work runs on Main; tests cover edge cases; and the code does not over-abstract a tiny exercise.

## Exercise
Build a debounced search feature with cache-first rendering, stale-result protection, retry, lifecycle-aware collection, and deterministic tests. Explain which parts are intentionally simplified for an interview.

**Validation:** implementation rubric; no app project was created or compiled.