package com.aifashionstylist.core.network

import com.aifashionstylist.BuildConfig
import com.aifashionstylist.core.datastore.SessionStore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object ApiClient {

    fun create(sessionStore: SessionStore): FashionApi {
        val json = ApiExecutor().json
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = sessionStore.cachedToken
                val request = chain.request().newBuilder().apply {
                    if (!token.isNullOrBlank()) header("X-Guest-Token", token)
                }.build()
                chain.proceed(request)
            }
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(90, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(FashionApi::class.java)
    }
}
