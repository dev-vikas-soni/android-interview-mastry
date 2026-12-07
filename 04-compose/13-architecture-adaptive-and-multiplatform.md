# Compose Architecture, Adaptive UI, and Multiplatform

## UI architecture boundary

A screen commonly has a route/container that obtains dependencies and lifecycle-aware state, a stateless screen that renders immutable UI state and emits events, reusable components with explicit inputs/callbacks, a state holder or ViewModel that coordinates screen behavior, and repositories/use cases that own domain/data operations.

This is a pattern, not a mandate to create a ViewModel for every composable. Local visual state belongs close to the component. Business decisions and durable operations do not.

## UI state modeling

Prefer one immutable state snapshot with explicit loading/content/empty/error semantics. Avoid contradictory booleans when invalid combinations are possible. Model event handling as a reducer when the state machine is nontrivial. Define concurrent request policy: latest-wins, merge, queue, or reject duplicates. Use request IDs or cancellation to prevent stale responses overwriting current state.

## Design systems

Design system components encode semantic and interaction contracts, not just colors and spacing. Define variants, disabled/loading behavior, semantics, focus, touch targets, typography, dynamic type, theming boundaries, API compatibility, and screenshot/semantics coverage.

CompositionLocal is appropriate for cross-cutting contextual values such as theme or a scoped design-system service. It is not a replacement for explicit dependencies or a global mutable service locator.

## Adaptive UI

Adapt to available window size and posture, not device labels. Use window size classes and navigation suite patterns to choose navigation rail, bottom bar, or supporting panes. Preserve logical state as layout changes; do not create separate sources of truth for compact and expanded layouts.

Test resizing, fold/unfold, multi-window, keyboard visibility, landscape, and large font scale. Ensure focus and navigation order remain sensible as panes appear or disappear.

## Compose Multiplatform

Separate shared UI/domain decisions from platform integrations. Compose Multiplatform shares Compose UI concepts, but platform lifecycle, permissions, navigation, text input, accessibility, windowing, and performance still require platform-specific verification.

Do not assume Android lifecycle APIs or Android-only ViewModel integrations are universally available in commonMain. Put platform-specific implementations behind injected interfaces or expect/actual when the platform boundary is real.

## Interview scenario

A product wants one codebase for phone, tablet, desktop, and iOS. Explain what is worth sharing (design tokens, state models, business logic, reusable UI) and what should remain platform-specific (system integrations, navigation conventions, permissions, lifecycle integration). Discuss team ownership, test matrix, accessibility, and performance evidence—not merely percentage of shared code.

## References

- [Adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive)
- [Window size classes](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
- [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
