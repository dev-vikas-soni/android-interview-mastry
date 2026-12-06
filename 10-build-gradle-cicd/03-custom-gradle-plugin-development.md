# Custom Gradle Plugin Development

## 1. When a plugin is justified

Build a plugin when build logic is reused, a policy needs enforcement, or a task has a stable domain contract. Do not create a plugin just to hide a handful of lines that are unlikely to be reused. Identify consumers, configuration surface, supported Gradle versions, and expected evolution before implementation.

## 2. Plugin structure

A reusable plugin usually has:
- Plugin entry point that applies conventions and registers extensions/tasks.
- Typed extension for user configuration.
- Task types with typed Property/RegularFileProperty/DirectoryProperty inputs.
- Pure or isolated task action.
- Functional tests using Gradle TestKit.
- Documentation and compatibility matrix.

Avoid mutable static state, direct cross-project task mutation, eager task realization, and network calls during configuration. Do not retain Project objects in task actions.

## 3. Typed task example

```kotlin
abstract class VerifyCatalogTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val catalogFile: RegularFileProperty

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val input = catalogFile.get().asFile
        val output = reportFile.get().asFile
        output.parentFile.mkdirs()
        val text = input.readText()
        require(text.contains("[versions]")) {
            "Version catalog must contain a [versions] section"
        }
        output.writeText("Catalog verified: ${input.name}")
    }
}
```

The example is intentionally small. Production code should parse the format correctly, provide line-aware diagnostics, handle encoding, and define whether malformed input fails or produces a report. Do not implement a partial parser with brittle string matching.

## 4. Lazy registration and extension

Register tasks with tasks.register and wire extension properties using providers. Do not call get() during configuration unless eager realization is truly required. Model conventions with convention(...) and allow explicit consumer override. Keep defaults predictable and document precedence.

## 5. Functional testing with TestKit

TestKit runs a real Gradle build in a temporary project. Test plugin application, task graph, output, failure messages, up-to-date behavior, build-cache reuse, configuration-cache reuse, and supported Gradle versions. Unit tests for helper functions are useful but do not prove plugin behavior in an actual build.

Test both positive and negative cases. Verify that changing an input invalidates the task and moving the project does not break relocatable cache behavior.

## 6. Compatibility and publishing

Define Gradle API baseline, minimum Gradle version, Kotlin/AGP compatibility if relevant, plugin marker publication, versioning, and deprecation policy. Avoid depending on internal Gradle APIs. Test against the declared compatibility matrix and keep plugin implementation dependencies isolated.

## 7. Interview questions and answer signals

- **Why typed task properties?** Gradle can model inputs/outputs, validate configuration, and support caching.
- **Why TestKit?** It exercises plugin behavior in a real build and task graph.
- **How ensure cache correctness?** Complete deterministic inputs/outputs, path sensitivity, and cache-hit tests.
- **Why avoid afterEvaluate?** It undermines lazy configuration and introduces ordering/cross-project coupling.
- **How handle compatibility?** Public extension/API contract, minimum version, matrix testing, deprecation, release notes.

## 8. Practice lab

Create a plugin that validates module metadata. Add a typed extension, task with input/output properties, and TestKit fixtures for valid, invalid, unchanged, changed, and relocated projects. Run with configuration cache and build cache enabled. Publish to a local plugin repository and consume from a separate sample build.

## References
- [Gradle custom plugins](https://docs.gradle.org/current/userguide/custom_plugins.html)
- [Gradle TestKit](https://docs.gradle.org/current/userguide/test_kit.html)
- [Lazy configuration](https://docs.gradle.org/current/userguide/lazy_configuration.html)

## Senior-level Gradle plugin answers

### “Why should a plugin avoid doing work during configuration?”
Configuration should describe the build, not execute expensive external work. Eager file/network/process access harms configuration time and configuration-cache compatibility. Model work as tasks with declared inputs/outputs and use providers/lazy properties.

### “What makes a custom task cacheable?”
Its outputs must be deterministic from declared inputs, and it must not depend on undeclared environment state, current time or network responses. Annotate inputs/outputs correctly, avoid side effects outside declared outputs, and test cache reuse with Gradle TestKit.

### “How do you test a plugin?”
Use TestKit with a temporary fixture project and real Gradle invocation. Assert task outcomes, generated files, configuration-cache behavior and build-cache reuse. Unit tests for helper functions do not prove the plugin integrates correctly with Gradle.
