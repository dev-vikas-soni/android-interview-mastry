# Compose Kotlin Example Validation

## Scope and current status

This folder is a Markdown interview guide, not a Gradle Android application. The repository does not currently provide a dedicated Compose sample module with a pinned Kotlin/Compose toolchain. The examples have therefore received a **static review only**; they have not been compiled or run as an Android app.

## Review performed

- Reworked the examples to explain the feature scenario, ownership, expected behavior, and failure mode before presenting code.
- Added or clarified imports and dependency assumptions for representative Compose snippets.
- Corrected the custom Layout import to `androidx.compose.ui.layout.Layout`.
- Corrected drawing imports to use `androidx.compose.ui.graphics.drawscope.Stroke` and `androidx.compose.ui.graphics.StrokeCap`.
- Added explicit pointer-input callback freshness and lifecycle explanation.
- Documented Kotlin language assumptions such as `data object` (Kotlin 1.9+) and toolchain-sensitive strong-skipping behavior.
- Added caveats for bounded/unbounded custom layout constraints, overflow, RTL, and font scaling.
- Clarified that Compose UI tests require the UI-test dependency and an Android instrumented test source set.
- Added accessibility expectations for Canvas/custom-drawn controls.
- Added explicit distinctions between rotation, process recreation, and durable domain state.

## Not performed — do not infer these passed

- No Gradle compilation or Kotlin compiler validation.
- No Android Lint or Compose compiler report generation.
- No emulator/device instrumented test execution.
- No screenshot/golden test execution.
- No Macrobenchmark, Perfetto capture, or Baseline Profile generation.

A static Markdown/API review is not a substitute for these checks. Some snippets are intentionally focused excerpts and refer to feature-specific models or helper composables that are described in the surrounding text.

## Recommended executable validation project

Add a small Android sample module with:
- Pinned Gradle wrapper, Android Gradle Plugin, Kotlin, and Compose compiler plugin versions.
- Compose BOM plus UI, Foundation, Material3, tooling, and test dependencies.
- Lifecycle Compose and Navigation dependencies for the relevant chapters.
- A sample app containing extracted feature examples.
- Unit and instrumented test source sets.
- A Macrobenchmark module for startup and a mixed-content feed scroll.

Then:
1. Copy each snippet into a named source file with its documented imports.
2. Compile against the pinned toolchain.
3. Run unit tests and `connectedDebugAndroidTest` on CI.
4. Run screenshot tests for RTL, large font, and themes.
5. Run Macrobenchmark on representative physical/emulated device profiles.
6. Record toolchain versions, commands, and CI run links below.

## Executable validation results

Not yet run. Leave this section unchanged until a real CI/device run provides evidence.
