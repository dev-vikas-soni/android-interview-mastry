# Gradle Lifecycle & Caching

## 1. Build lifecycle

~~~mermaid
flowchart TD
    A[gradlew invocation] --> B[Initialization]
    B --> C[Settings and project structure]
    C --> D[Configuration]
    D --> E[Configure projects and task graph]
    E --> F[Execution]
    F --> G[Run selected tasks]
~~~

Initialization determines participating projects. Configuration evaluates build logic and determines the task graph. Execution runs selected tasks and dependencies. A common performance mistake is doing expensive work eagerly during configuration even when a task is not needed.

## 2. Lazy configuration

Prefer task registration and provider-based wiring over eager task creation and immediate value reads.

~~~kotlin
tasks.register("verifyMetadata") {
    inputs.file(layout.projectDirectory.file("metadata.json"))
    outputs.file(layout.buildDirectory.file("reports/metadata.txt"))
    doLast {
        val inputFile = inputs.files.singleFile
        val outputFile = outputs.files.singleFile
        outputFile.writeText(inputFile.readText())
    }
}
~~~

This is a teaching example; production tasks should use typed task properties and avoid ad hoc file access where possible. Declare every input/output so Gradle can reason about up-to-date and cache behavior.

## 3. Configuration cache vs build cache

| Cache | What it reuses | Main concern |
|---|---|---|
| Configuration cache | Configured task graph/configuration result | Build logic must satisfy configuration-cache requirements |
| Build cache | Outputs of cacheable tasks | Correct input/output declarations and relocatability |
| Up-to-date checks | Local task outputs when inputs unchanged | Accurate task inputs/outputs |

They solve different costs and can be used together.

## 4. Configuration-cache compatibility

Common issues include accessing Project or Gradle model objects at execution time, capturing unsupported mutable state in task actions, and doing undeclared configuration-time work. Use provider APIs and typed task properties. Run with configuration cache enabled and fix reported problems rather than suppressing them without understanding.

## 5. Build performance workflow

1. Define representative clean and incremental builds.
2. Capture baseline duration, configuration time, critical path, and cache hit rate.
3. Separate configuration bottlenecks from task execution bottlenecks.
4. Fix eager configuration and task input/output declarations.
5. Enable local/remote build cache where trust and infrastructure allow.
6. Verify reproducibility and correctness after cache hits.
7. Track median and tail build times across CI and developer environments.

## 6. Interview questions

- What is the difference between configuration cache and build cache?
- Why is afterEvaluate often a design smell?
- What makes a task cacheable and relocatable?
- How do you debug a cache miss?
- How do you structure convention plugins in a multi-module build?
- How do you prevent credentials from leaking into build logs or cache keys?

## References
- [Gradle build lifecycle](https://docs.gradle.org/current/userguide/build_lifecycle.html)
- [Configuration Cache](https://docs.gradle.org/current/userguide/configuration_cache.html)
- [Configuration Cache requirements](https://docs.gradle.org/current/userguide/configuration_cache_requirements.html)
- [Build Cache](https://docs.gradle.org/current/userguide/build_cache.html)
