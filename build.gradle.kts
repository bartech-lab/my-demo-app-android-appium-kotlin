import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint) // checks the sources against the official Kotlin style: ./gradlew ktlintCheck
}

// Bytecode level 17 is the JUnit 6 minimum, so any JDK from 17 up can run the suite.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    testImplementation(libs.appium.java.client)
    // java-client 11 depends on selenium-api only and accepts a version range of it.
    // The version catalog pins it strictly, so every build resolves the same Selenium.
    testImplementation(libs.selenium.api)
    testImplementation(libs.selenium.support) // WebDriverWait, ExpectedConditions

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(libs.slf4j.simple)
}

tasks.test {
    useJUnitPlatform {
        // Run one priority of the test plan only: ./gradlew test -Ppriority=P1
        providers.gradleProperty("priority").orNull?.let { includeTags(it) }
    }

    // UI tests depend on the device, not only on the sources: never skip them as "up to date".
    outputs.upToDateWhen { false }

    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
    }
}
