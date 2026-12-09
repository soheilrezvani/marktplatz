package io.github.soheilrezvani.marktplatz.core.database.di

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import io.github.soheilrezvani.marktplatz.core.database.MarktplatzDatabase
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder<MarktplatzDatabase>(androidContext(), "marktplatz.db")
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    single { get<MarktplatzDatabase>().productDao() }
    single { get<MarktplatzDatabase>().remoteKeyDao() }
    single { get<MarktplatzDatabase>().favoriteDao() }
}
