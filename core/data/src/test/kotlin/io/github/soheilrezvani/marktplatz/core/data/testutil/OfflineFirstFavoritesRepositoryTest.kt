package io.github.soheilrezvani.marktplatz.core.data.testutil

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.core.data.repository.OfflineFirstFavoritesRepository
import io.github.soheilrezvani.marktplatz.core.database.MarktplatzDatabase
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OfflineFirstFavoritesRepositoryTest {

    private lateinit var db: MarktplatzDatabase
    private lateinit var repository: OfflineFirstFavoritesRepository
    private val api = FakeFavoritesApi()

    @Before
    fun setUp() {
        db = inMemoryDatabase()
        repository = OfflineFirstFavoritesRepository(db.favoriteDao(), api, FakeTimeProvider())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `favorite is stored locally before the server is called`() = runTest {
        var storedDuringCall: Boolean? = null
        api.onCall = { storedDuringCall = db.favoriteDao().isFavorite(1) }

        repository.toggle(ProductId(1))

        assertThat(storedDuringCall).isTrue()
    }

    @Test
    fun `server failure rolls back and reports the error`() = runTest {
        api.failWith = IOException("offline")

        val result = repository.toggle(ProductId(1))

        assertThat(result).isEqualTo(Outcome.Failure(AppError.Network))
        assertThat(db.favoriteDao().isFavorite(1)).isFalse()
    }

    @Test
    fun `successful toggle keeps the favorite`() = runTest {
        val result = repository.toggle(ProductId(1))

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(db.favoriteDao().isFavorite(1)).isTrue()
    }

    @Test
    fun `two quick toggles run one after another`() = runTest {
        val first = async { repository.toggle(ProductId(1)) }
        val second = async { repository.toggle(ProductId(1)) }
        awaitAll(first, second)

        assertThat(api.calls).containsExactly(1 to true, 1 to false).inOrder()
        assertThat(db.favoriteDao().isFavorite(1)).isFalse()
    }

    @Test
    fun `toggle adds and removes a favorite`() = runTest {
        repository.observeIsFavorite(ProductId(1)).test {
            assertThat(awaitItem()).isFalse()
            repository.toggle(ProductId(1))
            assertThat(awaitItem()).isTrue()
            repository.toggle(ProductId(1))
            assertThat(awaitItem()).isFalse()
        }
    }
}
