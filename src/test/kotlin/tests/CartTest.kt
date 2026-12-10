package io.github.bartechlab.mda.tests

import io.github.bartechlab.mda.data.Products
import io.github.bartechlab.mda.data.asLabel
import io.github.bartechlab.mda.support.BaseTest
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class CartTest : BaseTest() {
    private val backpack = Products.backpack

    @Test
    @Tag("P1")
    fun `K1 product added from its details shows up in the cart`() {
        val product = catalog.openFirstProduct()
        assertAll(
            { assertEquals(backpack.title, product.title()) },
            { assertEquals(backpack.priceLabel, product.price()) },
        )

        product.addToCart()
        assertEquals(1, product.header.cartCount())

        val cart = product.header.openCart()
        assertAll(
            { assertEquals(listOf(backpack.title), cart.itemTitles()) },
            { assertEquals("1 Items", cart.itemCount()) },
            { assertEquals(backpack.priceLabel, cart.totalPrice()) },
        )
    }

    @Test
    @Tag("P1")
    fun `K2 quantity chosen on the product page multiplies the cart total`() {
        val product = catalog.openFirstProduct().increaseQuantity()
        assertEquals(2, product.quantity())

        product.addToCart()
        assertEquals(2, product.header.cartCount())

        val cart = product.header.openCart()
        assertAll(
            { assertEquals("2 Items", cart.itemCount()) },
            { assertEquals((backpack.price * BigDecimal(2)).asLabel(), cart.totalPrice()) },
        )
    }

    @Test
    @Tag("P2")
    @Disabled("Defect D3 in the README: removing an item freezes the app for about 5 seconds. Enable when it is fixed.")
    fun `K3 removing the last item shows the empty cart within two seconds`() {
        val cart = catalog.openFirstProduct().addToCart().header.openCart()

        // removeLastItem returns once the empty cart is on screen, so this measures what the user waits for.
        val waited = measureTime { cart.removeLastItem() }

        // No requirement exists for this app; 2 seconds is my proposed limit. A normal screen change takes under 1.
        assertTrue(waited < 2.seconds, "The empty cart appeared after $waited")
    }
}
