package com.aifashionstylist.data.repository

import com.aifashionstylist.core.datastore.SessionStore
import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.ApiMessage
import com.aifashionstylist.data.model.GuestCreateRequest
import com.aifashionstylist.data.model.GuestSession
import com.aifashionstylist.data.model.UserOut

class SessionRepository(
    private val api: FashionApi,
    private val store: SessionStore,
    private val executor: ApiExecutor,
) {
    /** Creates a guest and immediately persists the returned opaque token. */
    suspend fun createGuest(request: GuestCreateRequest): Result<GuestSession> =
        executor.call { api.createGuest(request) }
            .onSuccess { session -> store.setToken(session.guestToken) }

    suspend fun restore(): Result<UserOut> = executor.call { api.me() }

    suspend fun deleteAccount(): Result<ApiMessage> =
        executor.call { api.deleteGuestAccount() }
            .onSuccess { store.clear() }

    suspend fun logout() {
        store.clear()
    }

    suspend fun hasToken(): Boolean = store.loadToken() != null
}
