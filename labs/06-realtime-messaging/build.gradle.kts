plugins { kotlin("jvm") version "2.1.20" }
kotlin { jvmToolchain(17) }
dependencies {
    testImplementation("junit:junit:4.13.2")
}
tasks.test { useJUnit()
}
