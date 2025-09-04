package com.foxitesign.downloadapi

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import org.koin.java.KoinJavaComponent.inject
import xyz.database.SharedPreferenceManager

class ApiIntercepter : Interceptor {
    private val preferenceManager: SharedPreferenceManager by inject(SharedPreferenceManager::class.java)
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        val host = (preferenceManager.getApiUrl() ?: "").toHttpUrlOrNull()?.host
        val newUrl = request.url.newBuilder().host(host ?: "").build()

        request = request.newBuilder().url(newUrl).build()
        return chain.proceed(request)
    }
}