package io.github.soheilrezvani.marktplatz.core.ui.format

import io.github.soheilrezvani.marktplatz.core.model.Money
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun Money.format(locale: Locale = Locale.getDefault()): String {
    val currency = Currency.getInstance(currencyCode)
    val formatter = NumberFormat.getCurrencyInstance(locale).apply { this.currency = currency }
    return formatter.format(BigDecimal.valueOf(amountMinor, currency.defaultFractionDigits))
}
