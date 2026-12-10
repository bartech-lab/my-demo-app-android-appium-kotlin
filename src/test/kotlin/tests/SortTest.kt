package io.github.bartechlab.mda.tests

import io.github.bartechlab.mda.data.Products
import io.github.bartechlab.mda.data.toAmount
import io.github.bartechlab.mda.screens.CatalogScreen
import io.github.bartechlab.mda.screens.SortOrder
import io.github.bartechlab.mda.support.BaseTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.math.BigDecimal

/**
 * The catalog has 24 products and only the first rows fit on the screen. Each test compares those rows
 * with the start of the expected order, built from the known product data in [Products].
 *
 * Known limit: six products share the highest price, so the price-descending test sees one price only.
 * It proves that the most expensive products come first, not the order of the whole list.
 */
@Tag("P2")
class SortTest : BaseTest() {
    private val titlesAscending = Products.all.map { it.title }.sorted()
    private val pricesAscending = Products.all.map { it.price }.sorted()

    @Test
    fun `C1 catalog opens sorted by name from A to Z`() {
        assertTitlesStartWith(titlesAscending, catalog)
    }

    @Test
    fun `C2 sorting by name descending lists titles from Z to A`() {
        assertTitlesStartWith(titlesAscending.reversed(), catalog.sortBy(SortOrder.NAME_DESCENDING))
    }

    @Test
    fun `C3 sorting by price ascending lists the cheapest products first`() {
        assertPricesStartWith(pricesAscending, catalog.sortBy(SortOrder.PRICE_ASCENDING))
    }

    @Test
    fun `C4 sorting by price descending lists the most expensive products first`() {
        assertPricesStartWith(pricesAscending.reversed(), catalog.sortBy(SortOrder.PRICE_DESCENDING))
    }

    private fun assertTitlesStartWith(expectedOrder: List<String>, catalog: CatalogScreen) {
        val visible = catalog.visibleTitles()
        assertEnoughRows(visible)
        assertEquals(expectedOrder.take(visible.size), visible)
    }

    // Many products share a price, so their titles may come in any order; only the prices are compared.
    private fun assertPricesStartWith(expectedOrder: List<BigDecimal>, catalog: CatalogScreen) {
        val visible = catalog.visiblePrices().map { it.toAmount() }
        assertEnoughRows(visible)
        assertEquals(expectedOrder.take(visible.size), visible)
    }

    /** Guards against a comparison that passes only because almost nothing was read from the screen. */
    private fun assertEnoughRows(visible: List<*>) =
        assertTrue(visible.size >= 4, "Expected at least two rows of products on screen, got $visible")
}
