package com.aifashionstylist.core.network

import com.aifashionstylist.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * The backend origin currently in use. It starts from the Gradle build value
 * (`-PAPI_BASE_URL=...`) and can be changed at runtime on the onboarding screen,
 * which is handy when testing the same APK on an emulator, a USB device or a
 * phone on the local network.
 */
object ApiConfig {

    @Volatile
    var baseUrl: String = normalize(BuildConfig.API_BASE_URL) ?: "http://10.0.2.2:8000/"
        private set

    fun update(raw: String?): String {
        val normalized = normalize(raw) ?: baseUrl
        baseUrl = normalized
        return normalized
    }

    fun normalize(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        val withScheme = if (value.startsWith("http://") || value.startsWith("https://")) {
            value
        } else {
            "http://$value"
        }
        val url = withScheme.toHttpUrlOrNull() ?: return null
        if (url.host.isBlank()) return null
        return url.newBuilder()
            .query(null)
            .fragment(null)
            .build()
            .toString()
            .let { if (it.endsWith("/")) it else "$it/" }
    }

    /** Short form shown in the UI, e.g. `10.0.2.2:8000`. */
    fun display(): String = baseUrl
        .removePrefix("https://")
        .removePrefix("http://")
        .trimEnd('/')
}
