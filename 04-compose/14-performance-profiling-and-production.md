# Compose Performance Profiling and Production Engineering

The running example is a **home feed** that takes too long to open and occasionally stutters during scroll. The goal is to run a disciplined investigation from user symptom to reproducible evidence, not apply generic Compose optimizations.

## 1. Define the symptom and the journey

Choose one measurable symptom:
- Time to initial display.
- Time to interactive.
- Scroll jank.
- Animation smoothness.
- Input latency.
- Memory growth.
- Battery impact.

Record device tier, OS, refresh rate, build variant, app version, data volume, cache/network state, and exact navigation path. A useful bug report says: “On a 4 GB device at 60 Hz, cold-opening the home feed with 100 cards takes 1.8 seconds to first content; warm open is 500 ms.” Averages without conditions are not actionable.

At 60 Hz, the nominal frame interval is about 16.7 ms; at 120 Hz, about 8.3 ms. The app does not own the entire interval because scheduling and platform work also consume time.

## 2. Find the critical path with a trace

Capture a Perfetto/system trace while reproducing the issue. Inspect:
- Main thread: composition, app code, blocking calls, locks.
- RenderThread and GPU: draw submission and rendering.
- Image decode and texture upload.
- Disk/network and binder activity.
- Garbage collection and allocation.
- Thread scheduling and contention.

Compose tracing can expose composable sections when configured. Layout Inspector recomposition counts and compiler stability reports are useful diagnostic clues, but they do not prove a frame-time improvement.

Classify the bottleneck before choosing a fix:
1. Composition/Kotlin CPU.
2. Measure or placement.
3. Draw/graphics effects.
4. Image decode or allocation/GC.
5. Main-thread blocking or lock contention.
6. RenderThread/GPU fill, overdraw, or texture pressure.
7. Startup/class loading/initialization.

## 3. A worked decision tree

**Case A: main thread blocked.** Look for disk/network calls, synchronous database access, lock contention, expensive initialization, or large JSON parsing. Move work off the main thread and make the UI render a loading state. Do not try to fix blocking I/O with `remember`.

**Case B: composition CPU dominates.** Inspect expensive calculations in composable bodies, broad state reads, unnecessary invalidation, unstable/mutated models, and per-item allocations. Move business computation to a state holder or derive it once at the correct boundary. Do not split composables just to lower a counter.

**Case C: measurement dominates.** Inspect intrinsic measurement, nested layouts, subcomposition, and repeated measurement. Compare standard layout primitives with custom measurement. Check if fixed sizes or text wrapping cause pathological layout.

**Case D: draw/GPU dominates.** Inspect overdraw, clipping, shadows, blur, large graphics layers, offscreen compositing, and texture pressure. Reduce expensive effects only when the trace supports that cause.

**Case E: images dominate.** Request correctly sized images, use caching, avoid decoding on the critical thread, and verify cold-cache behavior. A feed with stable keys can still stutter because image work is excessive.

**Case F: startup dominates.** Separate initial display from fully interactive. Inspect class loading, dependency initialization, synchronous work, and Baseline Profile coverage.

## 4. Benchmark the same journey before and after

Use Macrobenchmark for user journeys such as startup, scrolling, and navigation. Use Microbenchmark for isolated hot code where the result is meaningful. Run release builds on representative physical devices, warm up consistently, repeat enough iterations, and compare percentiles rather than one lucky run.

Control thermal state and background load. Do not compare a debug build on one device with a release build on another. Keep the exact benchmark scenario, device metadata, dataset, and trace with the result.

A useful report includes:
- Hypothesis and trace evidence.
- Change made and why it addresses the critical path.
- Before/after metric and distribution.
- Device/build/dataset conditions.
- Correctness and visual regression checks.
- Known trade-offs.

## 5. Baseline Profiles: useful, but not magic

Baseline Profiles precompile code paths important to startup and common user journeys. They complement reducing main-thread work; they do not fix inefficient algorithms, blocking I/O, oversized images, or expensive drawing.

Verify that the release pipeline generates and packages the profile, that the intended journey is exercised, and that the installed release artifact contains the expected profile. Measure cold startup separately from warm startup.

## 6. Production guardrails

For high-value flows:
- Keep representative Macrobenchmark journeys.
- Track performance by device class and app version.
- Establish budgets from observed variance and user impact.
- Run performance checks in CI or scheduled jobs where infrastructure permits.
- Preserve traces for regressions.
- Roll out risky changes gradually and define rollback criteria.

A performance budget should account for device tiers; one universal frame threshold can hide regressions on low-end hardware or be unrealistic on constrained environments.

## 7. Staff-level scenario: shared component jank across teams

A shared card component is used by six product teams and causes jank on lower-end devices.

A strong response:
1. Collect representative traces from affected teams and devices.
2. Separate composition, measurement, draw, image, and GPU causes.
3. Reproduce with a minimal fixture and a shared benchmark.
4. Define a component-level contract: supported content, image sizing, semantics, and performance assumptions.
5. Fix the measured bottleneck and preserve before/after evidence.
6. Add a regression benchmark and ownership model.
7. Communicate impact, rollout, and rollback.

Do not demand that every team adopt the same implementation until the evidence shows the shared abstraction is the cause.

## 8. Interview answer: “How do you optimize Compose?”

“I start from a user-visible symptom and a reproducible journey. I capture a release-like trace and identify whether the critical path is composition, measure, draw, image decode, allocation/GC, main-thread blocking, or GPU. I change one cause at a time, rerun the same Macrobenchmark on representative devices, and compare frame-time distributions and jank. I retain the trace and add a regression guardrail. Recomposition count is a clue, not the success metric.”

## 9. Hands-on performance investigation

Build a feed with 100 mixed cards, remote-sized image fixtures, text, and an animated toolbar.

1. Benchmark cold start and a fixed scroll journey.
2. Capture Perfetto during the worst interaction.
3. Identify the critical path.
4. Write a hypothesis before changing code.
5. Make one targeted change.
6. Repeat the exact benchmark and compare distributions.
7. Record the trace and conditions in a short performance report.

**Acceptance criteria:** the fix is linked to trace evidence; benchmark conditions are reproducible; correctness/accessibility are preserved; the claimed improvement is supported by measured data.

## References

- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Perfetto](https://perfetto.dev/docs/)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)
