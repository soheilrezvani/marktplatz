package io.github.soheilrezvani.marktplatz.core.data.testutil

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.core.data.error.toAppError
import io.github.soheilrezvani.core.data.paging.ProductRemoteMediator
import io.github.soheilrezvani.marktplatz.core.database.MarktplatzDatabase
import io.github.soheilrezvani.marktplatz.core.database.entity.ProductEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalPagingApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProductRemoteMediatorTest {

    private lateinit var db: MarktplatzDatabase
    private val api = FakeProductApi(allProducts = (1..25).map(::aProductDto))
    private val time = FakeTimeProvider(now = 1_00_000)
    private lateinit var mediator: ProductRemoteMediator

    private val state = PagingState<Int, ProductEntity>(
        pages = emptyList(),
        anchorPosition = null,
        config = PagingConfig(pageSize = 10),
        leadingPlaceholderCount = 0
    )

    @Before
    fun setUp() {
        db = inMemoryDatabase()
        mediator = ProductRemoteMediator(api, db, time)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `refresh store the first page and the next key`() = runTest {
        val result = mediator.load(LoadType.REFRESH, state)

        assertThat((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached).isFalse()
        assertThat(db.remoteKeyDao().get(ProductRemoteMediator.LABEL)?.nextSkip).isEqualTo(10)
        assertThat(db.productDao().getById(10)).isNotNull()
    }

    @Test
    fun `append continues from the stored key`() = runTest {
        mediator.load(LoadType.REFRESH, state)
        mediator.load(LoadType.APPEND, state)

        assertThat(api.requestSkips).containsExactly(0, 10).inOrder()
    }

    @Test
    fun `last partial page reports the end`() = runTest {
        mediator.load(LoadType.REFRESH, state)
        mediator.load(LoadType.APPEND, state)
        val result = mediator.load(LoadType.APPEND, state)

        assertThat((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached).isTrue()
        assertThat(db.remoteKeyDao().get(ProductRemoteMediator.LABEL)?.nextSkip).isNull()
    }

    @Test
    fun `network error returns a typed error and keeps the cached list`() = runTest {
        mediator.load(LoadType.REFRESH, state)
        api.failWith = IOException("offline")

        val result = mediator.load(LoadType.REFRESH, state)

        val error = (result as RemoteMediator.MediatorResult.Error).throwable

        assertThat(error.toAppError()).isEqualTo(AppError.Network)
        assertThat(db.productDao().getById(1)).isNotNull() // nothing was deleted
    }

    @Test
    fun `fresh cache skips the initial refresh, stale cache does not`() = runTest {
        assertThat(mediator.initialize()).isEqualTo(RemoteMediator.InitializeAction.LAUNCH_INITIAL_REFRESH)

        mediator.load(LoadType.REFRESH, state)
        assertThat(mediator.initialize()).isEqualTo(RemoteMediator.InitializeAction.SKIP_INITIAL_REFRESH)

        time.now += 2 * 60 * 60 * 1000L // two hours later
        assertThat(mediator.initialize()).isEqualTo(RemoteMediator.InitializeAction.LAUNCH_INITIAL_REFRESH)
    }
}
