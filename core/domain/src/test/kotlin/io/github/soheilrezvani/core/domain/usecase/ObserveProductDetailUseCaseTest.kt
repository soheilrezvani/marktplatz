package io.github.soheilrezvani.core.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.usecase.ObserveProductDetailUseCase
import io.github.soheilrezvani.marktplatz.core.domain.usecase.ProductDetail
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.testing.data.aProduct
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeFavoritesRepository
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeProductRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ObserveProductDetailUseCaseTest {

    private val products = FakeProductRepository()
    private val favorites = FakeFavoritesRepository()
    private val observerDetail = ObserveProductDetailUseCase(products, favorites)

    @Test
    fun `emits products with favorites state`() = runTest {
        val product = aProduct(id = 1)
        products.setProduct(product)

        observerDetail(product.id).test {
            assertThat(awaitItem()).isEqualTo(Outcome.Success(ProductDetail(product, isFavorite = false)))

            favorites.toggle(product.id)

            assertThat(awaitItem()).isEqualTo(Outcome.Success(ProductDetail(product, isFavorite = true)))
        }
    }

    @Test
    fun `passes repository errors through unchanged`() = runTest {
        products.setError(ProductId(1), AppError.Network)

        observerDetail(ProductId(1)).test {
            assertThat(awaitItem()).isEqualTo(Outcome.Failure(AppError.Network))
        }
    }
}
