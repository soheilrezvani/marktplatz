package io.github.soheilrezvani.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.domain.usecase.SearchProductsUseCase
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeProductRepository
import org.junit.Test

class SearchProductsUseCaseTest {

    private val products = FakeProductRepository()
    private val search = SearchProductsUseCase(products)

    @Test
    fun `query shorter than minimum falls back to all products`() {
        search(" a ")

        assertThat(products.lastSearchedQuery).isNull()
        assertThat(products.pagedProductsCalls).isEqualTo(1)
    }

    @Test
    fun `query is trimmed before searching`() {
        search("   phone   ")

        assertThat(products.lastSearchedQuery).isEqualTo("phone")
    }
}
