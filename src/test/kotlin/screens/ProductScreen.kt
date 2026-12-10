package io.github.bartechlab.mda.screens

import io.appium.java_client.android.AndroidDriver

/** Details of one product. */
class ProductScreen(driver: AndroidDriver) : BaseScreen(driver) {
    val header = Header(driver)

    private val addToCartButton = description("Tap to add product to cart")
    private val increaseQuantityButton = description("Increase item quantity")
    private val titleLabel = id("productTV")
    private val priceLabel = id("priceTV")
    private val quantityLabel = id("noTV")

    init {
        visible(addToCartButton)
    }

    fun title(): String = textOf(titleLabel)

    /** For example "$ 29.99". */
    fun price(): String = textOf(priceLabel)

    fun quantity(): Int = textOf(quantityLabel).toInt()

    fun increaseQuantity(): ProductScreen {
        tap(increaseQuantityButton)
        return this
    }

    fun addToCart(): ProductScreen {
        tap(addToCartButton)
        return this
    }
}
