plugins {
    kotlin("multiplatform") version "2.1.20"
    id("com.android.library") version "8.9.1"
    id("org.jetbrains.kotlinx.binary-compatibility-validator") version "0.17.0"
}

kotlin {
    androidTarget()
    jvm()
    iosArm64()
    iosSimulatorArm64()
    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
        binaries.framework { baseName = "Shared"; isStatic = true }
    }
    sourceSets {
        commonMain.dependencies { }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
android {
    namespace = "com.example.kmp.shared"
    compileSdk = 35
    defaultConfig { minSdk = 24 }
}
