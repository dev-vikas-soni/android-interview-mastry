# Run the Gradle convention plugin lab

## Requirements

- JDK 17
- Gradle 8.13 (or the version configured by your team)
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

## Production extension exercises

This is deliberately a minimal convention plugin. Before adopting it across a real repository, add explicit plugin version governance, supported Gradle/Kotlin matrix, convention extension for opt-in defaults, functional tests for overrides and unsupported combinations, configuration-cache diagnostics, plugin validation, and migration strategy. Do not centralize every team's special case into one plugin.
