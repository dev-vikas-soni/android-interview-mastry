plugins {
    id("com.example.kotlin-library")
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:2.1.20")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.12.2")
}
