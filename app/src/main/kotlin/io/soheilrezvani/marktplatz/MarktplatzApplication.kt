package io.soheilrezvani.marktplatz

import android.app.Application
import io.github.soheilrezvani.core.data.di.dataModule
import io.github.soheilrezvani.marktplatz.BuildConfig
import io.github.soheilrezvani.marktplatz.core.database.di.databaseModule
import io.github.soheilrezvani.marktplatz.core.feature.di.productListModule
import io.github.soheilrezvani.marktplatz.core.network.di.networkModule
import io.github.soheilrezvani.marktplatz.feature.productdetail.di.productDetailModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MarktplatzApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@MarktplatzApplication)
            modules(
                networkModule(enableLogging = BuildConfig.DEBUG),
                databaseModule,
                dataModule,
                productListModule,
                productDetailModule
            )
        }
    }
}
