package com.aifashionstylist

import com.aifashionstylist.data.model.CatalogSearchResponse
import com.aifashionstylist.data.model.ClothingItemCreate
import com.aifashionstylist.data.model.CollectionResponse
import com.aifashionstylist.data.model.GenerateRequest
import com.aifashionstylist.data.model.GenerateResponse
import com.aifashionstylist.data.model.GuestCreateRequest
import com.aifashionstylist.data.model.GuestSession
import com.aifashionstylist.data.model.ImageUpload
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.MetaResponse
import com.aifashionstylist.data.model.OutfitListResponse
import com.aifashionstylist.data.model.Preferences
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.data.model.ProfileUpdate
import com.aifashionstylist.data.model.ReplaceItemRequest
import com.aifashionstylist.data.model.ReplaceItemResponse
import com.aifashionstylist.data.model.TryOnCreateRequest
import com.aifashionstylist.data.model.TryOnSession
import com.aifashionstylist.data.model.TryOnSessionList
import com.aifashionstylist.data.model.UserOut
import com.aifashionstylist.data.model.WardrobeList
import com.aifashionstylist.data.model.Weather
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Decodes real snapshots saved from the live FastAPI backend with the exact
 * [Json] configuration used by [com.aifashionstylist.core.network.ApiExecutor].
 *
 * If a backend response shape ever drifts from the Android models, this test
 * fails before a user sees a blank screen.
 */
class ApiContractTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }

    private fun read(name: String): String =
        javaClass.classLoader!!.getResourceAsStream("api/$name")!!.bufferedReader().use { it.readText() }

    private inline fun <reified T> decode(name: String): T = json.decodeFromString(read(name))

    @Test
    fun metaDecodes() {
        val meta = decode<MetaResponse>("meta.json")
        assertTrue(meta.categories.isNotEmpty())
        assertTrue(meta.styles.isNotEmpty())
        assertTrue(meta.colors.isNotEmpty())
        assertTrue(meta.occasions.isNotEmpty())
        assertTrue(meta.disclaimer.isNotBlank())
    }

    @Test
    fun guestAndProfileDecode() {
        val guest = decode<GuestSession>("guest.json")
        assertTrue(guest.guestToken.isNotBlank())
        assertTrue(guest.userId.isNotBlank())
        assertEquals("young_adult", guest.profile.ageGroup)

        val me = decode<UserOut>("me.json")
        assertTrue(me.isGuest)
        assertTrue(me.profile.displayName.isNotBlank())

        val profile = decode<Profile>("profile.json")
        assertNotNull(profile.measurements)
        assertNotNull(profile.preferences)

        val prefs = decode<Preferences>("preferences.json")
        assertTrue(prefs.styles.isNotEmpty())
    }

    @Test
    fun wardrobeDecodes() {
        val page = decode<WardrobeList>("wardrobe.json")
        assertTrue(page.items.isNotEmpty())
        assertTrue(page.items.all { it.id.isNotBlank() && it.categorySlug.isNotBlank() })
    }

    @Test
    fun catalogDecodes() {
        val page = decode<CatalogSearchResponse>("catalog.json")
        assertTrue(page.items.isNotEmpty())
        assertTrue(page.items.all { it.id.isNotBlank() && it.title.isNotBlank() })
    }

    @Test
    fun stylistOutfitsAndGenerateDecode() {
        val outfits = decode<OutfitListResponse>("outfits.json")
        assertEquals(0, outfits.total)

        val gen = decode<GenerateResponse>("generate.json")
        assertTrue(gen.recommendations.isNotEmpty())
        assertTrue(gen.disclaimer.isNotBlank())
        val rec = gen.recommendations.first()
        assertTrue(rec.outfit.items.isNotEmpty())
        assertTrue(rec.reasons.isNotEmpty())
    }

    @Test
    fun replaceItemDecodes() {
        val rep = decode<ReplaceItemResponse>("replace.json")
        assertTrue(rep.slot.isNotBlank())
        assertTrue(rep.options.isNotEmpty())
    }

    @Test
    fun uploadAndTryOnDecode() {
        val up = decode<ImageUpload>("upload.json")
        assertTrue(up.path.isNotBlank())
        assertTrue(up.imageUrl.isNotBlank())

        val session = decode<TryOnSession>("tryon_session.json")
        assertEquals("completed", session.status)
        assertTrue(session.results.isNotEmpty())
        assertTrue(session.results.first().imageUrl.isNotBlank())

        val list = decode<TryOnSessionList>("tryon_sessions.json")
        assertTrue(list.sessions.isNotEmpty())
    }

    @Test
    fun collectionsAndWeatherDecode() {
        val col = decode<CollectionResponse>("collections.json")
        assertTrue(col.counts.isNotEmpty())

        val weather = decode<Weather>("weather.json")
        assertTrue(weather.locationName.isNotBlank())
        assertTrue(weather.hourly.isNotEmpty())
    }

    @Test
    fun requestBodiesUseBackendFieldNames() {
        val guest = json.encodeToString(
            GuestCreateRequest.serializer(),
            GuestCreateRequest(
                displayName = "Mia",
                seedDemo = true,
                ageGroup = "young_adult",
                styles = listOf("minimal"),
                favoriteColors = listOf("cream"),
                locationName = "HCMC",
            ),
        )
        listOf("display_name", "seed_demo", "age_group", "styles", "favorite_colors", "location_name")
            .forEach { assertTrue("guest request missing $it: $guest", guest.contains("\"$it\"")) }

        val item = json.encodeToString(
            ClothingItemCreate.serializer(),
            ClothingItemCreate(name = "Tee", categorySlug = "tops", imagePath = "wardrobe/x.jpg"),
        )
        listOf("category_slug", "image_path", "color_name", "color_hex", "style_tags", "source_type")
            .forEach { assertTrue("item request missing $it: $item", item.contains("\"$it\"")) }

        val profile = json.encodeToString(
            ProfileUpdate.serializer(),
            ProfileUpdate(
                displayName = "Mia",
                avatarPath = "avatar/x.jpg",
                locationName = "HCMC",
                onboardingCompleted = false,
            ),
        )
        listOf("display_name", "avatar_path", "location_name", "onboarding_completed")
            .forEach { assertTrue("profile update missing $it: $profile", profile.contains("\"$it\"")) }

        val gen = json.encodeToString(
            GenerateRequest.serializer(),
            GenerateRequest(occasion = "work", plannedTime = "2026-01-01T09:00:00", includeCatalog = true),
        )
        listOf("occasion", "planned_time", "include_catalog").forEach {
            assertTrue("generate request missing $it: $gen", gen.contains("\"$it\""))
        }

        val replace = json.encodeToString(
            ReplaceItemRequest.serializer(),
            ReplaceItemRequest(recommendationId = "r1", slot = "top", includeCatalog = false),
        )
        listOf("recommendation_id", "slot", "include_catalog").forEach {
            assertTrue("replace request missing $it: $replace", replace.contains("\"$it\""))
        }

        val tryOn = json.encodeToString(
            TryOnCreateRequest.serializer(),
            TryOnCreateRequest(outfitId = "o1", personImagePath = "person/x.jpg", consent = true),
        )
        listOf("outfit_id", "person_image_path", "consent").forEach {
            assertTrue("try-on request missing $it: $tryOn", tryOn.contains("\"$it\""))
        }

        val measurements = json.encodeToString(
            MeasurementsIn.serializer(),
            MeasurementsIn(heightCm = 168, shoeSize = 38.0, preferredFit = "regular"),
        )
        listOf("height_cm", "shoe_size", "preferred_fit").forEach {
            assertTrue("measurements request missing $it: $measurements", measurements.contains("\"$it\""))
        }
    }
}
