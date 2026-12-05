# Module Graph & Dependency Boundaries

## 1. Example module graph

~~~mermaid
flowchart TD
    APP[app] --> F1[feature:home]
    APP --> F2[feature:checkout]
    F1 --> CORE[core:designsystem]
    F1 --> DOMAIN[core:domain]
    F2 --> DOMAIN
    F2 --> DATA[core:data]
    DATA --> NETWORK[core:network]
    DATA --> DB[core:database]
    BUILD[build-logic] -. configures .-> APP
    BUILD -. configures .-> F1
    BUILD -. configures .-> F2
~~~

This is illustrative, not a universal template. A domain module should not depend on Android UI or transport details. Feature modules should depend on stable contracts, not each other's internals.

## 2. API versus implementation

Use Gradle api only when downstream consumers need types on the public compile classpath. Prefer implementation to keep dependencies encapsulated and reduce unnecessary recompilation. Exposing a dependency through API expands the compatibility surface.

## 3. Avoid cycles

A dependency cycle often indicates unclear ownership. Extract a stable contract or move shared policy to a lower-level module. Do not create a catch-all common module that accumulates unrelated dependencies.

## 4. Feature boundaries

A feature module should own its UI and feature-specific orchestration. Cross-feature navigation should use explicit destination contracts or a central navigation boundary. Avoid reaching into another feature's internal ViewModel or repository.

## 5. Migration strategy

1. Map current dependency graph and identify cycles.
2. Pick a high-value vertical slice with clear ownership.
3. Define API and implementation boundary.
4. Move code without changing behavior first.
5. Add dependency validation and build metrics.
6. Migrate one capability at a time; delete obsolete paths.
7. Reassess whether each module still earns its maintenance cost.

## 6. Metrics

Track configuration time, critical-path task time, incremental build time, module compile fan-out, test isolation, dependency violations, and team lead time. Module count alone is not a success metric.

## References
- [Android modularization guide](https://developer.android.com/topic/modularization)
- [Gradle multi-project builds](https://docs.gradle.org/current/userguide/multi_project_builds.html)
