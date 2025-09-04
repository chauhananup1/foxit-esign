package xyz.network.retrofit

import android.content.Context
import okhttp3.Cache
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import org.koin.java.KoinJavaComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import xyz.database.SharedPreferenceManager
import xyz.network.adapter.NetworkResponseAdapterFactory

class RetrofitBuilderEsignSecond(val context: Context, preferenceManager: SharedPreferenceManager) {

    //    companion object {
    //private const val BASE_URL = "https://na1.foxitqa.esigngenieinfo.com/api/"

    private val BASE_URL = preferenceManager.getApiUrl() + "api/"
    private val cacheSize = (5 * 1024 * 1024).toLong()
//    }

    lateinit var okHttpClient: OkHttpClient

    private fun getRetrofitEsignSecond(): Retrofit {
        return if (::okHttpClient.isInitialized) {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addCallAdapterFactory(NetworkResponseAdapterFactory())
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        } else
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addCallAdapterFactory(NetworkResponseAdapterFactory())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
    }

    fun enableCache(cacheSize: Long): RetrofitBuilderEsignSecond {
        val myCache = Cache(context.cacheDir, cacheSize)
        createClient(myCache)
        return this
    }

    fun enableCacheEsignSecond(): RetrofitBuilderEsignSecond {
        val myCache = Cache(context.cacheDir, cacheSize)
        createClient(myCache)
        return this
    }


    private fun createClient(myCache: Cache) {

        okHttpClient = OkHttpClient.Builder()
            .cache(myCache)
            .addInterceptor { chain ->
                var request = chain.request()
                val preferenceManager: SharedPreferenceManager by KoinJavaComponent.inject(
                    SharedPreferenceManager::class.java)
                val host = (preferenceManager.getApiUrl() ?: "").toHttpUrlOrNull()?.host
                val newUrl = request.url.newBuilder().host(host ?: "").build()
                request =
                    if (isInternetAvailable(context))
                        request.newBuilder()
                            .addHeader(
                                "Cache-Control",
                                "public, max-age=${60}"
                            ).url(newUrl)
                            .build()
                    else
                        request.newBuilder()
                            .addHeader(
                                "Cache-Control",
                                "public, only-if-cached, max-stale=${60 * 60 * 24 * 7}"
                            ).url(newUrl)
                            .build()

                chain.proceed(request)
            }
            .build()
    }

    fun getApiEsignServiceSecond(): ApiServiceEsignSecond =
        getRetrofitEsignSecond().create(ApiServiceEsignSecond::class.java)

}