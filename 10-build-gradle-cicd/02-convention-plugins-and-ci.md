# Convention Plugins & CI Engineering

## 1. Why convention plugins

Convention plugins encode build policy once: Kotlin/compiler settings, Android defaults, test conventions, publishing configuration, and quality checks. They reduce drift across modules and provide one place to evolve build standards.

Prefer an included build such as build-logic for substantial reusable build logic. buildSrc is convenient but can couple build logic compilation to broad build invalidation. Choose based on scale and team ownership.

## 2. Plugin design principles

- Apply only the plugins needed by a module role.
- Expose typed extension properties for intentional configuration.
- Use lazy Providers and task registration.
- Avoid reaching across projects to mutate other projects' tasks.
- Keep task actions isolated and declare inputs/outputs.
- Test plugin behavior with Gradle TestKit.
- Document supported Gradle, AGP, Kotlin, and JDK versions.

## 3. CI pipeline

~~~mermaid
flowchart TD
    A[Pull request] --> B[Checkout and toolchain setup]
    B --> C[Dependency verification and static checks]
    C --> D[Compile affected modules]
    D --> E[Unit and integration tests]
    E --> F[Package and validate artifacts]
    F --> G[Publish test reports and build scan]
    G --> H[Merge gate]
    H --> I[Release pipeline with signing]
    I --> J[Staged rollout and monitoring]
~~~

Use a CI matrix only where target/platform differences justify it. Apple targets require macOS runners; avoid running redundant full matrices on every small change when affected-module analysis is reliable.

## 4. Cache and security

Remote caches can improve throughput but are a trust boundary. Do not let untrusted pull requests publish cache entries consumed by privileged release jobs. Protect signing keys and publishing credentials with least privilege, short-lived credentials where supported, and restricted environments. Never print secrets in logs.

## 5. Measure the developer experience

Track queue time, execution time, cache hit rate, flaky failure rate, and time from PR open to trustworthy feedback. A faster pipeline that silently skips meaningful validation is not an improvement.

## References
- [Gradle plugin development](https://docs.gradle.org/current/userguide/custom_plugins.html)
- [Gradle TestKit](https://docs.gradle.org/current/userguide/test_kit.html)
- [Gradle Configuration Cache](https://docs.gradle.org/current/userguide/configuration_cache.html)
