# Build Systems, Gradle & CI/CD

This section explains how Android builds work, how to make them faster, and how to check code automatically before it is merged or released.

## Read these chapters
- [Gradle build steps and caching](01-gradle-lifecycle-and-caching.md)
- [Convention plugins and CI](02-convention-plugins-and-ci.md)
- [Building a custom Gradle plugin](03-custom-gradle-plugin-development.md)
- [Gradle talks and resources](videos-and-talks.md)

## Questions to practise
What happens during Gradle initialization, configuration, and execution? What is the difference between the build cache and configuration cache? Why should tasks declare their inputs and outputs? How do convention plugins keep build rules consistent? How do you test a plugin and find a slow build?

Use a small example to explain each answer. Avoid explaining Gradle only by listing terms.
## Integrated practice
- [Build platform and CI migration](04-build-platform-engineering-case.md) — convention plugins, TestKit, cache trust, CI isolation, and measurable migration.
