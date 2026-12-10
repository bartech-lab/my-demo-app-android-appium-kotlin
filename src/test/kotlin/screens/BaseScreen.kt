package io.github.bartechlab.mda.screens

import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.github.bartechlab.mda.config.Config
import org.openqa.selenium.By
import org.openqa.selenium.StaleElementReferenceException
import org.openqa.selenium.TimeoutException
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable
import org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated
import org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated
import org.openqa.selenium.support.ui.WebDriverWait

/**
 * Shared building blocks for screen objects: locator factories and explicit waits.
 * Screens reach the driver only through these helpers, so every interaction waits for its element first.
 */
abstract class BaseScreen(protected val driver: AndroidDriver) {
    // A new wait for every call: `withMessage` and `ignoring` change the wait object they are called on.
    private fun newWait() = WebDriverWait(driver, Config.waitTimeout)

    /** Locator by accessibility id (Android `content-desc`). First choice: it is what a screen reader announces. */
    protected fun description(text: String): By = AppiumBy.accessibilityId(text)

    /** Locator by resource id. Used where the app sets no content description, or the same one on many views. */
    protected fun id(name: String): By = AppiumBy.id("${Config.APP_PACKAGE}:id/$name")

    protected fun visible(locator: By): WebElement = newWait().until(visibilityOfElementLocated(locator))

    protected fun tap(locator: By) = newWait().until(elementToBeClickable(locator)).click()

    protected fun type(locator: By, text: String) {
        val field = visible(locator)
        field.clear()
        if (text.isNotEmpty()) field.sendKeys(text)
    }

    protected fun textOf(locator: By): String = visible(locator).text

    /** All elements on screen for a locator that matches many, in screen order. Waits for the first one. */
    protected fun allOf(locator: By): List<WebElement> {
        visible(locator)
        return driver.findElements(locator)
    }

    /**
     * Texts of all elements on screen for a locator that matches many, in screen order.
     * A list that is redrawn while it is read makes its elements stale; the read is then repeated.
     */
    protected fun textsOf(locator: By): List<String> = newWait()
        .ignoring(StaleElementReferenceException::class.java)
        .until { allOf(locator).map { it.text } }

    /** Waits until [condition] holds; fails with a timeout that carries [message]. */
    protected fun waitUntil(message: String, condition: () -> Boolean) {
        newWait().withMessage(message).until { condition() }
    }

    /** Waits until no element for the locator is on screen; fails with a timeout when it stays. */
    protected fun waitUntilGone(locator: By) {
        newWait().withMessage("$locator is still on screen").until(invisibilityOfElementLocated(locator))
    }

    /** Like [waitUntilGone], but answers false instead of failing. For checks that a test asserts on. */
    protected fun isGone(locator: By): Boolean = try {
        waitUntilGone(locator)
        true
    } catch (_: TimeoutException) {
        false
    }
}
