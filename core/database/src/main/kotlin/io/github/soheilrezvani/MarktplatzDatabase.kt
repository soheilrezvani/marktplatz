package io.github.soheilrezvani

import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import io.github.soheilrezvani.dao.FavoriteDao
import io.github.soheilrezvani.dao.ProductDao
import io.github.soheilrezvani.dao.RemoteKeyDao
import io.github.soheilrezvani.entity.FavoritesEntity
import io.github.soheilrezvani.entity.ProductEntity
import io.github.soheilrezvani.entity.RemoteKeyEntity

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
