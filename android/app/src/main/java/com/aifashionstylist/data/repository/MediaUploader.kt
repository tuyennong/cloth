package com.aifashionstylist.data.repository

import android.content.Context
import android.net.Uri
import com.aifashionstylist.core.network.ApiException
import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.ImageUpload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Reads a gallery/camera image from its content URI and uploads it. */
class MediaUploader(
    private val context: Context,
    private val api: FashionApi,
    private val executor: ApiExecutor,
) {
    suspend fun upload(uri: Uri, purpose: String): Result<ImageUpload> = executor.call {
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw ApiException("UPLOAD_FAILED", "That photo could not be opened. Please pick another one.")
            if (bytes.isEmpty()) {
                throw ApiException("UPLOAD_FAILED", "That photo is empty. Please pick another one.")
            }
            val mime = resolver.getType(uri) ?: "image/jpeg"
            val extension = when (mime.lowercase()) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData(
                "file",
                "upload_${System.currentTimeMillis()}.$extension",
                body,
            )
            api.uploadImage(part, purpose)
        }
    }
}
