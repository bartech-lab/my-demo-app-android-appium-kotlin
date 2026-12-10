package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** The side menu. */
class MenuDrawer(driver: AndroidDriver) : BaseScreen(driver) {
    private val logInItem = description("Login Menu Item")
    private val logOutItem = description("Logout Menu Item")

    init {
        visible(description("Recycler view for menu"))
    }

    fun openLogin(): LoginScreen {
        tap(logInItem)
        return LoginScreen(driver)
    }

    /** Text of the last menu entry when a user is logged in. Waits for it, so it fails for a guest. */
    fun logOutItemText(): String = textOf(logOutItem)
}
