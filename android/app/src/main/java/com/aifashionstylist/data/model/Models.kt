package com.aifashionstylist.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/* -------------------------------------------------------------------------
 * Shared / meta
 * ---------------------------------------------------------------------- */

@Serializable
data class ApiMessage(val message: String = "")

@Serializable
data class ErrorBody(
    val code: String = "",
    val message: String = "",
    val details: JsonElement? = null,
)

@Serializable
data class ErrorEnvelope(val error: ErrorBody = ErrorBody())

@Serializable
data class AgeGroupOption(
    val value: String,
    val label: String = "",
    val range: String = "",
    val note: String = "",
)

@Serializable
data class OccasionOption(
    val value: String,
    val label: String = "",
    val icon: String = "",
    val formality: List<Int> = emptyList(),
    val styles: List<String> = emptyList(),
)

@Serializable
data class ColorOption(
    val name: String,
    val hex: String = "#D8D2CE",
)

@Serializable
data class CategoryOption(
    val slug: String,
    val name: String = "",
    val icon: String = "",
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("supports_outer_layer") val supportsOuterLayer: Boolean = false,
)

@Serializable
data class FormalityLevel(val value: Int, val label: String = "")

@Serializable
data class MetaResponse(
    @SerialName("age_groups") val ageGroups: List<AgeGroupOption> = emptyList(),
    val occasions: List<OccasionOption> = emptyList(),
    val styles: List<String> = emptyList(),
    val colors: List<ColorOption> = emptyList(),
    val categories: List<CategoryOption> = emptyList(),
    @SerialName("formality_levels") val formalityLevels: List<FormalityLevel> = emptyList(),
    val disclaimer: String = "",
)

/* -------------------------------------------------------------------------
 * Guest session / profile
 * ---------------------------------------------------------------------- */

@Serializable
data class GuestCreateRequest(
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("seed_demo") val seedDemo: Boolean? = null,
    @SerialName("age_group") val ageGroup: String? = null,
    val styles: List<String>? = null,
    @SerialName("favorite_colors") val favoriteColors: List<String>? = null,
    @SerialName("location_name") val locationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class Measurements(
    @SerialName("height_cm") val heightCm: Int? = null,
    @SerialName("weight_kg") val weightKg: Double? = null,
    @SerialName("chest_cm") val chestCm: Double? = null,
    @SerialName("waist_cm") val waistCm: Double? = null,
    @SerialName("hips_cm") val hipsCm: Double? = null,
    @SerialName("inseam_cm") val inseamCm: Double? = null,
    @SerialName("shoe_size") val shoeSize: Double? = null,
    @SerialName("preferred_fit") val preferredFit: String = "regular",
    val notes: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class MeasurementsIn(
    @SerialName("height_cm") val heightCm: Int? = null,
    @SerialName("weight_kg") val weightKg: Double? = null,
    @SerialName("chest_cm") val chestCm: Double? = null,
    @SerialName("waist_cm") val waistCm: Double? = null,
    @SerialName("hips_cm") val hipsCm: Double? = null,
    @SerialName("inseam_cm") val inseamCm: Double? = null,
    @SerialName("shoe_size") val shoeSize: Double? = null,
    @SerialName("preferred_fit") val preferredFit: String = "regular",
    val notes: String? = null,
)

@Serializable
data class Preferences(
    val styles: List<String> = emptyList(),
    @SerialName("favorite_colors") val favoriteColors: List<String> = emptyList(),
    @SerialName("avoid_colors") val avoidColors: List<String> = emptyList(),
    @SerialName("preferred_formality") val preferredFormality: Int = 3,
    @SerialName("comfort_priority") val comfortPriority: Int = 3,
    @SerialName("include_catalog") val includeCatalog: Boolean = false,
)

@Serializable
data class PreferencesIn(
    val styles: List<String> = emptyList(),
    @SerialName("favorite_colors") val favoriteColors: List<String> = emptyList(),
    @SerialName("avoid_colors") val avoidColors: List<String> = emptyList(),
    @SerialName("preferred_formality") val preferredFormality: Int = 3,
    @SerialName("comfort_priority") val comfortPriority: Int = 3,
    @SerialName("include_catalog") val includeCatalog: Boolean = false,
)

@Serializable
data class ProfileUpdate(
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("age_group") val ageGroup: String? = null,
    @SerialName("avatar_path") val avatarPath: String? = null,
    @SerialName("location_name") val locationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("guardian_consent") val guardianConsent: Boolean? = null,
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean? = null,
)

@Serializable
data class Profile(
    val id: String = "",
    @SerialName("display_name") val displayName: String = "Style Explorer",
    @SerialName("age_group") val ageGroup: String = "young_adult",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("avatar_path") val avatarPath: String? = null,
    @SerialName("location_name") val locationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("guardian_consent") val guardianConsent: Boolean = false,
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false,
    val measurements: Measurements? = null,
    val preferences: Preferences = Preferences(),
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

@Serializable
data class UserOut(
    val id: String = "",
    @SerialName("is_guest") val isGuest: Boolean = true,
    @SerialName("created_at") val createdAt: String = "",
    val profile: Profile = Profile(),
)

@Serializable
data class GuestSession(
    @SerialName("user_id") val userId: String = "",
    @SerialName("guest_token") val guestToken: String = "",
    @SerialName("is_guest") val isGuest: Boolean = true,
    @SerialName("demo_seeded") val demoSeeded: Boolean = false,
    val profile: Profile = Profile(),
    val disclaimer: String = "",
)

/* -------------------------------------------------------------------------
 * Wardrobe
 * ---------------------------------------------------------------------- */

@Serializable
data class ClothingItem(
    val id: String = "",
    val name: String = "",
    @SerialName("category_slug") val categorySlug: String = "",
    @SerialName("category_name") val categoryName: String = "",
    @SerialName("category_icon") val categoryIcon: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("color_name") val colorName: String = "neutral",
    @SerialName("color_hex") val colorHex: String = "#D8D2CE",
    val pattern: String = "solid",
    val seasons: List<String> = emptyList(),
    @SerialName("style_tags") val styleTags: List<String> = emptyList(),
    val formality: Int = 3,
    @SerialName("source_type") val sourceType: String = "real",
    @SerialName("is_owned") val isOwned: Boolean = true,
    val brand: String? = null,
    val price: Double? = null,
    val currency: String = "USD",
    @SerialName("product_url") val productUrl: String? = null,
    val notes: String? = null,
    @SerialName("catalog_item_id") val catalogItemId: String? = null,
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

@Serializable
data class WardrobeList(
    val items: List<ClothingItem> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0,
    val summary: JsonElement? = null,
)

@Serializable
data class ClothingItemCreate(
    val name: String,
    @SerialName("category_slug") val categorySlug: String,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("color_name") val colorName: String = "neutral",
    @SerialName("color_hex") val colorHex: String = "#D8D2CE",
    val pattern: String = "solid",
    val seasons: List<String> = listOf("spring", "summer", "autumn", "winter"),
    @SerialName("style_tags") val styleTags: List<String> = emptyList(),
    val formality: Int = 3,
    @SerialName("source_type") val sourceType: String = "real",
    val brand: String? = null,
    val price: Double? = null,
    val currency: String = "USD",
    @SerialName("product_url") val productUrl: String? = null,
    val notes: String? = null,
)

@Serializable
data class ClothingItemUpdate(
    val name: String? = null,
    @SerialName("category_slug") val categorySlug: String? = null,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("color_name") val colorName: String? = null,
    @SerialName("color_hex") val colorHex: String? = null,
    val pattern: String? = null,
    val seasons: List<String>? = null,
    @SerialName("style_tags") val styleTags: List<String>? = null,
    val formality: Int? = null,
    val brand: String? = null,
    val price: Double? = null,
    val notes: String? = null,
)

/* -------------------------------------------------------------------------
 * Catalog
 * ---------------------------------------------------------------------- */

@Serializable
data class CatalogItem(
    val id: String = "",
    @SerialName("external_id") val externalId: String = "",
    val brand: String = "",
    val title: String = "",
    val description: String? = null,
    @SerialName("category_slug") val categorySlug: String = "",
    @SerialName("category_name") val categoryName: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("color_name") val colorName: String = "neutral",
    @SerialName("color_hex") val colorHex: String = "#D8D2CE",
    val pattern: String = "solid",
    val seasons: List<String> = emptyList(),
    @SerialName("style_tags") val styleTags: List<String> = emptyList(),
    val formality: Int = 3,
    val price: Double = 0.0,
    val currency: String = "USD",
    @SerialName("product_url") val productUrl: String? = null,
    val availability: Boolean = true,
)

@Serializable
data class CatalogSearchResponse(
    val items: List<CatalogItem> = emptyList(),
    val total: Int = 0,
    val query: String = "",
)

/* -------------------------------------------------------------------------
 * Weather
 * ---------------------------------------------------------------------- */

@Serializable
data class HourlyPoint(
    val time: String = "",
    @SerialName("temperature_c") val temperatureC: Double = 0.0,
    val condition: String = "",
    @SerialName("condition_code") val conditionCode: String = "clear",
    @SerialName("precipitation_chance") val precipitationChance: Int = 0,
    @SerialName("is_day") val isDay: Boolean = true,
)

@Serializable
data class DailyPoint(
    val date: String = "",
    @SerialName("min_c") val minC: Double = 0.0,
    @SerialName("max_c") val maxC: Double = 0.0,
    val condition: String = "",
    @SerialName("condition_code") val conditionCode: String = "clear",
    @SerialName("precipitation_chance") val precipitationChance: Int = 0,
)

@Serializable
data class Weather(
    @SerialName("location_name") val locationName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @SerialName("temperature_c") val temperatureC: Double = 0.0,
    @SerialName("feels_like_c") val feelsLikeC: Double = 0.0,
    val condition: String = "",
    @SerialName("condition_code") val conditionCode: String = "clear",
    val humidity: Int = 0,
    @SerialName("wind_kph") val windKph: Double = 0.0,
    @SerialName("precipitation_chance") val precipitationChance: Int = 0,
    @SerialName("is_day") val isDay: Boolean = true,
    val season: String = "",
    val summary: String = "",
    val source: String = "mock",
    @SerialName("fetched_at") val fetchedAt: String = "",
    @SerialName("planned_time") val plannedTime: String? = null,
    val hourly: List<HourlyPoint> = emptyList(),
    val daily: List<DailyPoint> = emptyList(),
)

/* -------------------------------------------------------------------------
 * Stylist
 * ---------------------------------------------------------------------- */

@Serializable
data class WeatherContext(
    @SerialName("location_name") val locationName: String? = null,
    @SerialName("temperature_c") val temperatureC: Double? = null,
    @SerialName("feels_like_c") val feelsLikeC: Double? = null,
    val condition: String? = null,
    @SerialName("precipitation_chance") val precipitationChance: Int? = null,
    @SerialName("is_day") val isDay: Boolean? = null,
    val season: String? = null,
    val summary: String? = null,
    val source: String? = null,
    @SerialName("planned_time") val plannedTime: String? = null,
)

@Serializable
data class ItemSnapshot(
    val id: String = "",
    val name: String = "",
    @SerialName("category_slug") val categorySlug: String = "",
    @SerialName("category_name") val categoryName: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("color_name") val colorName: String = "neutral",
    @SerialName("color_hex") val colorHex: String = "#D8D2CE",
    val formality: Int = 3,
    @SerialName("style_tags") val styleTags: List<String> = emptyList(),
    @SerialName("source_type") val sourceType: String = "real",
    @SerialName("is_owned") val isOwned: Boolean = true,
    val brand: String? = null,
    val price: Double? = null,
    val currency: String = "USD",
)

@Serializable
data class OutfitItem(
    val slot: String = "top",
    val position: Int = 0,
    val item: ItemSnapshot = ItemSnapshot(),
)

@Serializable
data class Outfit(
    val id: String = "",
    val name: String = "",
    val occasion: String = "everyday",
    val style: String = "casual",
    @SerialName("formality_target") val formalityTarget: Int = 3,
    val score: Double = 0.0,
    val explanation: String? = null,
    val weather: WeatherContext = WeatherContext(),
    val items: List<OutfitItem> = emptyList(),
    @SerialName("preview_image_url") val previewImageUrl: String? = null,
    @SerialName("is_saved") val isSaved: Boolean = false,
    val source: String = "generated",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class ScoreReason(
    val factor: String = "",
    val label: String = "",
    val score: Double = 0.0,
    val weight: Double = 0.0,
    val detail: String = "",
)

@Serializable
data class Recommendation(
    val id: String = "",
    val rank: Int = 0,
    val score: Double = 0.0,
    val explanation: String = "",
    val reasons: List<ScoreReason> = emptyList(),
    val outfit: Outfit = Outfit(),
)

@Serializable
data class GenerateContext(
    val occasion: String = "everyday",
    val style: String = "casual",
    @SerialName("formality_target") val formalityTarget: Int = 3,
    @SerialName("include_catalog") val includeCatalog: Boolean = false,
    @SerialName("planned_time") val plannedTime: String? = null,
    val weather: WeatherContext = WeatherContext(),
    @SerialName("wardrobe_items_considered") val wardrobeItemsConsidered: Int = 0,
    @SerialName("catalog_items_considered") val catalogItemsConsidered: Int = 0,
    @SerialName("diversity_rule") val diversityRule: String = "",
)

@Serializable
data class GenerateResponse(
    val recommendations: List<Recommendation> = emptyList(),
    val context: GenerateContext = GenerateContext(),
    @SerialName("generated_at") val generatedAt: String = "",
    val disclaimer: String = "",
    val notice: String? = null,
)

@Serializable
data class GenerateRequest(
    val occasion: String = "everyday",
    val style: String? = null,
    val formality: Int? = null,
    @SerialName("planned_time") val plannedTime: String? = null,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("include_catalog") val includeCatalog: Boolean? = null,
    val count: Int = 6,
)

@Serializable
data class ReplaceItemRequest(
    @SerialName("recommendation_id") val recommendationId: String? = null,
    @SerialName("outfit_id") val outfitId: String? = null,
    val slot: String,
    @SerialName("include_catalog") val includeCatalog: Boolean? = null,
    val limit: Int = 6,
    @SerialName("replacement_item_id") val replacementItemId: String? = null,
)

@Serializable
data class ReplaceOption(
    val item: ItemSnapshot = ItemSnapshot(),
    val score: Double = 0.0,
    val reason: String = "",
)

@Serializable
data class ReplaceItemResponse(
    val slot: String = "",
    val options: List<ReplaceOption> = emptyList(),
    @SerialName("updated_outfit") val updatedOutfit: Outfit? = null,
    val disclaimer: String = "",
)

@Serializable
data class OutfitListResponse(
    val outfits: List<Outfit> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class FeedbackRequest(val feedback: String)

/* -------------------------------------------------------------------------
 * Try-on
 * ---------------------------------------------------------------------- */

@Serializable
data class TryOnCreateRequest(
    @SerialName("outfit_id") val outfitId: String? = null,
    @SerialName("item_ids") val itemIds: List<String> = emptyList(),
    @SerialName("person_image_path") val personImagePath: String? = null,
    val consent: Boolean = false,
    val provider: String? = null,
)

@Serializable
data class TryOnResult(
    val id: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("is_saved") val isSaved: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class TryOnSession(
    val id: String = "",
    val status: String = "queued",
    val provider: String = "mock",
    @SerialName("person_image_url") val personImageUrl: String = "",
    val quality: JsonElement? = null,
    @SerialName("error_message") val errorMessage: String? = null,
    @SerialName("garment_items") val garmentItems: List<ItemSnapshot> = emptyList(),
    val outfit: Outfit? = null,
    val results: List<TryOnResult> = emptyList(),
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    val disclaimer: String = "",
)

@Serializable
data class TryOnSessionList(
    val sessions: List<TryOnSession> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class TryOnResultSaveRequest(@SerialName("is_saved") val isSaved: Boolean = true)

/* -------------------------------------------------------------------------
 * Collections
 * ---------------------------------------------------------------------- */

@Serializable
data class Favorite(
    val id: String = "",
    val kind: String = "outfit",
    @SerialName("outfit_id") val outfitId: String? = null,
    @SerialName("tryon_result_id") val tryonResultId: String? = null,
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class SavedTryOn(
    @SerialName("result_id") val resultId: String = "",
    @SerialName("session_id") val sessionId: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class CollectionResponse(
    @SerialName("saved_outfits") val savedOutfits: List<Outfit> = emptyList(),
    @SerialName("tryon_results") val tryonResults: List<SavedTryOn> = emptyList(),
    val favorites: List<Favorite> = emptyList(),
    val counts: Map<String, Int> = emptyMap(),
)

@Serializable
data class FavoriteCreate(
    val kind: String = "outfit",
    @SerialName("outfit_id") val outfitId: String? = null,
    @SerialName("tryon_result_id") val tryonResultId: String? = null,
)

/* -------------------------------------------------------------------------
 * Uploads
 * ---------------------------------------------------------------------- */

@Serializable
data class ImageUpload(
    val path: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val format: String = "",
    @SerialName("size_bytes") val sizeBytes: Long = 0,
)
