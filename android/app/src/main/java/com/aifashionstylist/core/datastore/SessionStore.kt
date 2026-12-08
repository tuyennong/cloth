package com.aifashionstylist.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aifashionstylist.core.network.ApiConfig
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "fashion_session")

/**
 * Stores the opaque guest token issued by the backend. The token is the only
 * credential kept on the device; no password, API key or AI provider secret is
 * ever shipped in the APK.
 */
class SessionStore(private val context: Context) {

    private val tokenKey = stringPreferencesKey("guest_token")
    private val baseUrlKey = stringPreferencesKey("api_base_url")

    @Volatile
    var cachedToken: String? = null
        private set

    @Volatile
    var cachedBaseUrl: String? = null
        private set

    val tokenFlow = context.sessionDataStore.data.map { it[tokenKey] }
    val baseUrlFlow = context.sessionDataStore.data.map { it[baseUrlKey] }

    suspend fun loadToken(): String? {
        val token = tokenFlow.first()
        cachedToken = token
        return token
    }

    suspend fun setToken(token: String) {
        cachedToken = token
        context.sessionDataStore.edit { it[tokenKey] = token }
    }

    suspend fun loadBaseUrl(): String? {
        val saved = baseUrlFlow.first()
        val normalized = ApiConfig.normalize(saved)
        cachedBaseUrl = normalized
        if (normalized != null) ApiConfig.update(normalized)
        return normalized
    }

    suspend fun setBaseUrl(raw: String): String? {
        val normalized = ApiConfig.normalize(raw) ?: return null
        cachedBaseUrl = normalized
        ApiConfig.update(normalized)
        context.sessionDataStore.edit { it[baseUrlKey] = normalized }
        return normalized
    }

    suspend fun clear() {
        cachedToken = null
        context.sessionDataStore.edit { it.remove(tokenKey) }
    }
}
