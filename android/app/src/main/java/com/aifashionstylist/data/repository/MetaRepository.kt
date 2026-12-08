package com.aifashionstylist.data.repository

import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.MetaResponse

class MetaRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
) {
    suspend fun meta(): Result<MetaResponse> = executor.call { api.meta() }
}
