# Compose offline-first feed lab

The Android app demonstrates a Room-backed feed, Compose UI, lifecycle-aware StateFlow collection, debounced search, refresh, pagination, and stale-cache fallback.

## Validation

- JVM ViewModel tests: `gradle :app:testDebugUnitTest`
- Device UI/accessibility semantics tests: `gradle :app:connectedDebugAndroidTest`
- Cold-start Macrobenchmark (API 28+ physical/emulated device): `gradle :benchmark:connectedCheck`

The instrumentation suite asserts primary-screen visibility, readable labels for clickable Compose nodes, and an AndroidView legacy bridge that updates from Compose state and invokes its release callback when removed. The interop test runs in a dedicated debug-only Activity so it does not replace MainActivity's existing Compose content. Manifest security tests assert the app-owned exported-component surface, reject unneeded dangerous permission declarations, and verify that an arbitrary HTTPS URL does not resolve to the app. These are focused regression checks, not a full View/Compose migration, WCAG audit, permission-revocation campaign, or penetration test.

Macrobenchmark reports cold, warm and hot startup timing over ten iterations per mode using the same partial-compilation configuration. Treat each mode as a separate distribution; do not combine them into one startup number. Establish a device-specific baseline before setting regression thresholds; emulator numbers are not release SLOs. Device UI/benchmark results are valid only when the emulator starts and the Gradle instrumentation tasks actually execute.


## Manual accessibility pass before release

Run this on a physical device with TalkBack enabled; automated semantics assertions do not replace it:

1. Navigate the feed from the top without touch exploration and confirm heading, search, refresh, result count, and post actions are announced in a useful order.
2. Verify every icon-only action has a meaningful label, and every post action announces the affected post rather than a repeated generic name.
3. Submit a search and refresh; confirm loading, empty, stale-cache, and error changes are announced without stealing focus.
4. Use Switch Access and an external keyboard; confirm focus order, visible focus, activation, and escape/back behavior.
5. Set the largest supported font scale and display size; verify labels wrap, actions remain reachable, and no content is clipped.
6. Test light/dark contrast, landscape, split-screen/resizable windows, and RTL if supported.
7. Record device/API, TalkBack version, font scale, result, and any issue. Fix blockers before rollout; do not convert this checklist into a claimed pass without recording the actual device run.

## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
