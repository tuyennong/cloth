package com.aifashionstylist.core.network

import com.aifashionstylist.data.model.ApiMessage
import com.aifashionstylist.data.model.CatalogSearchResponse
import com.aifashionstylist.data.model.ClothingItem
import com.aifashionstylist.data.model.ClothingItemCreate
import com.aifashionstylist.data.model.ClothingItemUpdate
import com.aifashionstylist.data.model.CollectionResponse
import com.aifashionstylist.data.model.Favorite
import com.aifashionstylist.data.model.FavoriteCreate
import com.aifashionstylist.data.model.GenerateRequest
import com.aifashionstylist.data.model.GenerateResponse
import com.aifashionstylist.data.model.GuestCreateRequest
import com.aifashionstylist.data.model.GuestSession
import com.aifashionstylist.data.model.ImageUpload
import com.aifashionstylist.data.model.Measurements
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.MetaResponse
import com.aifashionstylist.data.model.OutfitListResponse
import com.aifashionstylist.data.model.Preferences
import com.aifashionstylist.data.model.PreferencesIn
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.data.model.ProfileUpdate
import com.aifashionstylist.data.model.ReplaceItemRequest
import com.aifashionstylist.data.model.ReplaceItemResponse
import com.aifashionstylist.data.model.TryOnCreateRequest
import com.aifashionstylist.data.model.TryOnResultSaveRequest
import com.aifashionstylist.data.model.TryOnSession
import com.aifashionstylist.data.model.TryOnSessionList
import com.aifashionstylist.data.model.UserOut
import com.aifashionstylist.data.model.WardrobeList
import com.aifashionstylist.data.model.Weather
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/** Retrofit description of the FastAPI backend in `backend/app/api/v1`. */
interface FashionApi {

    /* auth ------------------------------------------------------------- */
    @POST("api/v1/auth/guest")
    suspend fun createGuest(@Body body: GuestCreateRequest): GuestSession

    @GET("api/v1/auth/me")
    suspend fun me(): UserOut

    @DELETE("api/v1/auth/me")
    suspend fun deleteGuestAccount(): ApiMessage

    /* meta ------------------------------------------------------------- */
    @GET("api/v1/meta")
    suspend fun meta(): MetaResponse

    /* profile ---------------------------------------------------------- */
    @GET("api/v1/profile")
    suspend fun profile(): Profile

    @PUT("api/v1/profile")
    suspend fun updateProfile(@Body body: ProfileUpdate): Profile

    @PUT("api/v1/profile/measurements")
    suspend fun updateMeasurements(@Body body: MeasurementsIn): Measurements

    @GET("api/v1/profile/preferences")
    suspend fun preferences(): Preferences

    @PUT("api/v1/profile/preferences")
    suspend fun updatePreferences(@Body body: PreferencesIn): Preferences

    /* wardrobe --------------------------------------------------------- */
    @GET("api/v1/wardrobe")
    suspend fun wardrobe(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("source_type") sourceType: String? = null,
        @Query("include_archived") includeArchived: Boolean = false,
        @Query("limit") limit: Int = 200,
        @Query("offset") offset: Int = 0,
    ): WardrobeList

    @POST("api/v1/wardrobe/items")
    suspend fun createWardrobeItem(@Body body: ClothingItemCreate): ClothingItem

    @PUT("api/v1/wardrobe/items/{id}")
    suspend fun updateWardrobeItem(
        @Path("id") id: String,
        @Body body: ClothingItemUpdate,
    ): ClothingItem

    @DELETE("api/v1/wardrobe/items/{id}")
    suspend fun deleteWardrobeItem(@Path("id") id: String): ApiMessage

    /* catalog ---------------------------------------------------------- */
    @GET("api/v1/catalog/search")
    suspend fun searchCatalog(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null,
        @Query("color") color: String? = null,
        @Query("style") style: String? = null,
        @Query("max_price") maxPrice: Double? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): CatalogSearchResponse

    @POST("api/v1/catalog/items/{id}/save")
    suspend fun saveCatalogItem(@Path("id") id: String): ClothingItem

    /* stylist ---------------------------------------------------------- */
    @GET("api/v1/stylist/outfits")
    suspend fun outfits(@Query("limit") limit: Int = 24): OutfitListResponse

    @POST("api/v1/stylist/generate")
    suspend fun generateOutfits(@Body body: GenerateRequest): GenerateResponse

    @POST("api/v1/stylist/replace-item")
    suspend fun replaceItem(@Body body: ReplaceItemRequest): ReplaceItemResponse

    @POST("api/v1/stylist/outfits/{id}/save")
    suspend fun saveOutfit(@Path("id") id: String): ApiMessage

    @POST("api/v1/stylist/recommendations/{id}/feedback")
    suspend fun sendFeedback(
        @Path("id") id: String,
        @Body body: com.aifashionstylist.data.model.FeedbackRequest,
    ): ApiMessage

    /* try-on ----------------------------------------------------------- */
    @POST("api/v1/tryon/sessions")
    suspend fun createTryOnSession(@Body body: TryOnCreateRequest): TryOnSession

    @GET("api/v1/tryon/sessions")
    suspend fun tryOnSessions(@Query("limit") limit: Int = 20): TryOnSessionList

    @GET("api/v1/tryon/sessions/{id}")
    suspend fun tryOnSession(@Path("id") id: String): TryOnSession

    @DELETE("api/v1/tryon/sessions/{id}")
    suspend fun deleteTryOnSession(@Path("id") id: String): ApiMessage

    @PATCH("api/v1/tryon/results/{id}")
    suspend fun saveTryOnResult(
        @Path("id") id: String,
        @Body body: TryOnResultSaveRequest,
    ): ApiMessage

    @DELETE("api/v1/tryon/results/{id}")
    suspend fun deleteTryOnResult(@Path("id") id: String): ApiMessage

    /* weather ---------------------------------------------------------- */
    @GET("api/v1/weather/current")
    suspend fun currentWeather(
        @Query("location") location: String? = null,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("planned_time") plannedTime: String? = null,
    ): Weather

    @GET("api/v1/weather/forecast")
    suspend fun weatherForecast(
        @Query("location") location: String? = null,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("planned_time") plannedTime: String? = null,
    ): Weather

    /* collections ------------------------------------------------------ */
    @GET("api/v1/collections")
    suspend fun collections(): CollectionResponse

    @POST("api/v1/collections/favorites")
    suspend fun addFavorite(@Body body: FavoriteCreate): Favorite

    @DELETE("api/v1/collections/favorites/{id}")
    suspend fun removeFavorite(@Path("id") id: String): ApiMessage

    /* media ------------------------------------------------------------ */
    @Multipart
    @POST("api/v1/uploads")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Query("purpose") purpose: String,
    ): ImageUpload

    @DELETE("api/v1/uploads")
    suspend fun deleteUpload(@Query("path") path: String): ApiMessage
}
