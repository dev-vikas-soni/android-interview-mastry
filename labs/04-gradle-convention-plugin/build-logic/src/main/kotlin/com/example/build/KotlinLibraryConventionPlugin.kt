package com.example.build

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/**
 * Minimal convention: Kotlin/JVM + Java 17 toolchain + JUnit Platform.
 *
 * All task configuration is lazy. The plugin reads no environment variables,
 * performs no configuration-time network/file I/O, and declares no global listeners.
 */
class KotlinLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("org.jetbrains.kotlin.jvm")

        target.extensions.configure(JavaPluginExtension::class.java) {
            toolchain.languageVersion.set(JavaLanguageVersion.of(17))
        }

        target.tasks.withType(KotlinCompile::class.java).configureEach {
            kotlinOptions.jvmTarget = "17"
        }

        target.tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
        }
    }
}
