package io.github.soheilrezvani.marktplatz.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import io.github.soheilrezvani.marktplatz.core.database.entity.FavoritesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT productId FROM favorites")
    fun observeIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :id)")
    fun observeIsFavorite(id: Int): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :id)")
    suspend fun isFavorite(id: Int): Boolean

    @Upsert
    suspend fun add(favorite: FavoritesEntity)

    @Query("DELETE FROM favorites WHERE productId = :id")
    suspend fun remove(id: Int)
}
