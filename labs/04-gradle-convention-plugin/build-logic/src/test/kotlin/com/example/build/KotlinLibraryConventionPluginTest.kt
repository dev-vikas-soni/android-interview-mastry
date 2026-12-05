package com.example.build

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class KotlinLibraryConventionPluginTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun pluginRegistersKotlinTasksAndConfiguresTestTask() {
        val projectDir = temporaryFolder.newFolder("fixture")
        write(projectDir, "settings.gradle.kts", "rootProject.name = \"fixture\"")
        write(
            projectDir,
            "build.gradle.kts",
            """
            plugins { id("com.example.kotlin-library") }
            repositories { mavenCentral() }
            dependencies {
                testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:2.1.20")
                testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.12.2")
            }
            """.trimIndent(),
        )
        write(projectDir, "src/main/kotlin/Sample.kt", "class Sample { fun answer(): Int = 42 }")
        write(
            projectDir,
            "src/test/kotlin/SampleTest.kt",
            """
            import kotlin.test.Test
            import kotlin.test.assertEquals
            class SampleTest {
                @Test fun answerIs42() = assertEquals(42, Sample().answer())
            }
            """.trimIndent(),
        )

        val result = runner(projectDir, "test").build()

        assertEquals(TaskOutcome.SUCCESS, result.task(":test")?.outcome)
        assertEquals(TaskOutcome.SUCCESS, result.task(":compileKotlin")?.outcome)
        assertTrue(result.output.contains("BUILD SUCCESSFUL"))
    }

    @Test
    fun pluginIsConfigurationCacheCompatible() {
        val projectDir = temporaryFolder.newFolder("configuration-cache")
        write(projectDir, "settings.gradle.kts", "rootProject.name = \"cache-fixture\"")
        write(
            projectDir,
            "build.gradle.kts",
            """plugins { id("com.example.kotlin-library") }""",
        )

        val first = runner(projectDir, "help", "--configuration-cache").build()
        val second = runner(projectDir, "help", "--configuration-cache").build()

        assertEquals(TaskOutcome.SUCCESS, first.task(":help")?.outcome)
        assertEquals(TaskOutcome.SUCCESS, second.task(":help")?.outcome)
        assertTrue(second.output.contains("Reusing configuration cache"))
    }

    private fun runner(projectDir: File, vararg arguments: String): GradleRunner =
        GradleRunner.create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments(*arguments, "--stacktrace")

    private fun write(projectDir: File, path: String, content: String) {
        val file = projectDir.resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content)
    }
}
