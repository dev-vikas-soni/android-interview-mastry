# Android Modularization

## Why modularize

Modularization is an organizational and technical boundary strategy. It can improve ownership, build parallelism, reuse, test isolation, and dependency governance—but it also adds Gradle configuration, API design, navigation, and integration overhead.

## Coverage plan

- Module types: app, feature, core, domain, data, platform, build logic.
- Dependency direction and allowed-dependency rules.
- API/implementation separation and Gradle configurations.
- Feature isolation, navigation contracts, and dynamic delivery trade-offs.
- Build graph performance, configuration cache, and incremental compilation.
- Migration from a monolith and measuring the result.

## Decision questions

1. Which team owns the module and its public API?
2. What changes independently from the rest of the app?
3. Does the boundary reduce coupling or merely move files?
4. Does it improve build/test feedback?
5. How are dependencies constrained and checked?
6. What is the migration and rollback plan?

## Starting resources
- [Android modularization guide](https://developer.android.com/topic/modularization)
- [Gradle multi-project builds](https://docs.gradle.org/current/userguide/multi_project_builds.html)
