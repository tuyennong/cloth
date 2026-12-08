package com.aifashionstylist.data.repository

import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.CatalogSearchResponse

class CatalogRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
) {
    suspend fun search(
        query: String? = null,
        category: String? = null,
        color: String? = null,
        style: String? = null,
        maxPrice: Double? = null,
    ): Result<CatalogSearchResponse> = executor.call {
        api.searchCatalog(
            query = query?.takeIf { it.isNotBlank() },
            category = category?.takeIf { it.isNotBlank() },
            color = color?.takeIf { it.isNotBlank() },
            style = style?.takeIf { it.isNotBlank() },
            maxPrice = maxPrice,
        )
    }
}
