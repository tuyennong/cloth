package com.aifashionstylist.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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

    @Volatile
    var cachedToken: String? = null
        private set

    val tokenFlow = context.sessionDataStore.data.map { it[tokenKey] }

    suspend fun loadToken(): String? {
        val token = tokenFlow.first()
        cachedToken = token
        return token
    }

    suspend fun setToken(token: String) {
        cachedToken = token
        context.sessionDataStore.edit { it[tokenKey] = token }
    }

    suspend fun clear() {
        cachedToken = null
        context.sessionDataStore.edit { it.remove(tokenKey) }
    }
}
