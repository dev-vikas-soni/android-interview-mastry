# Gradle Lifecycle & Caching

## In simple terms

A Gradle build has three main stages: it finds the projects, reads the build files and prepares the tasks, then runs the tasks that are needed. Work done while Gradle is preparing the build can slow down every build. Caches help avoid repeating work, but each cache has a different purpose.


## 1. Lifecycle and performance model

```mermaid
flowchart TD
 A[gradlew invocation] --> B[Initialization]
 B --> C[Settings evaluation]
 C --> D[Project configuration]
 D --> E[Task graph calculation]
 E --> F[Task execution]
 F --> G[Outputs and reports]
```

Initialization determines participating builds/projects. Settings establishes project structure and plugin/dependency management. Configuration evaluates build logic and registers/configures tasks. Gradle calculates the task graph, then executes required tasks. Expensive work during configuration affects every invocation, even when the task is not selected.

Separate configuration time, task execution time, dependency resolution, Kotlin/Java compilation, code generation, packaging, and CI queue time. A single total build duration hides the actual bottleneck.

## 2. Lazy configuration

Prefer register/configureEach and Provider-based wiring over eager task creation and immediate value reads.

```kotlin
abstract class VerifyMetadataTask : DefaultTask() {
    @get:InputFile
    abstract val inputFile: RegularFileProperty

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val source = inputFile.get().asFile
        val report = reportFile.get().asFile
        report.parentFile.mkdirs()
        report.writeText("Verified: ${source.name}")
    }
}

tasks.register<VerifyMetadataTask>("verifyMetadata") {
    inputFile.set(layout.projectDirectory.file("metadata.json"))
    reportFile.set(layout.buildDirectory.file("reports/metadata.txt"))
}
```

Typed properties make task inputs/outputs explicit and support Gradle's incremental model. Avoid doing file reads, network calls, process execution, or environment-dependent work while configuring the task.

## 3. Three mechanisms that are often confused

| Mechanism | Reuses | Scope |
|---|---|---|
| Up-to-date checking | Existing local task outputs | Local build |
| Build cache | Outputs of cacheable tasks | Local/remote cache |
| Configuration cache | Configured task graph/configuration state | Across invocations |

Build cache correctness depends on complete inputs/outputs and relocatable task behavior. Configuration cache compatibility depends on build logic avoiding unsupported access to Gradle model state during execution. They solve different costs and can be enabled together.

## 4. Task cacheability and relocatability

A task should declare every value that affects output as an input and every generated artifact as output. Include relevant environment/toolchain values as inputs where they influence results. Avoid reading undeclared files, current time, random values, or machine-specific paths without modeling them.

Path sensitivity matters: absolute path sensitivity can prevent cache reuse across machines, while relative/none should be selected only when correct. Never mark a task cacheable if it has side effects outside declared outputs or depends on hidden machine state.

## 5. Configuration cache pitfalls

Common problems include accessing Project/Gradle objects from task actions, capturing mutable build model state, using unsupported listeners, and doing eager work in configuration. Use providers and typed task properties, isolate task actions, and run with configuration cache enabled in CI. Do not suppress warnings without understanding the correctness implications.

## 6. Debugging cache misses

1. Confirm the task is cacheable and executed in a cache-enabled build.
2. Inspect cacheability reasons and task inputs.
3. Compare input snapshots and path sensitivity.
4. Check environment variables, toolchain, locale, and generated inputs.
5. Verify task output is deterministic.
6. Re-run from clean checkout and another workspace.
7. Confirm remote cache trust/credentials and hit/miss logs.

A cache hit is not proof of correctness if the task omitted an input. Test output equivalence between cached and uncached executions.

## 7. Performance workflow

Establish representative clean and incremental builds. Use build scans/profiling to identify configuration time and critical path. Fix eager configuration and unnecessary project coupling first. Then enable local/remote cache and parallelism where safe. Track median and p95 developer/CI feedback time, cache hit rate, and flaky build failures.

## 8. Interview questions and answer signals

- **Configuration cache vs build cache?** Configured task graph vs task outputs.
- **What makes a task cacheable?** Deterministic output from declared inputs with declared outputs and no hidden side effects.
- **Why is afterEvaluate risky?** It often signals eager/cross-project configuration and breaks lazy model assumptions.
- **How diagnose a miss?** Inspect inputs, path sensitivity, cacheability reasons, and environment.
- **Can cache hide a bug?** Yes, if inputs are incomplete; validate cached and clean output equivalence.

## 9. Practice lab

Implement a typed custom task, run twice, change one input, move the checkout directory, and enable configuration cache. Observe which executions are up-to-date/cache hits. Deliberately omit an input and demonstrate why incorrect cache metadata can return stale output.

## References
- [Gradle build lifecycle](https://docs.gradle.org/current/userguide/build_lifecycle.html)
- [Build cache](https://docs.gradle.org/current/userguide/build_cache.html)
- [Configuration cache](https://docs.gradle.org/current/userguide/configuration_cache.html)
- [Lazy configuration](https://docs.gradle.org/current/userguide/lazy_configuration.html)

## Senior-level Gradle answers

### “What is the difference between build cache and configuration cache?”
Build cache reuses task outputs when declared inputs match. Configuration cache reuses the configured task graph/state for a compatible invocation. They solve different phases and require different correctness constraints. A task with undeclared inputs/outputs can make build-cache reuse incorrect; configuration-time side effects can break configuration cache.

### “Why is configuration avoidance important?”
It avoids realizing/configuring tasks that are not needed. Use lazy task registration and provider-based wiring rather than eagerly creating tasks or reading values during configuration. Measure configuration time and validate configuration-cache compatibility.

### “Why can a cache make a broken build look green?”
If task inputs are incomplete or environment state is not modeled, stale outputs may be reused. Correct task input/output declarations and clean-cache CI runs are essential. Cache hits should be reproducible from declared inputs, not accidental machine state.
