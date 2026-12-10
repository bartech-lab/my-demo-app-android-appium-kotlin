package io.github.bartechlab.mda.support

import io.github.bartechlab.mda.config.Config
import org.junit.jupiter.api.extension.AfterTestExecutionCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler
import org.openqa.selenium.OutputType
import java.io.File

/**
 * Saves a screenshot, the page source and the device log of the session when a test fails.
 * The device log holds the stack trace when the app crashed.
 *
 * JUnit calls both hooks before any `@AfterEach`, so the Appium session is still open:
 * - [afterTestExecution] right after the test method,
 * - [handleBeforeEachMethodExecutionException] when the setup fails, for example because the app did not start.
 */
class FailureArtifacts :
    AfterTestExecutionCallback,
    LifecycleMethodExecutionExceptionHandler {
    override fun afterTestExecution(context: ExtensionContext) {
        if (context.executionException.isPresent) save(context)
    }

    override fun handleBeforeEachMethodExecutionException(context: ExtensionContext, throwable: Throwable) {
        save(context)
        throw throwable
    }

    private fun save(context: ExtensionContext) {
        val driver = (context.requiredTestInstance as? BaseTest)?.currentDriver() ?: return

        val name = "${context.requiredTestClass.simpleName}.${context.requiredTestMethod.name}"
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
        val dir = Config.failureDir.apply { mkdirs() }

        // A failure while collecting evidence must not hide the test's own failure.
        runCatching { File(dir, "$name.png").writeBytes(driver.getScreenshotAs(OutputType.BYTES)) }
            .onFailure { System.err.println("Could not save screenshot for $name: $it") }
        runCatching { File(dir, "$name.xml").writeText(driver.pageSource.orEmpty()) }
            .onFailure { System.err.println("Could not save page source for $name: $it") }
        runCatching {
            val deviceLog = driver.manage().logs().get("logcat")
            File(dir, "$name.logcat.txt").writeText(deviceLog.joinToString("\n") { it.message })
        }.onFailure { System.err.println("Could not save device log for $name: $it") }

        System.err.println("Failure artifacts: ${File(dir, name).absolutePath}.{png,xml,logcat.txt}")
    }
}
