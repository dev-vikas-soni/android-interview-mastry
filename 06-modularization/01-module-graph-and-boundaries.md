# Module Graph & Boundaries

## 1. Why modularize

Modularization is an investment in independent change, ownership, build isolation, reuse, and testability. It is not automatically faster to build or easier to maintain. Too many tiny modules increase Gradle configuration, dependency management, navigation, and API overhead. Too few modules increase coupling and make parallel work difficult.

Start with a problem statement: slow incremental builds, unclear ownership, accidental dependencies, duplicated capabilities, poor test isolation, or product variants that require composition. Choose boundaries that solve those problems measurably.

## 2. Module taxonomy

A common shape is:

- **app:** composition root, app startup, top-level navigation and DI wiring.
- **feature modules:** user-facing vertical slices.
- **core/domain:** stable business policies and contracts shared across features.
- **core/data:** reusable data capabilities and repository implementations.
- **core/designsystem:** visual primitives and design tokens.
- **core/network/database:** infrastructure wrappers where shared ownership exists.

These are examples, not mandatory names. Avoid a universal core module that becomes a dumping ground. A feature should own its UI and feature-specific policy; shared modules should own capabilities with multiple legitimate consumers.

## 3. Dependency graph

```mermaid
flowchart TD
    APP[app] --> F1[feature:catalog]
    APP --> F2[feature:checkout]
    F1 --> DOMAIN[core:domain-contracts]
    F2 --> DOMAIN
    F1 --> DESIGN[core:designsystem]
    F2 --> DESIGN
    DATA[core:data] --> DOMAIN
    DATA --> NET[core:network]
    DATA --> DB[core:database]
```

The graph should be directed and acyclic. Features should not depend on each other directly merely to navigate or share data. Communicate through stable contracts, app-level orchestration, or a deliberately owned capability module. Avoid making app the dependency of feature modules.

## 4. API versus implementation dependencies

Use implementation for internal dependencies and api only when consumers need the dependency's public types in their compile surface. api expands transitive visibility and can increase recompilation and coupling. Do not expose Retrofit, Room, or platform implementation types through public feature contracts unless that is an intentional API.

Use compileOnly/runtimeOnly sparingly and understand their packaging implications. Public module APIs should be small and stable; internal implementation changes should not force downstream source changes.

## 5. Feature boundary design

Prefer vertical slices aligned to cohesive product capability, with UI, state holder, domain policy, and feature-specific data wiring owned together. Split by technical layer only when multiple features genuinely share a capability or the team boundary demands it. A single global ViewModel or repository shared by unrelated features creates hidden coupling.

Define navigation contracts explicitly. A feature can expose a route/deep-link contract or navigation entry point without requiring another feature to import its implementation. Validate incoming arguments and keep domain authorization outside navigation.

## 6. Gradle implementation

Use convention plugins to centralize common build behavior and typed module configuration. Keep plugin application deterministic and avoid duplicated plugin/version logic. Centralize dependency versions and repositories. Use dependency analysis and build scans to understand actual graph/build cost before introducing optimization complexity.

A module is not isolated merely because it has its own build.gradle.kts. Source dependencies, generated code, annotation processors, resource merging, and public API leaks can still create broad invalidation. Measure configuration and task execution separately.

## 7. Enforce boundaries

Use Gradle dependency constraints, custom verification tasks, architecture tests, and CI checks to prevent forbidden dependencies. Examples: feature modules cannot depend on app; domain modules cannot depend on Android UI; one feature cannot import another feature's implementation. Keep rules executable and documented.

Do not rely solely on package naming. Kotlin visibility is module-scoped for internal declarations, but public types can still leak. Use explicit API mode for published libraries and API surface review for shared modules.

## 8. Migration strategy

1. Map current dependency graph and identify pain.
2. Choose one vertical slice with a clear seam.
3. Extract behind stable interfaces and keep behavior unchanged.
4. Add build and architecture checks.
5. Measure build time, defect rate, and ownership clarity.
6. Expand only when evidence supports the next boundary.

Avoid a large-bang rewrite. Preserve release cadence and create rollback points. Track migration cost as well as end-state benefits.

## 9. Interview questions with answer signals

- **When should you create a module?** When independent ownership, reuse, build isolation, or dependency enforcement justifies its cost.
- **api vs implementation?** api exposes transitive compile-time types; implementation keeps dependencies internal.
- **How prevent feature coupling?** Directed graph, stable contracts, app composition root, and automated dependency rules.
- **Why not one module per class?** Configuration and coordination overhead can exceed isolation benefits.
- **How measure success?** Incremental build metrics, dependency violations, team lead time, test isolation, and change blast radius.

## 10. Staff scenario

A 100-module app has slow sync builds and circular feature dependencies. Establish a baseline, classify modules by ownership and graph centrality, identify high-fanout APIs and expensive processors, then propose staged graph simplification. Add automated rules and ownership contracts. Do not promise that reducing module count alone fixes build time; measure configuration, compilation, codegen, and cache behavior separately.

## 11. Practice lab

Create app, two feature modules, domain contracts, data implementation, and design system. Add a forbidden-dependency test. Introduce a feature-to-feature dependency and make CI fail. Compare api and implementation with a small compile experiment and record the resulting public surface.

## Senior-level modularization answers

### “Does more modules mean faster builds?”
Not necessarily. Modules add configuration and dependency-graph overhead. Parallelism can improve when independent work is well partitioned, but excessive tiny modules can increase configuration, classpath and coordination cost. I measure configuration time, task execution, cache hit rate and critical path before changing module count.

### “What is a healthy module boundary?”
A boundary owns a cohesive capability, exposes a small stable API and hides implementation dependencies. I look for dependency direction, change frequency, team ownership, build impact and testability. A module split that creates circular dependencies or a large shared API is not a successful boundary.

### “Should feature modules depend on one another?”
Usually avoid direct feature-to-feature dependencies because they couple release and ownership. Shared contracts/navigation abstractions or an application composition layer can coordinate features. If a direct dependency is necessary, make the dependency explicit and verify the graph remains acyclic.
