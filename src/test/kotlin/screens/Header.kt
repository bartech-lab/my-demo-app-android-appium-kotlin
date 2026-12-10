package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/**
 * The toolbar shown on top of every screen: menu, sort and cart.
 * It is a part of a screen, not a screen: it has no element of its own to wait for, the owning screen does that.
 */
class Header(driver: AndroidDriver) : BaseScreen(driver) {
    private val menuButton = description("View menu")
    private val sortButton = description("Shows current sorting order and displays available sorting options")
    private val cartButton = description("View cart")
    private val cartBadge = id("cartTV")

    fun openMenu(): MenuDrawer {
        tap(menuButton)
        return MenuDrawer(driver)
    }

    fun openSortDialog(): SortDialog {
        tap(sortButton)
        return SortDialog(driver)
    }

    fun openCart(): CartScreen {
        tap(cartButton)
        return CartScreen(driver)
    }

    /** Number on the cart badge. The badge exists only when the cart is not empty, so this waits for it. */
    fun cartCount(): Int = textOf(cartBadge).toInt()

    /** True when the badge is gone, which is how the app shows an empty cart. Waits for it to disappear. */
    fun cartIsEmpty(): Boolean = isGone(cartBadge)
}
