package io.github.bartechlab.mda.data

import java.math.BigDecimal

data class User(val username: String, val password: String)

/** The accounts the app lists on its login screen. */
object Users {
    val standard = User("bod@example.com", "10203040")
    val lockedOut = User("alice@example.com", "10203040")
}

data class Product(val title: String, val price: BigDecimal) {
    /** The price as the app prints it, for example "$ 29.99". */
    val priceLabel: String get() = price.asLabel()
}

/** Formats an amount the way the app does: "$ 35.98". */
fun BigDecimal.asLabel(): String = "$ ${toPlainString()}"

/** Reads an amount printed by the app: "$ 35.98" becomes 35.98. */
fun String.toAmount(): BigDecimal = removePrefix("$").trim().toBigDecimal()

/**
 * The catalog the app ships with: six products, four of them also in colour variants at the same price.
 * It is the expected data for the sorting tests, so the expected order never comes from the app itself.
 */
object Products {
    val backpack = Product("Sauce Labs Backpack", BigDecimal("29.99"))
    private val bikeLight = Product("Sauce Labs Bike Light", BigDecimal("9.99"))
    private val boltTShirt = Product("Sauce Labs Bolt T-Shirt", BigDecimal("15.99"))
    private val fleeceJacket = Product("Sauce Labs Fleece Jacket", BigDecimal("49.99"))
    private val onesie = Product("Sauce Labs Onesie", BigDecimal("7.99"))
    private val allTheThingsTShirt = Product("Test.allTheThings() T-Shirt", BigDecimal("15.99"))

    val all: List<Product> = listOf(backpack, bikeLight, boltTShirt, fleeceJacket, onesie, allTheThingsTShirt) +
        backpack.inColours("green", "orange", "red", "violet", "yellow") +
        boltTShirt.inColours("blue", "green", "red", "yellow") +
        fleeceJacket.inColours("blue", "brown", "green", "pink", "red") +
        allTheThingsTShirt.inColours("turquoise", "pink", "purple", "yellow")

    private fun Product.inColours(vararg colours: String) = colours.map { copy(title = "$title ($it)") }
}

/** Only the fields the app marks as mandatory. */
data class Address(val fullName: String, val line1: String, val city: String, val zip: String, val country: String)

data class Card(val holder: String, val number: String, val expiry: String, val securityCode: String)

object CheckoutData {
    val address = Address("Rebecca Winter", "Mandorley 112", "Truro", "89750", "United Kingdom")
    val card = Card("Rebecca Winter", "3258125675687891", "03/30", "123")
    val deliveryFee = BigDecimal("5.99")
}
