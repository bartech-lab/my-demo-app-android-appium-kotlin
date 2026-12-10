package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver
import io.github.bartechlab.mda.data.User

/** The login form. It is reached from the menu, or from the cart when a guest starts the checkout. */
class LoginScreen(driver: AndroidDriver) : BaseScreen(driver) {
    // The input fields and error labels have no content description, so they are found by resource id.
    private val usernameField = id("nameET")
    private val passwordField = id("passwordET")
    private val loginButton = description("Tap to login with given credentials")
    private val usernameErrorLabel = id("nameErrorTV")
    private val passwordErrorLabel = id("passwordErrorTV")

    init {
        visible(loginButton)
    }

    /** Logs in from the menu; the app then returns to the catalog. */
    fun loginAs(user: User): CatalogScreen {
        submit(user.username, user.password)
        return CatalogScreen(driver)
    }

    /** Logs in after the cart sent a guest here; the app then continues with the checkout. */
    fun loginToCheckout(user: User): CheckoutAddressScreen {
        submit(user.username, user.password)
        return CheckoutAddressScreen(driver)
    }

    /** Submits credentials that the app is expected to reject, and stays on this screen. */
    fun loginExpectingError(username: String, password: String): LoginScreen {
        submit(username, password)
        return this
    }

    fun usernameError(): String = textOf(usernameErrorLabel)

    fun passwordError(): String = textOf(passwordErrorLabel)

    private fun submit(username: String, password: String) {
        type(usernameField, username)
        type(passwordField, password)
        tap(loginButton)
    }
}
