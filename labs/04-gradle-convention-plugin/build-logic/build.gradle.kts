plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.1.20")
    testImplementation(gradleTestKit())
    testImplementation(kotlin("test-junit"))
    testImplementation("junit:junit:4.13.2")
}

gradlePlugin {
    plugins {
        register("kotlinLibrary") {
            id = "com.example.kotlin-library"
            implementationClass = "com.example.build.KotlinLibraryConventionPlugin"
        }
    }
}

tasks.test {
    useJUnit()
}
