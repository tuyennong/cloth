package com.aifashionstylist.data.repository

import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.ApiMessage
import com.aifashionstylist.data.model.FeedbackRequest
import com.aifashionstylist.data.model.GenerateRequest
import com.aifashionstylist.data.model.GenerateResponse
import com.aifashionstylist.data.model.OutfitListResponse
import com.aifashionstylist.data.model.ReplaceItemRequest
import com.aifashionstylist.data.model.ReplaceItemResponse
import com.aifashionstylist.util.SharedIntents

class StylistRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
    private val intents: SharedIntents,
) {
    suspend fun generate(request: GenerateRequest): Result<GenerateResponse> =
        executor.call { api.generateOutfits(request) }
            .onSuccess { response ->
                intents.cacheOutfits(response.recommendations.map { it.outfit })
            }

    suspend fun replaceItem(request: ReplaceItemRequest): Result<ReplaceItemResponse> =
        executor.call { api.replaceItem(request) }
            .onSuccess { response ->
                response.updatedOutfit?.let { intents.cacheOutfits(listOf(it)) }
            }

    suspend fun outfits(limit: Int = 24): Result<OutfitListResponse> =
        executor.call { api.outfits(limit) }
            .onSuccess { intents.cacheOutfits(it.outfits) }

    suspend fun saveOutfit(outfitId: String): Result<ApiMessage> =
        executor.call { api.saveOutfit(outfitId) }

    suspend fun feedback(recommendationId: String, feedback: String): Result<ApiMessage> =
        executor.call { api.sendFeedback(recommendationId, FeedbackRequest(feedback)) }
}
