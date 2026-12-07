# Android Modularization

Modularization means splitting an app into smaller parts with clear jobs and clear rules for how they depend on each other. It can help teams work independently and can make builds and tests faster. It can also add extra setup and make changes across modules harder.

## Read these chapters
- [Module graph and boundaries](01-module-graph-and-boundaries.md)
- [Modularization interview scenarios](02-modularization-interview-scenarios.md)
- [Managing dependencies](03-dependency-governance.md)

## Questions to ask before creating a module
1. Who owns this module and its public API?
2. Does this part of the app change independently?
3. Does the new boundary reduce dependencies, or only move files?
4. Will builds and tests become easier?
5. How will we stop unwanted dependencies from being added?
6. How can we move to this design safely and roll back if needed?

Resources: [Android modularization guide](https://developer.android.com/topic/modularization) · [Gradle multi-project builds](https://docs.gradle.org/current/userguide/multi_project_builds.html)
## Integrated practice
- [Checkout extraction and build governance case](04-migration-and-build-governance-case.md) — migrate a feature from a monolith, enforce boundaries, and measure the result.
