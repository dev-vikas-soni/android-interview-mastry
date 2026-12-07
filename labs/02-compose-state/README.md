# Compose offline-first feed lab

The Android app demonstrates a Room-backed feed, Compose UI, lifecycle-aware StateFlow collection, debounced search, refresh, pagination, and stale-cache fallback.

## Validation

- JVM ViewModel tests: `gradle :app:testDebugUnitTest`
- Device UI/accessibility semantics tests: `gradle :app:connectedDebugAndroidTest`
- Cold-start Macrobenchmark (API 28+ physical/emulated device): `gradle :benchmark:connectedCheck`

The instrumentation suite asserts primary-screen visibility, readable labels for clickable Compose nodes, and an AndroidView legacy bridge that updates from Compose state and invokes its release callback when removed. The interop test runs in a dedicated debug-only Activity so it does not replace MainActivity's existing Compose content. Manifest security tests assert the app-owned exported-component surface, reject unneeded dangerous permission declarations, and verify that an arbitrary HTTPS URL does not resolve to the app. These are focused regression checks, not a full View/Compose migration, WCAG audit, permission-revocation campaign, or penetration test.

Macrobenchmark reports cold-start timing over ten iterations. Establish a device-specific baseline before setting regression thresholds; emulator numbers are not release SLOs. Device UI/benchmark results are valid only when the emulator starts and the Gradle instrumentation tasks actually execute.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
