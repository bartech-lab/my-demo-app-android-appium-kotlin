package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** The product catalog: the first screen of the app. */
class CatalogScreen(driver: AndroidDriver) : BaseScreen(driver) {
    val header = Header(driver)

    // Every tile carries the same content descriptions, so these locators match one element per tile.
    private val productImages = description("Product Image")
    private val productTitles = description("Product Title")
    private val productPrices = description("Product Price")

    init {
        visible(description("Displays all products of catalog"))
    }

    /** Titles of the products currently on screen, row by row, left to right. */
    fun visibleTitles(): List<String> = textsOf(productTitles)

    /** Prices of the products currently on screen, for example "$ 29.99". */
    fun visiblePrices(): List<String> = textsOf(productPrices)

    /**
     * Switches to another sort order and waits until the tiles on screen have changed.
     * Closing the dialog does not prove that the list was redrawn, and reading it too early returns the old order.
     * [order] has to differ from the order currently shown; otherwise nothing changes and the wait times out.
     */
    fun sortBy(order: SortOrder): CatalogScreen {
        val titlesBefore = visibleTitles()
        val sorted = header.openSortDialog().choose(order)
        waitUntil("The catalog did not change after sorting by $order") { sorted.visibleTitles() != titlesBefore }
        return sorted
    }

    /**
     * Opens the first product of the catalog by tapping its image; nothing else on a tile reacts to a tap.
     * Only the first tile is offered on purpose: the second tile and the seventh onwards crash the app
     * (defect D2 in the README).
     */
    fun openFirstProduct(): ProductScreen {
        allOf(productImages).first().click()
        return ProductScreen(driver)
    }
}
