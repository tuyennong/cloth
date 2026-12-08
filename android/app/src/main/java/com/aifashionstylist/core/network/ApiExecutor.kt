package com.aifashionstylist.core.network

import com.aifashionstylist.data.model.ErrorEnvelope
import java.io.IOException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

/** A friendly, UI-ready API failure. */
class ApiException(
    val code: String,
    message: String,
    val details: kotlinx.serialization.json.JsonElement? = null,
) : Exception(message)

/**
 * Wraps repository calls so screens only see [Result]. HTTP errors are decoded
 * from the backend's `{ "error": { ... } }` envelope, while connectivity problems
 * become a friendly offline message.
 */
class ApiExecutor {

    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }

    suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: HttpException) {
        Result.failure(error.toApiException())
    } catch (error: IOException) {
        Result.failure(
            ApiException(
                code = "NETWORK_ERROR",
                message = "I can't reach the stylist at ${ApiConfig.display()}. Check that the backend is running, then try again — or change the server address below.",
            )
        )
    } catch (error: ApiException) {
        Result.failure(error)
    } catch (error: Exception) {
        Result.failure(ApiException("UNEXPECTED_ERROR", error.message ?: "Something went wrong."))
    }

    private fun HttpException.toApiException(): ApiException {
        val raw = runCatching { response()?.errorBody()?.string() }.getOrNull()
        val parsed = raw?.let {
            runCatching { json.decodeFromString<ErrorEnvelope>(it) }.getOrNull()
        }
        return ApiException(
            code = parsed?.error?.code ?: "HTTP_${code()}",
            message = parsed?.error?.message ?: "The stylist server returned an error (${code()}).",
            details = parsed?.error?.details,
        )
    }
}
