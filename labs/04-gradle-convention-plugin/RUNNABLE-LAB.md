# Run the Gradle convention plugin lab

## Requirements

- JDK 17
- Gradle 8.13 (the version used by the GitHub Actions workflow)
- Network access to resolve Gradle Plugin Portal and Maven Central dependencies

Open this directory in IntelliJ IDEA/Android Studio as a Gradle project, or run from the repository root:

~~~bash
gradle -p labs/04-gradle-convention-plugin/build-logic test --no-daemon
gradle -p labs/04-gradle-convention-plugin :sample-library:test --no-daemon
~~~

## What the plugin standardizes

Plugin ID: com.example.kotlin-library

- Applies Kotlin/JVM through PluginManager.
- Uses a Java 17 toolchain.
- Configures Kotlin compilation lazily through tasks.withType(...).configureEach.
- Configures test tasks to use JUnit Platform.
- Does not perform configuration-time network/file I/O or read undeclared environment state.

## TestKit coverage

- Applies the plugin to an isolated fixture and compiles/tests a Kotlin class.
- Verifies the Kotlin compile and test tasks execute.
- Runs the configuration-cache command twice and checks that the second invocation reuses the cache.

The GitHub Actions workflow runs both commands above. A green TestKit task proves the fixture behavior on the CI toolchain; it does not establish compatibility with Gradle versions outside the declared matrix or validate a published plugin artifact in a separate repository.

## Production extension exercises

This is deliberately a minimal convention plugin. Before adopting it across a real repository, add explicit plugin version governance, supported Gradle/Kotlin matrix, convention extension for opt-in defaults, functional tests for overrides and unsupported combinations, configuration-cache diagnostics, plugin validation, and migration strategy. Do not centralize every team's special case into one plugin.
