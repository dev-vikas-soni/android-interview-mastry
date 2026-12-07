# Advanced Compose Case Studies and Engineering Labs

This chapter is deliberately scenario-driven. Foundational state ownership, effect APIs, stability, and profiling mechanics are covered in chapters 01–04 and 06–14. Use these exercises to connect them under production constraints.

## Case 1: stale search results overwrite the current query

**Symptom:** User enters "ca", then "cat". The "ca" request completes last and replaces the newer results.

**Investigation:** Identify request policy (latest-wins), cancellation behavior of the repository, and the point where results become UI state. Determine whether the API cooperates with cancellation.

**Fix:** Cancel obsolete work and validate request identity before publishing. If cancellation is not reliable, request IDs prevent stale publication. Test with a fake repository that deliberately completes requests out of order.

**Interview signal:** Explain both cancellation and stale-result protection; do not claim cancellation alone is always sufficient.

## Case 2: row expansion state moves after insertion

**Symptom:** An expanded row appears expanded on a different item after a new item is inserted at index zero.

**Cause:** Remembered state followed positional identity rather than the domain item.

**Fix:** Give lazy items stable unique keys. Keep state inside the item if it is genuinely row-local; hoist it if the state must survive removal/recreation or be coordinated elsewhere.

**Validation:** Insert, delete, reorder, and refresh. Verify state follows the logical item and keys remain unique.

## Case 3: scroll jank despite low recomposition count

**Symptom:** A feed has few recompositions but misses frames during fling.

**Hypotheses:** Image decode, expensive measurement, GPU overdraw, large graphics layers, allocation/GC, or main-thread contention.

**Workflow:** Reproduce in release-like build, capture Perfetto, classify the critical path, change one cause, benchmark the same journey, and compare frame-time percentiles. Do not optimize recomposition until the trace supports it.

## Case 4: listener leaks after navigation

**Symptom:** Connectivity callbacks continue after leaving the destination.

**Investigation:** Confirm registration and cleanup pair, effect key identity, whether the callback retains an Activity, and whether the observer is scoped at the right level.

**Fix:** Use DisposableEffect for composition-bound subscription, remove the exact listener instance, and keep long-lived services free of UI references. If subscription should outlive the destination, move ownership to a longer-lived component.

## Case 5: process death loses a critical operation

**Symptom:** A user submits a payment/upload, process is killed, and the screen restarts in an ambiguous state.

**Design:** Persist operation identity/status in the data layer; make the operation idempotent; reconstruct UI from durable state. SavedStateHandle may retain a small identifier but is not the durable operation store.

## Lab A: reducer and request-race test

Create a ViewModel/state holder with query, loading, and results. Use a fake repository whose responses can be completed manually. Assert that a response for an obsolete request cannot overwrite the current query. Test cancellation and request identity separately.

## Lab B: lazy identity

Create a LazyColumn with local expansion state. Insert and reorder rows. Demonstrate the failure without keys and the correct behavior with stable keys. Add a test for duplicate key detection in your model validation.

## Lab C: lifecycle cleanup

Create a fake listener source that tracks active subscriptions. Navigate into and out of a screen. Assert registration once, cleanup once, and callback freshness when the callback changes.

## Lab D: performance evidence

Build a mixed-content feed. Record device/build/dataset and benchmark scroll. Capture a trace and identify the critical path. Make one targeted change and record before/after jank and frame-time distributions. Keep the trace and benchmark setup as an artifact.

## Senior/Staff discussion prompts

1. How would you set a shared Compose performance budget across teams?
2. When would you reject a custom layout abstraction in favor of standard primitives?
3. How would you roll out a design-system component that changes semantics and interaction behavior?
4. How would you prioritize a stability refactor when no user-visible regression exists?
5. How do you decide what UI state must survive process death?
6. How do you make an animation test deterministic without disabling the behavior under test?

A strong answer includes ownership, trade-offs, failure modes, measurable outcomes, and prevention mechanisms—not just API names.
