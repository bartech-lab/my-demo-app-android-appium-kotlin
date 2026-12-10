package io.github.bartechlab.mda.support

import io.appium.java_client.android.AndroidDriver
import io.github.bartechlab.mda.driver.DriverFactory
import io.github.bartechlab.mda.screens.CatalogScreen
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Every test gets its own Appium session, so it starts from a freshly started app with cleared data:
 * logged out, empty cart, default sort order. No test depends on another one.
 *
 * Tests never touch the driver; they work through [catalog] and the screens reached from it.
 */
@ExtendWith(FailureArtifacts::class)
abstract class BaseTest {
    private var driver: AndroidDriver? = null

    /** The screen the app opens on. */
    protected lateinit var catalog: CatalogScreen
        private set

    @BeforeEach
    fun startSession() {
        val session = DriverFactory.create()
        driver = session
        catalog = CatalogScreen(session)
    }

    @AfterEach
    fun endSession() {
        driver?.quit()
    }

    /** For [FailureArtifacts]: the open session, or null when it never started. */
    internal fun currentDriver(): AndroidDriver? = driver
}
