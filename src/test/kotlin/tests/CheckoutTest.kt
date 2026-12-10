package io.github.bartechlab.mda.tests

import io.github.bartechlab.mda.data.CheckoutData
import io.github.bartechlab.mda.data.Products
import io.github.bartechlab.mda.data.Users
import io.github.bartechlab.mda.data.asLabel
import io.github.bartechlab.mda.support.BaseTest
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("P1")
class CheckoutTest : BaseTest() {

    @Test
    fun `O1 guest buys a product and gets the order confirmation`() {
        val backpack = Products.backpack

        val product = catalog.openFirstProduct().addToCart()
        assertEquals(1, product.header.cartCount())

        val review = product.header.openCart()
            .proceedToCheckoutAsGuest()
            .loginToCheckout(Users.standard)
            .enter(CheckoutData.address)
            .toPayment()
            .enter(CheckoutData.card)
            .reviewOrder()

        assertAll(
            { assertEquals(listOf(backpack.title), review.itemTitles()) },
            { assertEquals(CheckoutData.address.fullName, review.recipient()) },
            { assertEquals((backpack.price + CheckoutData.deliveryFee).asLabel(), review.totalAmount()) },
        )

        val confirmation = review.placeOrder()
        assertEquals("Checkout Complete", confirmation.heading())

        // A placed order empties the cart; the app shows that by removing the badge from the cart icon.
        assertTrue(confirmation.continueShopping().header.cartIsEmpty(), "The cart badge is still shown")
    }
}
