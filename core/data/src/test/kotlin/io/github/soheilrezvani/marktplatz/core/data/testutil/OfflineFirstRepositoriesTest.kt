package io.github.soheilrezvani.marktplatz.core.data.testutil

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.MarktplatzDatabase
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.core.data.repository.OfflineFirstFavoritesRepository
import io.github.soheilrezvani.core.data.repository.OfflineFirstProductRepository
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertSame
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class OfflineFirstRepositoriesTest {

    private lateinit var db: MarktplatzDatabase
    private val api = FakeProductApi(allProducts = listOf(aProductDto(1), aProductDto(2)))
    private val time = FakeTimeProvider()

    @Before
    fun setUp() {
        db = inMemoryDatabase()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `cached product is observed live from the database`() = runTest {
        db.productDao().upsertAll(listOf(aProductDto(1).toEntity(position = 0, now = 0)))
        val repository = OfflineFirstProductRepository(api, db, time)

        repository.observeProduct(ProductId(1)).test {
            assertThat((awaitItem() as Outcome.Success).data.title).isEqualTo("Product 1")

            db.productDao().upsertAll(listOf(aProductDto(1).copy(title = "Renamed").toEntity(0, 0)))

            assertThat((awaitItem() as Outcome.Success).data.title).isEqualTo("Renamed")
        }
    }

    @Test
    fun `uncached product falls back to the network`() = runTest {
        val repository = OfflineFirstProductRepository(api, db, time)

        repository.observeProduct(ProductId(2)).test {
            assertThat((awaitItem() as Outcome.Success).data.id).isEqualTo(ProductId(2))
            awaitComplete()
        }
    }

    @Test
    fun `uncached product while offline returns a network error`() = runTest {
        api.failWith = IOException("offline")
        val repository = OfflineFirstProductRepository(api, db, time)

        repository.observeProduct(ProductId(2)).test {
            assertThat(awaitItem()).isEqualTo(Outcome.Failure(AppError.Network))
            awaitComplete()
        }
    }

    @Test
    fun `toggle adds and removes a favorite`() = runTest {
        val repository = OfflineFirstFavoritesRepository(db.favoriteDao(), time)

        repository.observeIsFavorite(ProductId(1)).test {
            assertThat(awaitItem()).isFalse()
            repository.toggle(ProductId(1))
            assertThat(awaitItem()).isTrue()
            repository.toggle(ProductId(1))
            assertThat(awaitItem()).isFalse()
        }


    }

}
