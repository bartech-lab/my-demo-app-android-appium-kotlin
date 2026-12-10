package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** The cart without products. Creating it waits for the "No Items" message. */
class EmptyCartScreen(driver: AndroidDriver) : BaseScreen(driver) {
    init {
        visible(id("noItemTitleTV"))
    }
}
