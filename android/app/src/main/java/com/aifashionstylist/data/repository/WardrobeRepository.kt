package com.aifashionstylist.data.repository

import android.net.Uri
import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.ApiMessage
import com.aifashionstylist.data.model.ClothingItem
import com.aifashionstylist.data.model.ClothingItemCreate
import com.aifashionstylist.data.model.ClothingItemUpdate
import com.aifashionstylist.data.model.ImageUpload
import com.aifashionstylist.data.model.WardrobeList

class WardrobeRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
    private val uploader: MediaUploader,
) {
    suspend fun wardrobe(
        category: String? = null,
        search: String? = null,
        sourceType: String? = null,
    ): Result<WardrobeList> = executor.call {
        api.wardrobe(
            category = category?.takeIf { it.isNotBlank() },
            search = search?.takeIf { it.isNotBlank() },
            sourceType = sourceType,
        )
    }

    suspend fun createItem(request: ClothingItemCreate): Result<ClothingItem> =
        executor.call { api.createWardrobeItem(request) }

    suspend fun updateItem(id: String, update: ClothingItemUpdate): Result<ClothingItem> =
        executor.call { api.updateWardrobeItem(id, update) }

    suspend fun deleteItem(id: String): Result<ApiMessage> =
        executor.call { api.deleteWardrobeItem(id) }

    suspend fun uploadImage(uri: Uri): Result<ImageUpload> = uploader.upload(uri, "wardrobe")

    suspend fun saveCatalogItem(id: String): Result<ClothingItem> =
        executor.call { api.saveCatalogItem(id) }
}
