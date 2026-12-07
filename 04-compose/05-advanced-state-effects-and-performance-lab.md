# Advanced Compose: Production Case Studies and Engineering Labs

This chapter is a set of guided investigations. Each case starts with a user-visible symptom, develops a causal model, selects a fix, and defines how to prove the fix. Do not jump to the API name before understanding the failure.

## Case 1: stale search results overwrite the current query

**Product context:** A marketplace search screen sends requests as the user types. Query `ca` starts request A; query `cat` starts request B. B returns first, then A returns and replaces the newer results.

**Why it happens:** The UI state holder publishes whichever response completes last. Network completion order is not the same as user intent order.

**Choose a policy:** latest-wins is usually right for search. Cancel obsolete work to save resources, but also validate request identity before publishing because cancellation may not stop every underlying operation immediately.

**Prove it:** A fake repository exposes deferred responses. Complete B before A and assert the state still represents `cat`. Also test cancellation propagation separately. See [chapter 01](01-state-and-recomposition.md) for the full state-holder implementation.

**Interview follow-up:** When would latest-wins be wrong? For uploads, payments, or queued commands, dropping earlier work may violate the business contract. Define whether requests should merge, queue, reject duplicates, or execute independently.

## Case 2: expanded state moves to the wrong row

**Product context:** A message list has an expandable reaction panel. A user expands message M2. A new message arrives at the top; now a different row appears expanded.

**Causal chain:** The row remembered state by position. Inserting at the beginning changes which logical message occupies that position. The remembered value remains associated with the positional composition identity.

**Fix:** Give each lazy item a stable domain key. Decide whether expansion is truly row-local or must survive row removal/recreation. If it must be coordinated or restored, hoist it to a state holder keyed by message ID.

**Prove it:** Insert, delete, reorder, and refresh. Verify the expansion remains associated with the same message ID. Add a duplicate-key test at the model boundary.

## Case 3: low recomposition count, but scrolling is still janky

**Product context:** A feed's Layout Inspector shows few recompositions, yet fling frames are missed.

**Do not conclude:** “Compose is not recomposing, so Compose cannot be the problem.” Measurement, image decode, allocation/GC, drawing, RenderThread, and GPU work can all cause missed frames.

**Investigation:**
1. Reproduce on a representative physical device with a release-like build.
2. Capture a Perfetto trace during the exact fling.
3. Identify the critical path and whether it is main thread, RenderThread, GPU, image pipeline, or scheduling.
4. Change one measured cause.
5. Repeat the same journey and compare frame-time distributions.

**Prove it:** Preserve trace and benchmark artifacts with device/build/dataset metadata. See [chapters 02 and 14](02-stability-and-performance.md).

## Case 4: connectivity callbacks continue after navigation

**Product context:** A screen registers a connectivity listener. After navigating away, callbacks continue and retain a screen or Activity.

**Causal chain:** Registration was not paired with cleanup, cleanup used a different listener instance, or the observer was placed at a longer-lived owner than intended.

**Fix:** Use `DisposableEffect` for a destination-bound listener, capture the exact listener instance for both add/remove, and key the effect by the resource. If the product requires app-wide observation, move ownership to an app-scoped component that does not retain UI objects.

**Prove it:** A fake source counts active listeners. Navigate in/out repeatedly and assert the count returns to zero. Replace the callback and verify the registered listener invokes the latest callback.

## Case 5: process death leaves a payment in an ambiguous state

**Product context:** The user taps Pay. The process dies while the request is in flight. On relaunch, the app cannot tell whether payment succeeded.

**Why saved state is insufficient:** `rememberSaveable` and `SavedStateHandle` restore small UI inputs. They are not durable transaction logs and do not guarantee a remote operation's outcome.

**Design:** Give the operation a stable idempotency key; persist operation identity/status in a durable data layer; reconcile with the backend after restart; render the screen from authoritative operation state. A small operation ID may be saved for navigation/restoration, but the durable status belongs in the repository/backend.

**Prove it:** Simulate process recreation at each boundary: before request, request sent, response received but not persisted, persisted success. Verify retry cannot double-charge and UI converges to backend truth.

## Lab A: deterministic request-race harness

Build a ViewModel with query, loading, and results. Use a fake repository that exposes controllable deferred responses. Write one test that fails without request identity and passes after the fix. Include cancellation and non-cooperative repository behavior.

## Lab B: lazy item identity

Build a LazyColumn with row-local expansion state. Demonstrate the positional bug, add stable keys, then decide what should happen when a row is removed and later reinserted. Explain the difference between composition identity and durable UI state.

## Lab C: lifecycle cleanup

Create a fake listener source that tracks active registrations. Navigate into/out of a screen, change the callback, change the source, and toggle observation enabled/disabled. Verify exactly which operations trigger disposal and registration.

## Lab D: performance evidence pack

Create a mixed-content feed and benchmark a fixed scroll journey. Record device, OS, build, refresh rate, dataset, cache state, and thermal conditions. Capture Perfetto. Classify the bottleneck, make one change, and attach before/after frame-time distributions. Do not report recomposition count as the success metric.

## Senior/Staff discussion prompts

1. **Shared component jank:** How do you establish a performance contract across six teams without forcing identical device assumptions?
2. **Custom layout review:** What user requirement justifies owning a custom measure/placement algorithm and its accessibility burden?
3. **Design system rollout:** How do you migrate semantics and interaction behavior without silently breaking automation or TalkBack?
4. **Stability refactor:** What evidence justifies a broad API change when no user-visible regression has been measured?
5. **Process restoration:** Which data is a restoration input, which is durable domain state, and which must be re-fetched?
6. **Animation testing:** How do you control time without removing the behavior under test?

A strong answer states the invariant, ownership boundary, failure mode, alternatives, operational cost, and verification plan. A weak answer only names `remember`, `key`, `LaunchedEffect`, or `derivedStateOf`.

## Capstone: build a production-ready marketplace screen

Deliver a search/feed/detail flow with:
- Search request race protection and explicit UI state.
- Lazy list stable identity and mixed content types.
- A detail screen with lifecycle-aware state collection.
- A composition-bound listener with deterministic cleanup.
- Accessible custom interaction and semantics.
- A repeatable scroll benchmark and trace-based investigation.
- Restoration rules for query, selected filters, and durable favourites.

**Review checklist:** Can another engineer understand the ownership model without asking you? Can they reproduce the failure before the fix? Are all code examples tied to explicit dependencies and platform assumptions? Is the claimed improvement backed by a measurement?

## Further reading

- [Compose mental model](https://developer.android.com/develop/ui/compose/mental-model)
- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Compose side effects](https://developer.android.com/develop/ui/compose/side-effects)
- [Saving UI state](https://developer.android.com/topic/libraries/architecture/saving-states)
