package io.github.soheilrezvani.marktplatz.core.data.testutil

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import io.github.soheilrezvani.MarktplatzDatabase
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.github.soheilrezvani.marktplatz.core.network.model.ProductDto
import io.github.soheilrezvani.marktplatz.core.network.model.ProductPageDto
import org.junit.runner.manipulation.Ordering

internal class FakeProductApi(private val allProducts: List<ProductDto>) : ProductApi {

    var failWith: Exception? = null
    val requestSkips = mutableListOf<Int>()

    override suspend fun getProducts(
        limit: Int,
        skip: Int
    ): ProductPageDto {
        failWith?.let { throw it }
        requestSkips += skip
        return ProductPageDto(allProducts.drop(skip).take(limit), total = allProducts.size, skip = skip, limit = limit)
    }

    override suspend fun getProduct(id: Int): ProductDto {
        failWith?.let { throw it }
        return allProducts.first { it.id == id }
    }

    override suspend fun searchProducts(
        query: String,
        limit: Int,
        skip: Int
    ): ProductPageDto {
        failWith?.let { throw it }
        val matches = allProducts.filter { it.title.contains(query, ignoreCase = true) }
        return ProductPageDto(matches.drop(skip).take(limit), total = matches.size, skip = skip, limit = limit)
    }
}

internal class FakeTimeProvider(var now: Long = 0) : TimeProvider {
    override fun nowMillis(): Long = now
}

internal fun aProductDto(id: Int) = ProductDto(
    id = id, title = "Product $id", description = "Description", category = "smartphones",
    price = 9.99, thumbnail = "https://example.com/\$id.jpg",
)

internal fun inMemoryDatabase(): MarktplatzDatabase {
    val context = ApplicationProvider.getApplicationContext<Context>()
    return Room.inMemoryDatabaseBuilder<MarktplatzDatabase>(context)
        .setDriver(AndroidSQLiteDriver())
        .build()

}

