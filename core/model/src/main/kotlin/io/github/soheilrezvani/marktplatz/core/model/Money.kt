package io.github.soheilrezvani.marktplatz.core.model

import kotlin.math.roundToLong
/*
Money has no format() function on purpose.
How a price is displayed ("9,99 €" vs "$9.99") depends on the user's locale, so formatting belongs in the UI layer
 */
data class Money(val amountMinor: Long, val currencyCode: String = DEFAULT_CURRENCY) {

    init {
        require(amountMinor >= 0) { "Amount must not be negative:$amountMinor" }
        require(currencyCode.length == CURRENCY_CODE_LENGTH) { "Invalid ISO 4217 currency code: $currencyCode" }
    }

    fun discountBy(discount: Discount): Money = if (discount == Discount.NONE) {
        this
    } else {
        copy(amountMinor = (amountMinor * (100.0 - discount.percent) / 100.0).roundToLong())
    }

    companion object {
        const val DEFAULT_CURRENCY = "USD"
        private const val CURRENCY_CODE_LENGTH = 3
        private const val MINOR_UNITS_PER_MAJOR = 100

        // Converts an API value like 9.99 into minor units (999). Assumes 2 decimal places.
        fun ofMajor(amount: Double, currencyCode: String = DEFAULT_CURRENCY): Money =
            Money(amountMinor = (amount * MINOR_UNITS_PER_MAJOR).roundToLong(), currencyCode = currencyCode)
    }
}

@JvmInline
value class Discount(val percent: Double) {
    init {
        require(percent in MIN_PERCENT..MAX_PERCENT) { "Discount must be between 0 to 100: $percent" }
    }
    companion object {
        const val MIN_PERCENT = 0.0
        const val MAX_PERCENT = 100.0
        val NONE = Discount(0.0)
    }
}
