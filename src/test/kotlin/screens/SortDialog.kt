package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** The sort options the tests pick. Name ascending is the app's default, so no test has to pick it. */
enum class SortOrder(val optionDescription: String) {
    NAME_DESCENDING("Descending order by name"),
    PRICE_ASCENDING("Ascending order by price"),
    PRICE_DESCENDING("Descending order by price"),
}

/** The sort dialog of the catalog. */
class SortDialog(driver: AndroidDriver) : BaseScreen(driver) {
    private val title = id("sortTV")

    init {
        visible(title)
    }

    /** Picks an option and waits for the dialog to close itself. */
    fun choose(order: SortOrder): CatalogScreen {
        tap(description(order.optionDescription))
        waitUntilGone(title)
        return CatalogScreen(driver)
    }
}
