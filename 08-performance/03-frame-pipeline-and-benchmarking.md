# Frame Pipeline, Jank & Benchmarking

## Start with the rendering symptom
"Scrolling is slow" is not a diagnosis. Define the journey, device/API cohort, refresh rate, app build, data volume, and whether the issue is missed frames, slow input response, image placeholders, layout instability, or animation hitching. Distinguish frame deadline misses from low average FPS; a smooth average can hide long-tail jank.

## Frame pipeline mental model
Input dispatch, app main-thread work, measure/layout, display-list recording, RenderThread work, GPU execution, SurfaceFlinger composition, and display presentation form a pipeline. A slow frame may be CPU-bound, GPU-bound, blocked on synchronization, or delayed by scheduling. The 60/90/120 Hz intervals are approximately 16.7/11.1/8.3 ms, but the app does not own that entire interval.

## Investigation sequence
1. Reproduce on a representative physical device with a release-like/profileable build.
2. Capture a Perfetto/system trace during the exact interaction.
3. Inspect main thread, RenderThread, binder waits, locks, GC, CPU scheduling, and GPU/frame timeline.
4. Determine whether cost scales with visible item count, image size, state invalidation, or data volume.
5. Form one hypothesis and change one dominant cause.
6. Repeat the same benchmark and compare distributions across multiple runs.
7. Roll out gradually and monitor real-user frame metrics by device cohort.

## Compose-specific reasoning
High recomposition counts alone do not prove jank. Inspect whether recomposition performs expensive work, whether state reads invalidate too much UI, whether unstable parameters defeat skipping, and whether layout/draw work dominates instead. Keep expensive sorting, parsing, and image transformation out of composition. Use stable keys for lazy items and avoid unbounded nested scrolling or eager item construction. Confirm with traces and Macrobenchmark rather than optimizing compiler reports in isolation.

## Benchmark design
Use Macrobenchmark for user journeys such as startup, scroll, and navigation. Keep device, OS, app version, compilation mode, data, network, and thermal state controlled. Warmup and compilation mode must match the question. Report median and tail percentiles, frame duration/jank distributions, and repeatability—not one best run.

Microbenchmarks answer a narrow function-level question; they do not replace end-to-end journey benchmarks. Baseline Profiles can improve execution of frequently used code paths but do not fix network latency, blocking I/O, or GPU bottlenecks.

## Common traps
- Benchmarking debug builds or emulator-only behavior.
- Comparing different devices or thermal states.
- Treating recomposition count as a user metric.
- Optimizing average FPS while ignoring slow frames.
- Adding background threads that increase CPU contention.
- Claiming Baseline Profiles fix all startup causes.
- Changing several variables at once and losing causal evidence.

## Interview answer
"I would identify the exact interaction and cohort, then capture a trace on representative hardware. I would classify the bottleneck across main thread, RenderThread, GPU, memory/GC, and scheduling. I would change one cause, rerun the same Macrobenchmark, and verify production metrics after staged rollout."

## Exercise
Record a repeatable lazy-list scroll benchmark. Compare a release build before/after a deliberate expensive item computation. Explain what trace evidence supports the diagnosis and what would falsify it.

**Validation:** measurement methodology guide; no device benchmark was executed.