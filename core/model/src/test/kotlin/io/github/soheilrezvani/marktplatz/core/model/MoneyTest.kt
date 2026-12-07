package io.github.soheilrezvani.marktplatz.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MoneyTest {

    @Test
    fun `ofMajor converts to minor units without floating point drift`() {
        assertThat(Money.ofMajor(9.99).amountMinor).isEqualTo(999)
        assertThat(Money.ofMajor(0.1 + 0.2).amountMinor).isEqualTo(30)
    }

    @Test
    fun `discount round to the nearest cent`() {
        val price = Money(amountMinor = 999)
        assertThat(price.discountBy(Discount(10.0)).amountMinor).isEqualTo(899) // 899.1 -> 899
        assertThat(price.discountBy(Discount(15.0)).amountMinor).isEqualTo(849) // 849.15 -> 849
    }

    @Test
    fun `no discount returns the same amount`() {
        val price = Money(amountMinor = 1_250)
        assertThat(price.discountBy(Discount.NONE)).isEqualTo(price)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative amount is rejected`() {
        Money(amountMinor = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rating about 5 is rejected`() {
        Rating(5.1)
    }
}
