package io.github.soheilrezvani.core.database.dao

import androidx.paging.PagingSource
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.database.MarktplatzDatabase
import io.github.soheilrezvani.marktplatz.core.database.dao.FavoriteDao
import io.github.soheilrezvani.marktplatz.core.database.dao.ProductDao
import io.github.soheilrezvani.marktplatz.core.database.entity.FavoritesEntity
import io.github.soheilrezvani.marktplatz.core.database.entity.ProductEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProductDaoTest {

    private lateinit var db: MarktplatzDatabase
    private lateinit var productDao: ProductDao
    private lateinit var favoriteDao: FavoriteDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), MarktplatzDatabase::class.java)
            .setDriver(AndroidSQLiteDriver())
            .build()

        productDao = db.productDao()
        favoriteDao = db.favoriteDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `observeById emits when the product is inserted`() = runTest {
        productDao.observeById(1).test {
            assertThat(awaitItem()).isNull()

            productDao.upsertAll(listOf(aProductEntity(id = 1)))

            assertThat(awaitItem()?.id).isEqualTo(1)
        }
    }

    @Test
    fun `paging source returns products ordered by position`() = runTest {
        productDao.upsertAll(
            listOf(
                aProductEntity(id = 7, position = 2),
                aProductEntity(id = 3, position = 0),
                aProductEntity(id = 5, position = 1)
            )
        )
        val result = productDao.pagingSource().load(
            PagingSource.LoadParams.Refresh(key = null, loadSize = 10, placeholdersEnabled = false)
        )

        val ids = (result as PagingSource.LoadResult.Page).data.map { it.id }
        assertThat(ids).containsExactly(3, 5, 7).inOrder()
    }

    @Test
    fun `clearing products keeps favorites`() = runTest {
        productDao.upsertAll(listOf(aProductEntity(id = 1)))
        favoriteDao.add(FavoritesEntity(productId = 1, addedAt = 0))

        productDao.clearAll()

        assertThat(favoriteDao.isFavorite(1)).isTrue()
    }
}

private fun aProductEntity(id: Int, position: Int = id) = ProductEntity(
    id = id,
    title = "Product $id",
    description = "Description",
    category = "smartphones",
    brand = null,
    priceMinor = 1_999,
    currencyCode = "USD",
    discountPercent = 0.0,
    rating = 4.5,
    availability = "IN_STOCK",
    thumbnailUrl = "https://example.com/$id.jpg",
    imageUrls = "https://example.com/$id.jpg",
    position = position,
    lastUpdated = 0
)
