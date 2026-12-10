package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** Confirmation shown after the order is placed. */
class OrderCompleteScreen(driver: AndroidDriver) : BaseScreen(driver) {
    private val continueShoppingButton = description("Tap to open catalog")

    init {
        visible(continueShoppingButton)
    }

    fun heading(): String = textOf(id("completeTV"))

    fun continueShopping(): CatalogScreen {
        tap(continueShoppingButton)
        return CatalogScreen(driver)
    }
}
