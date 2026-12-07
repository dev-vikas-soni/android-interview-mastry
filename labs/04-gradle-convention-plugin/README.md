# Lab 04 — Gradle convention plugin with TestKit

## Objective

Create a convention plugin that standardizes Kotlin library configuration without eagerly realizing every project task.

## Suggested layout

```text
build-logic/
  build.gradle.kts
  settings.gradle.kts
  src/main/kotlin/
    acme.kotlin-library.gradle.kts
  src/test/kotlin/
    KotlinLibraryConventionPluginTest.kt
```

## Implementation requirements

- Use an included build for build logic.
- Apply plugins through the plugin manager; avoid brittle after-everything callbacks.
- Configure tasks lazily with typed task APIs and `configureEach`.
- Keep plugin inputs explicit and avoid reading undeclared environment state during configuration.
- Make defaults overridable through documented extension properties or Gradle conventions.
- Avoid hardcoding credentials or publishing secrets.
- Add plugin marker/dependency setup and pin plugin versions centrally.

## TestKit scenarios

- Applying the plugin configures the expected Kotlin compilation and test tasks.
- The plugin is idempotent under the supported application model.
- User overrides win where documented.
- A task can be configured without realizing unrelated tasks.
- Configuration-cache compatibility is checked with `--configuration-cache`.
- Failure messages identify missing configuration and actionable remediation.

## Example functional test shape

```kotlin
class KotlinLibraryConventionPluginTest {
    @Test
    fun `plugin configures kotlin library conventions`() {
        val result = GradleRunner.create()
            .withProjectDir(tempDir.toFile())
            .withPluginClasspath()
            .withArguments("tasks", "--stacktrace")
            .build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":tasks")?.outcome)
    }
}
```

Adapt the test fixture and plugin ID to the actual implementation. Add assertions against behavior, not internal implementation details.

## Runnable project

This folder now contains an included-build convention plugin, a sample Kotlin library, and Gradle TestKit functional tests. See [RUNNABLE-LAB.md](RUNNABLE-LAB.md) for commands. CI runs the plugin tests and sample-library tests.

## Interview probes

- Explain initialization, configuration, and execution phases.
- Difference between build cache and configuration cache?
- What makes a task cacheable, and which inputs/outputs must be declared?
- Why are configuration-time file reads and process environment access dangerous?
- How would you roll out a convention plugin across 100 modules without blocking teams?


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
