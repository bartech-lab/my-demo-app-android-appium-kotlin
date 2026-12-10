package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** Checkout step 3: summary of the order before it is placed. */
class ReviewOrderScreen(driver: AndroidDriver) : BaseScreen(driver) {
    private val placeOrderButton = description("Completes the process of checkout")

    init {
        visible(placeOrderButton)
    }

    fun itemTitles(): List<String> = textsOf(id("titleTV"))

    fun recipient(): String = textOf(id("fullNameTV"))

    /** Products plus delivery, for example "$ 35.98". */
    fun totalAmount(): String = textOf(id("totalAmountTV"))

    fun placeOrder(): OrderCompleteScreen {
        tap(placeOrderButton)
        return OrderCompleteScreen(driver)
    }
}
