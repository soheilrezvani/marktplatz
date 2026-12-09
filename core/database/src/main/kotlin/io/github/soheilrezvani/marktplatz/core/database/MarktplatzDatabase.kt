package io.github.soheilrezvani.marktplatz.core.database

import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import io.github.soheilrezvani.marktplatz.core.database.dao.FavoriteDao
import io.github.soheilrezvani.marktplatz.core.database.dao.ProductDao
import io.github.soheilrezvani.marktplatz.core.database.dao.RemoteKeyDao
import io.github.soheilrezvani.marktplatz.core.database.entity.FavoritesEntity
import io.github.soheilrezvani.marktplatz.core.database.entity.ProductEntity
import io.github.soheilrezvani.marktplatz.core.database.entity.RemoteKeyEntity

@Database(
    entities = [ProductEntity::class, RemoteKeyEntity::class, FavoritesEntity::class],
    version = 1,
    exportSchema = true
)
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
abstract class MarktplatzDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun remoteKeyDao(): RemoteKeyDao
    abstract fun favoriteDao(): FavoriteDao
}
