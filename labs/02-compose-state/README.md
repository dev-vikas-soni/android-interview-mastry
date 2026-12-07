# Compose offline-first feed lab

The Android app demonstrates a Room-backed feed, Compose UI, lifecycle-aware StateFlow collection, debounced search, refresh, pagination, and stale-cache fallback.

## Validation

- JVM ViewModel tests: `gradle :app:testDebugUnitTest`
- Device UI/accessibility semantics tests: `gradle :app:connectedDebugAndroidTest`
- Cold-start Macrobenchmark (API 28+ physical/emulated device): `gradle :benchmark:connectedCheck`

The instrumentation suite asserts primary-screen visibility, readable labels for clickable Compose nodes, and an AndroidView legacy bridge that updates from Compose state and invokes its release callback when removed. This is focused interop/lifecycle coverage, not a full View/Compose migration or TalkBack audit. This is a focused semantics regression check, not a substitute for a full WCAG audit or manual TalkBack testing.

Macrobenchmark reports cold-start timing over ten iterations. Establish a device-specific baseline before setting regression thresholds; emulator numbers are not release SLOs. Device UI/benchmark results are valid only when the emulator starts and the Gradle instrumentation tasks actually execute.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
