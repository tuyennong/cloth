package com.aifashionstylist.core.network

import com.aifashionstylist.BuildConfig
import com.aifashionstylist.core.datastore.SessionStore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object ApiClient {

    fun create(sessionStore: SessionStore): FashionApi {
        val json = ApiExecutor().json
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val token = sessionStore.cachedToken
                val base = ApiConfig.baseUrl.toHttpUrlOrNull()
                val targetUrl = if (base != null) {
                    val basePath = base.encodedPath.trimEnd('/')
                    val originalPath = original.url.encodedPath
                    val path = when {
                        basePath.isEmpty() -> originalPath
                        originalPath == basePath || originalPath.startsWith("$basePath/") -> originalPath
                        else -> basePath + originalPath
                    }
                    original.url.newBuilder()
                        .scheme(base.scheme)
                        .host(base.host)
                        .port(base.port)
                        .encodedPath(path)
                        .build()
                } else {
                    original.url
                }
                val request = original.newBuilder().apply {
                    url(targetUrl)
                    if (!token.isNullOrBlank()) header("X-Guest-Token", token)
                }.build()
                chain.proceed(request)
            }
            // Fail quickly when the configured server is unreachable, instead of
            // leaving onboarding on a spinner for up to a minute and a half.
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(FashionApi::class.java)
    }
}
