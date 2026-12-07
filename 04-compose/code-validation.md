# Compose Kotlin Example Validation

## Scope

The Compose folder is an interview-notes collection. The repository root listing contains no Gradle wrapper, settings.gradle(.kts), build.gradle(.kts), or Android sample module. Therefore the Kotlin snippets cannot be compiled or instrumented as part of this repository as it currently exists.

## Static review performed

- Replaced misleading or incomplete import descriptions where identified.
- Corrected the custom Layout import to androidx.compose.ui.layout.Layout.
- Corrected the drawing example to use androidx.compose.ui.graphics.drawscope.Stroke and androidx.compose.ui.graphics.StrokeCap.
- Added the missing Box content lambda and imports to the pointer-input example.
- Wrapped the Compose UI test in a test class and documented the required Compose UI test dependency and imports.
- Documented Kotlin/API assumptions for data objects, strong skipping, lifecycle-aware collection, and version-sensitive Modifier.Node/shared-transition APIs.
- Marked custom Layout's bounded-height assumption explicitly.

## Not claimed

No Gradle compilation, Android lint, instrumented test, screenshot test, or Macrobenchmark run has been performed. A static Markdown/API review is not equivalent to a successful build. To complete executable validation, add a minimal Android sample module with pinned Kotlin, Compose compiler plugin, Compose BOM/UI/Foundation/Material3, Lifecycle Compose, Navigation, and Compose UI test dependencies, then run assembleDebug and connectedDebugAndroidTest on CI.

## Follow-up acceptance criteria

1. Every code fence is copied into a sample source file with its stated imports.
2. Compile against the repository's pinned Kotlin and Compose versions.
3. Run instrumented UI tests on an emulator.
4. Add a Macrobenchmark module for at least one feed-scroll and one startup journey.
5. Record toolchain versions and CI results in this file.
