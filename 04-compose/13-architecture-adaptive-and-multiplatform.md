# Compose Architecture, Adaptive UI, and Multiplatform

The running example is a **travel booking experience** used on Android phones, tablets, foldables, desktop, and iOS. We will decide what to share, what to adapt, and what must remain platform-specific. “Share as much code as possible” is not a sound architecture goal by itself.

## 1. Separate route, screen, state holder, and data boundary

A practical screen structure:

- **Route/container:** obtains dependencies and lifecycle-aware state.
- **Screen:** renders immutable state and emits user intent.
- **Components:** reusable pieces with explicit inputs and callbacks.
- **State holder/ViewModel:** coordinates screen behavior and request policy.
- **Repository/use case:** owns domain/data operations and persistence.

This is a pattern, not a mandate to create a ViewModel for every composable. A local password visibility toggle belongs near the text field. Booking availability and payment state belong outside the visual component.

A useful boundary is that a stateless screen can be previewed with fake data and tested without constructing a navigation graph or repository.

## 2. Model UI state as a product contract

For a booking search, define loading, content, empty, and failure explicitly. Include refreshing/stale-content behavior only if the product supports it. Avoid independent booleans that allow impossible states.

For concurrent requests, define the policy:
- Latest search wins.
- Pagination merges pages.
- Booking submission rejects duplicates.
- Payment uses idempotency and durable operation identity.

Do not apply one concurrency policy to every operation. Search and payment have different business semantics.

## 3. Design systems are semantic and interaction contracts

A design-system button is not just a color and corner radius. Define:
- Variants and sizes.
- Enabled, disabled, loading, and error behavior.
- Role, label, state, and actions.
- Focus, keyboard, touch target, and indication.
- Typography and large-font behavior.
- Theme and dynamic-color boundaries.
- API compatibility and deprecation strategy.
- Screenshot and semantics test coverage.

A design-system change can break UI automation and assistive technology even when pixels look similar. Version and roll out interaction changes deliberately.

## 4. CompositionLocal: contextual dependency, not global service locator

`CompositionLocal` is useful for values that are naturally contextual and cross-cutting, such as theme, density, layout direction, or a scoped design-system configuration.

It is not a replacement for explicit dependencies. Hiding a repository, mutable session, or arbitrary business service in a CompositionLocal makes dependencies difficult to trace and tests harder to isolate. Use explicit parameters or dependency injection for business behavior.

## 5. Adaptive UI responds to available space

Do not branch on device labels such as “tablet” or “foldable.” Respond to window size, posture, and available space. A travel app might show:
- Compact: single-pane search/results/detail navigation.
- Medium: navigation rail or a supporting pane.
- Expanded: results list and selected hotel detail side by side.

Keep one logical source of truth while layout changes. Resizing from expanded to compact should not create a second copy of selected hotel state.

Test window resizing, fold/unfold, multi-window, keyboard visibility, landscape, and large font scale. Verify focus and navigation order when panes appear or disappear.

## 6. Compose Multiplatform: share behavior, verify platform experience

Compose Multiplatform shares Compose UI concepts, but platform integration remains different. Evaluate each capability separately.

Often good to share:
- Domain models and business rules.
- State models/reducers.
- Design tokens and reusable components.
- UI where interaction conventions are sufficiently similar.
- Validation and formatting logic.

Often platform-specific or behind interfaces:
- Permissions and system settings.
- Lifecycle and background execution.
- Navigation conventions and deep links.
- Text input/IME behavior.
- Accessibility integrations.
- Windowing, back behavior, and platform services.

Do not import Android lifecycle APIs into `commonMain` and assume iOS can use them. Put platform integrations behind injected interfaces or `expect/actual` where a genuine platform boundary exists.

## 7. Avoid optimizing for percentage shared

A component shared across Android and iOS can still be wrong if it forces identical navigation, text input, or accessibility behavior. Measure maintenance cost, release cadence, platform UX expectations, and team ownership.

A useful decision record for each shared feature:
1. What code is shared?
2. What platform behavior differs?
3. Who owns each implementation?
4. What is the test matrix?
5. How are platform-specific bugs diagnosed?
6. What would justify splitting the implementation later?

## 8. Interview scenario: one app for phone, tablet, desktop, and iOS

**Strong answer:** “I would share domain logic, state contracts, design tokens, and components whose interaction semantics are genuinely common. I would adapt navigation and layout to available window space and keep platform permissions, lifecycle, text input, and system integrations behind platform boundaries. I would measure delivery and maintenance outcomes, not maximize the shared-code percentage. The test matrix includes accessibility and performance on each target.”

## 9. Hands-on assignment

Design a travel search/results/detail experience for compact, medium, and expanded windows and for Android/iOS.

**Acceptance criteria:** selected hotel and filters have one logical source of truth; layout responds to available space; back/navigation behavior is platform-appropriate; shared code has explicit boundaries; each platform has accessibility and performance verification; a decision record explains what is intentionally not shared.

## References

- [Adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive)
- [Window size classes](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
- [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
