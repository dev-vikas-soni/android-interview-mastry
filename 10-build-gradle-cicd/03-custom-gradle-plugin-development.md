# Custom Gradle Plugin Development

## 1. When to build a plugin

Create a plugin when build logic is reused, policy needs enforcement, or a task has a stable domain contract. Do not create a plugin to hide a few lines of configuration that are unlikely to be reused.

## 2. Plugin design

A well-designed plugin:
- Applies only required plugins.
- Exposes a typed extension for intentional configuration.
- Registers tasks lazily.
- Uses Provider and Property APIs.
- Declares task inputs and outputs.
- Avoids mutable global state and cross-project mutation.
- Is compatible with configuration cache where possible.
- Has TestKit functional tests.

## 3. Example task shape

~~~kotlin
abstract class VerifyCatalogTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val catalogFile: RegularFileProperty

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val input = catalogFile.get().asFile
        val output = reportFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText("Verified: " + input.name)
    }
}
~~~

This illustrates typed inputs/outputs. A real verifier should parse and validate the catalog, produce actionable diagnostics, and avoid relying on machine-specific absolute paths.

## 4. TestKit

Functional tests should create a temporary sample build, apply the plugin, run tasks, and assert output/behavior. Also test configuration-cache reuse and failure messages. Unit tests of helper functions do not prove the plugin works in a real Gradle build.

## 5. Interview questions

- Why use a convention plugin instead of copy-pasted build scripts?
- What makes a custom task cacheable?
- Why should task properties use Provider APIs?
- How do you test configuration-cache compatibility?
- How do you avoid cross-project configuration coupling?

## References
- [Gradle custom plugins](https://docs.gradle.org/current/userguide/custom_plugins.html)
- [Gradle TestKit](https://docs.gradle.org/current/userguide/test_kit.html)
- [Gradle lazy configuration](https://docs.gradle.org/current/userguide/lazy_configuration.html)
