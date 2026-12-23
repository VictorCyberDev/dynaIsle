// Pure-Kotlin domain module — deliberately has NO Android Gradle plugin dependency and NO
// android.* imports. This is where ActivityCoordinator/IslandActivity live (directive §8.1
// "Domain" layer): they're testable with plain JUnit on the JVM, without an emulator,
// Robolectric, or the Android Gradle Plugin at all.
plugins {
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}

kotlin {
    jvmToolchain(17)
}
