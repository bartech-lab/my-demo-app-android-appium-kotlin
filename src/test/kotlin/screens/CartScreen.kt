package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** The cart with at least one product in it. */
class CartScreen(driver: AndroidDriver) : BaseScreen(driver) {
    private val checkoutButton = description("Confirms products for checkout")
    private val removeItemButton = description("Removes product from cart")
    private val itemTitleLabels = id("titleTV")
    private val itemCountLabel = id("itemsTV")
    private val totalPriceLabel = id("totalPriceTV")

    init {
        visible(checkoutButton)
    }

    fun itemTitles(): List<String> = textsOf(itemTitleLabels)

    /** For example "1 Items". */
    fun itemCount(): String = textOf(itemCountLabel)

    /** For example "$ 29.99". */
    fun totalPrice(): String = textOf(totalPriceLabel)

    /** Removes the only item; the app then shows the empty cart. */
    fun removeLastItem(): EmptyCartScreen {
        tap(removeItemButton)
        return EmptyCartScreen(driver)
    }

    /** A guest has to log in before the checkout starts. */
    fun proceedToCheckoutAsGuest(): LoginScreen {
        tap(checkoutButton)
        return LoginScreen(driver)
    }
}
