package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver
import io.github.bartechlab.mda.data.Address

/** Checkout step 1: shipping address. */
class CheckoutAddressScreen(driver: AndroidDriver) : BaseScreen(driver) {
    private val toPaymentButton = description("Saves user info for checkout")

    init {
        visible(toPaymentButton)
    }

    fun enter(address: Address): CheckoutAddressScreen {
        type(id("fullNameET"), address.fullName)
        type(id("address1ET"), address.line1)
        type(id("cityET"), address.city)
        type(id("zipET"), address.zip)
        type(id("countryET"), address.country)
        return this
    }

    fun toPayment(): CheckoutPaymentScreen {
        tap(toPaymentButton)
        return CheckoutPaymentScreen(driver)
    }
}
