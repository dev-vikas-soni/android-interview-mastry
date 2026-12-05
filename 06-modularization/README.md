# Android Modularization

## Topic map
- [Module graph and boundaries](01-module-graph-and-boundaries.md)
- [Modularization interview scenarios](02-modularization-interview-scenarios.md)
- [Dependency governance](03-dependency-governance.md)

Modularization is an organizational and technical boundary strategy. It can improve ownership, build parallelism, reuse, test isolation, and dependency governance—but it also adds Gradle configuration, API design, navigation, and integration overhead.

## Decision questions
1. Which team owns the module and its public API?
2. What changes independently from the rest of the app?
3. Does the boundary reduce coupling or merely move files?
4. Does it improve build/test feedback?
5. How are dependencies constrained and checked?
6. What is the migration and rollback plan?

## Resources
- [Android modularization guide](https://developer.android.com/topic/modularization)
- [Gradle multi-project builds](https://docs.gradle.org/current/userguide/multi_project_builds.html)
