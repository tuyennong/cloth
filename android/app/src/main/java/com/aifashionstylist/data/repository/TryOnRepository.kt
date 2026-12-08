package com.aifashionstylist.data.repository

import android.net.Uri
import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.ApiMessage
import com.aifashionstylist.data.model.ImageUpload
import com.aifashionstylist.data.model.TryOnCreateRequest
import com.aifashionstylist.data.model.TryOnResultSaveRequest
import com.aifashionstylist.data.model.TryOnSession
import com.aifashionstylist.data.model.TryOnSessionList

class TryOnRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
    private val uploader: MediaUploader,
) {
    suspend fun createSession(request: TryOnCreateRequest): Result<TryOnSession> =
        executor.call { api.createTryOnSession(request) }

    suspend fun session(id: String): Result<TryOnSession> =
        executor.call { api.tryOnSession(id) }

    suspend fun sessions(limit: Int = 20): Result<TryOnSessionList> =
        executor.call { api.tryOnSessions(limit) }

    suspend fun saveResult(id: String, saved: Boolean): Result<ApiMessage> =
        executor.call { api.saveTryOnResult(id, TryOnResultSaveRequest(saved)) }

    suspend fun deleteResult(id: String): Result<ApiMessage> =
        executor.call { api.deleteTryOnResult(id) }

    suspend fun deleteSession(id: String): Result<ApiMessage> =
        executor.call { api.deleteTryOnSession(id) }

    suspend fun uploadPersonPhoto(uri: Uri): Result<ImageUpload> = uploader.upload(uri, "person")
}
