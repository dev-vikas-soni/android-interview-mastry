# Compose Runtime Internals

This chapter explains the runtime model behind the public API. Internal representations evolve; treat details such as slot storage as implementation knowledge, not a compatibility promise.

## Composition as a tree transformation

A composable call contributes groups and nodes to a composition. The runtime retains identity and positional information so it can reuse prior work, associate remembered values with call sites, and update the host UI tree through an Applier.

Conceptual pipeline:
1. Snapshot writes or changed inputs invalidate relevant scopes.
2. The Recomposer schedules work.
3. The Composer executes affected composable scopes and reconciles the result with the prior composition.
4. Changes are recorded.
5. The Applier applies those changes to the UI tree.
6. Measurement, placement, and drawing run as required.

Do not call this a conventional virtual-DOM diff. Compose uses compiler/runtime cooperation, positional groups, remembered slots, and Applier-based updates. The analogy to other declarative frameworks is limited.

## Identity, groups, and remember

Remembered values belong to a position and identity in the composition. Moving a call between branches or changing loop structure can change which logical item owns remembered state. Explicit keys provide identity when position alone is insufficient.

For repeated content, use stable keys. Lazy layouts provide their own key parameter; use it rather than wrapping a whole list in arbitrary key blocks. Keys must be unique within the relevant container and stable across refreshes when item identity matters.

## Restartable and skippable functions

The Compose compiler transforms composable functions so the runtime can track calls, parameters, and restart scopes. A restartable scope can be re-executed when observed inputs change. A skippable function can be skipped when the compiler/runtime can establish that its inputs have not meaningfully changed under the active stability and skipping rules.

These are not synonyms. A function can be restartable without being skippable. Generated parameter names such as $changed are implementation details, not public APIs. Inspect compiler reports for the exact toolchain when investigating generated behavior.

## Optimistic recomposition

Composable bodies must be side-effect free. Recomposition can be cancelled, restarted, or skipped. A body may execute without its changes being applied. Network requests, analytics events, navigation, and external mutation do not belong directly in a composable body.

Use event callbacks for user-initiated work, LaunchedEffect for suspend work whose lifetime follows composition identity, DisposableEffect for paired registration and cleanup, and ViewModel/repository ownership for operations that must outlive a composition.

## Recomposer and frame coordination

The Recomposer coordinates invalidated compositions. It does not promise one composition per state write. Multiple writes may be coalesced and work is scheduled around frame production. Composition, apply, measure, placement, and draw are distinct concerns within a visible frame.

When debugging a missed frame, identify the expensive phase. A composition count cannot tell you whether the critical path was Kotlin execution, measurement, drawing, RenderThread, GPU, image decode, or main-thread contention.

## Senior interview answers

**What happens after mutableStateOf changes?** A write participates in the snapshot system. Compositions and scopes that observed the relevant state can be invalidated. The Recomposer schedules work; the Composer re-executes affected scopes and records changes; the Applier applies tree updates. Layout and draw run as required. Scheduling can coalesce writes, so there is no one-write/one-recomposition guarantee.

**Is Compose a virtual DOM?** Not in the strict sense. Both are declarative systems, but Compose's compiler/runtime cooperation, positional groups, slot-based remembered state, and Applier-based tree updates form a different model. The analogy helps explain declarative UI, not implementation details.

## Exercise

Build a list with per-row remembered expansion state. Reorder the backing list. Observe how positional identity can associate remembered state with a different logical item, then add stable item keys. Explain call-site identity, explicit keys, and lazy item keys separately.

## References

- [Compose mental model](https://developer.android.com/develop/ui/compose/mental-model)
- [Compose compiler stability diagnostics](https://developer.android.com/develop/ui/compose/performance/stability/diagnose)
- [Compose runtime source](https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:compose/runtime/)
