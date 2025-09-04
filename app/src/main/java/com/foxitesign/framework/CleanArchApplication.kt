package com.foxitesign.framework

import android.app.Application
import com.foxitesign.framework.di.dataSourceModule
import com.foxitesign.framework.di.repositoryModule
import com.foxitesign.framework.di.useCaseModule
import com.foxitesign.framework.di.viewModelModule
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.dsl.module
import xyz.database.SharedPreferenceManager
import xyz.network.retrofit.RetrofitBuilder
import xyz.network.retrofit.RetrofitBuilderEsign
import xyz.network.retrofit.RetrofitBuilderEsignSecond

class CleanArchApplication : Application() {
    private val preferenceManager: SharedPreferenceManager by inject()
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CleanArchApplication)
            modules(myModule, dataSourceModule, repositoryModule, useCaseModule, viewModelModule)
        }
    }

    private val myModule = module {

        single {
            RetrofitBuilder(get())
                .enableCache()
                .getApiService()
        }
        single {
            RetrofitBuilderEsign(get())
                .enableCacheEsign()
                .getApiEsignService()
        }
        single {
            RetrofitBuilderEsignSecond(get(), preferenceManager)
                .enableCacheEsignSecond()
                .getApiEsignServiceSecond()
        }
        single {
            SharedPreferenceManager(get())
        }
    }
}