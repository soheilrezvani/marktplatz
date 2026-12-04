package io.github.soheilrezvani.marktplatz.core.model

import kotlin.math.roundToLong
/*
Money has no format() function on purpose.
How a price is displayed ("9,99 €" vs "$9.99") depends on the user's locale, so formatting belongs in the UI layer
 */
data class Money(val amountMinor: Long, val currencyCode: String = DEFAULT_CURRENCY) {

    init {
        require(amountMinor >= 0) { "Amount must not be negative:$amountMinor" }
        require(currencyCode.length == 3) { "Invalid ISO 4217 currency code: $currencyCode" }
    }

    fun discountBy(discount: Discount): Money = if (discount == Discount.NONE) {
        this
    } else {
        copy(amountMinor = (amountMinor * (100.0 - discount.percent) / 100.0).roundToLong())
    }

    companion object {
        const val DEFAULT_CURRENCY = "USD"

        // Converts an API value like 9.99 into minor units (999). Assumes 2 decimal places.
        fun ofMajor(amount: Double, currencyCode: String = DEFAULT_CURRENCY): Money =
            Money(amountMinor = (amount * 100).roundToLong(), currencyCode = currencyCode)
    }
}

@JvmInline
value class Discount(val percent: Double) {
    init {
        require(percent in 0.0..100.0) { "Discount must be between 0 to 100: $percent" }
    }
    companion object {
        val NONE = Discount(0.0)
    }
}
