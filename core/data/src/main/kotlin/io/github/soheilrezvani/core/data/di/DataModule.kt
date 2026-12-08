package io.github.soheilrezvani.core.data.di

import io.github.soheilrezvani.core.data.repository.OfflineFirstFavoritesRepository
import io.github.soheilrezvani.core.data.repository.OfflineFirstProductRepository
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single<TimeProvider> { TimeProvider { System.currentTimeMillis() } }
    singleOf(::OfflineFirstProductRepository) bind ProductRepository::class
    singleOf(::OfflineFirstFavoritesRepository) bind FavoritesRepository::class
}
