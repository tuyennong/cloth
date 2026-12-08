package com.aifashionstylist.data.repository

import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.ApiMessage
import com.aifashionstylist.data.model.CollectionResponse
import com.aifashionstylist.data.model.Favorite
import com.aifashionstylist.data.model.FavoriteCreate
import com.aifashionstylist.util.SharedIntents

class CollectionsRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
    private val intents: SharedIntents,
) {
    suspend fun collections(): Result<CollectionResponse> =
        executor.call { api.collections() }
            .onSuccess { intents.cacheOutfits(it.savedOutfits) }

    suspend fun addOutfitFavorite(outfitId: String): Result<Favorite> =
        executor.call { api.addFavorite(FavoriteCreate(kind = "outfit", outfitId = outfitId)) }

    suspend fun addTryOnFavorite(resultId: String): Result<Favorite> =
        executor.call { api.addFavorite(FavoriteCreate(kind = "tryon", tryonResultId = resultId)) }

    suspend fun removeFavorite(id: String): Result<ApiMessage> =
        executor.call { api.removeFavorite(id) }
}
