package io.github.soheilrezvani.marktplatz.core.ui.format

import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.model.Money
import java.util.Locale
import org.junit.Test

class MoneyFormatTest {

    @Test
    fun `formats US dollar for US locale`() {
        assertThat(Money(amountMinor = 999).format(Locale.US)).isEqualTo("$9.99")
    }

    @Test
    fun `formats with German separator for German locale`() {
        val formatted = Money(amountMinor = 123_456, currencyCode = "EUR").format(Locale.GERMAN)
        assertThat(formatted).contains("1.234,56")
        assertThat(formatted).contains("€")
    }

    @Test
    fun `zero is formatted with decimals`() {
        assertThat(Money(amountMinor = 0).format(Locale.US)).isEqualTo("$0.00")
    }
}
