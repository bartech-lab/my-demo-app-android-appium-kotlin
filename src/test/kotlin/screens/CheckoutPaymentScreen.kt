package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver
import io.github.bartechlab.mda.data.Card

/** Checkout step 2: payment method. */
class CheckoutPaymentScreen(driver: AndroidDriver) : BaseScreen(driver) {
    private val reviewOrderButton = description("Saves payment info and launches screen to review checkout data")

    init {
        visible(reviewOrderButton)
    }

    fun enter(card: Card): CheckoutPaymentScreen {
        type(id("nameET"), card.holder)
        type(id("cardNumberET"), card.number)
        type(id("expirationDateET"), card.expiry)
        type(id("securityCodeET"), card.securityCode)
        return this
    }

    fun reviewOrder(): ReviewOrderScreen {
        tap(reviewOrderButton)
        return ReviewOrderScreen(driver)
    }
}
