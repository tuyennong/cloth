package com.aifashionstylist

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.core.network.ApiConfig
import com.aifashionstylist.data.model.ClothingItem
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.PreferencesIn
import com.aifashionstylist.data.model.Recommendation
import com.aifashionstylist.feature.app.AppViewModel
import com.aifashionstylist.feature.app.SessionState
import com.aifashionstylist.feature.catalog.CatalogViewModel
import com.aifashionstylist.feature.collections.CollectionsViewModel
import com.aifashionstylist.feature.home.HomeViewModel
import com.aifashionstylist.feature.onboarding.OnboardingViewModel
import com.aifashionstylist.feature.outfit.OutfitDetailViewModel
import com.aifashionstylist.feature.profile.ProfileViewModel
import com.aifashionstylist.feature.stylist.StylistViewModel
import com.aifashionstylist.feature.tryon.TryOnViewModel
import com.aifashionstylist.feature.wardrobe.ItemForm
import com.aifashionstylist.feature.wardrobe.WardrobeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.Collections
import java.util.zip.CRC32
import java.util.zip.DeflaterOutputStream

/**
 * Drives the real ViewModels behind every screen button against a running
 * FastAPI backend on http://127.0.0.1:8000.
 *
 * This is not a mock test: it performs the same HTTP calls the app performs,
 * deserialises with the app's real Kotlin models, and exercises the same state
 * transitions the Compose screens read. Start the backend first:
 *
 *   cd backend && $env:DEMO_MODE='true'; python -m uvicorn app.main:app --port 8000
 *
 * Then: gradle testDebugUnitTest --tests '*FeatureIntegrationTest*'
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FeatureIntegrationTest {

    private lateinit var app: Application
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        Dispatchers.setMain(Dispatchers.Default)
        val base = System.getProperty("api.base") ?: "http://127.0.0.1:8000/"
        ApiConfig.update(base)
        app = ApplicationProvider.getApplicationContext()
        container = AppContainer(app)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun <T : Any> waitFor(name: String, timeoutMs: Long = 60_000, probe: () -> T?): T {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            probe()?.let { return it }
            Thread.sleep(100)
        }
        throw AssertionError("Timed out waiting for $name")
    }

    /** Same as [waitFor] but for callers that only care that the condition became true. */
    private fun await(name: String, timeoutMs: Long = 60_000, probe: () -> Any?) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (probe() != null) return
            Thread.sleep(100)
        }
        throw AssertionError("Timed out waiting for $name")
    }

    private fun verify(condition: Boolean, message: String) {
        if (!condition) throw AssertionError(message)
    }

    @Test
    fun everyScreenButtonWorksAgainstLiveBackend() {
        val failures = Collections.synchronizedList(mutableListOf<Pair<String, String>>())
        var total = 0
        fun step(name: String, block: () -> Unit) {
            total++
            try {
                block()
                println("PASS  $name")
            } catch (t: Throwable) {
                val detail = t.message ?: t.toString()
                failures += name to detail
                println("FAIL  $name :: $detail")
            }
        }

        val stamp = System.currentTimeMillis()

        // ---- Onboarding: load options + create profile -----------------------
        var onboarding: OnboardingViewModel? = null
        step("Onboarding loads options (/meta)") {
            val vm = OnboardingViewModel(container)
            onboarding = vm
            val state = waitFor("meta") { vm.state.value.meta }
            verify(state.categories.isNotEmpty(), "no categories")
            verify(state.occasions.isNotEmpty(), "no occasions")
        }

        var created = false
        step("Create my profile (POST /auth/guest + setup)") {
            val vm = onboarding ?: throw AssertionError("onboarding not created")
            vm.setName("Lan Test")
            vm.setAgeGroup("young_adult")
            vm.setHeight("168")
            vm.setWeight("55")
            vm.setChest("84")
            vm.setWaist("66")
            vm.setHips("90")
            vm.setShoeSize("38")
            vm.setLocation("Ha Noi")
            vm.finish { created = true }
            await("onboarding finish") { if (created) true else null }
            verify(vm.state.value.error == null, "onboarding error: ${vm.state.value.error}")
            verify(container.sessionStore.cachedToken != null, "guest token was not stored")
        }

        step("Session restore -> Ready") {
            val vm = AppViewModel(container)
            await("ready") { if (vm.state.value is SessionState.Ready) true else null }
        }

        // ---- Home ------------------------------------------------------------
        step("Home loads profile + weather + outfits") {
            val vm = HomeViewModel(container)
            vm.load()
            val state = waitFor("home") { vm.state.value.takeIf { !it.loading && it.profile != null } }
            verify(state.error == null, "error: ${state.error}")
            verify(state.weather != null, "no weather")
            verify(state.recommendations.isNotEmpty(), "no outfits on Home")
        }

        // ---- Wardrobe --------------------------------------------------------
        var wardrobe: WardrobeViewModel? = null
        var newItem: ClothingItem? = null
        val itemName = "Test Jacket $stamp"
        step("Wardrobe loads demo items") {
            val vm = WardrobeViewModel(container)
            wardrobe = vm
            vm.load()
            val state = waitFor("wardrobe") { vm.state.value.takeIf { !it.loading && it.items.isNotEmpty() } }
            verify(state.error == null, "error: ${state.error}")
            verify(state.total > 0, "empty wardrobe")
        }

        step("Add item (POST /wardrobe/items)") {
            val vm = wardrobe ?: throw AssertionError("no wardrobe vm")
            vm.openNewItem()
            verify(vm.state.value.editorOpen, "editor did not open")
            vm.saveItem(
                ItemForm(
                    name = itemName,
                    categorySlug = "outerwear",
                    colorName = "navy",
                    colorHex = "#223355",
                    styleTags = setOf("minimal"),
                    formality = 3,
                )
            )
            newItem = waitFor("created item") {
                vm.state.value.items.firstOrNull { it.name == itemName }
            }
            verify(!vm.state.value.editorOpen, "editor stayed open")
        }

        var editedItem: ClothingItem? = null
        step("Edit item (PUT /wardrobe/items/{id})") {
            val vm = wardrobe ?: throw AssertionError("no wardrobe vm")
            val item = newItem ?: throw AssertionError("item not created")
            vm.openEditor(item)
            vm.saveItem(
                ItemForm(
                    name = "$itemName edited",
                    categorySlug = "outerwear",
                    colorName = "navy",
                    colorHex = "#223355",
                    styleTags = setOf("minimal", "smart"),
                    formality = 4,
                )
            )
            editedItem = waitFor("edited item") {
                vm.state.value.items.firstOrNull { it.name == "$itemName edited" }
            }
        }

        step("Search wardrobe (?search=)") {
            val vm = wardrobe ?: throw AssertionError("no wardrobe vm")
            vm.setQuery("edited")
            await("filtered wardrobe") {
                vm.state.value.takeIf { !it.loading && it.items.isNotEmpty() && it.items.all { i -> i.name.contains("edited") } }
            }
            vm.setQuery("")
        }

        step("Filter by category (?category=)") {
            val vm = wardrobe ?: throw AssertionError("no wardrobe vm")
            vm.selectCategory("outerwear")
            await("category filter") {
                vm.state.value.takeIf { !it.loading && it.items.isNotEmpty() && it.items.all { i -> i.categorySlug == "outerwear" } }
            }
            vm.selectCategory(null)
        }

        step("Delete item (DELETE /wardrobe/items/{id})") {
            val vm = wardrobe ?: throw AssertionError("no wardrobe vm")
            val item = editedItem ?: throw AssertionError("no edited item")
            vm.deleteItem(item)
            await("deleted item") { vm.state.value.takeIf { current -> current.items.none { it.id == item.id } } }
        }

        // ---- Catalog ---------------------------------------------------------
        step("Catalog search + save to wardrobe") {
            val vm = CatalogViewModel(container)
            vm.load()
            val state = waitFor("catalog") { vm.state.value.takeIf { it.items.isNotEmpty() } }
            val item = state.items.first()
            vm.save(item)
            val after = waitFor("saved catalog item") { vm.state.value.takeIf { item.id in it.savedIds } }
            verify(after.message != null, "no save confirmation message")
        }

        // ---- Stylist ---------------------------------------------------------
        var stylist: StylistViewModel? = null
        var recommendation: Recommendation? = null
        step("Stylist generates outfits") {
            val vm = StylistViewModel(container)
            stylist = vm
            vm.start(null)
            val state = waitFor("stylist generate", 90_000) {
                vm.state.value.takeIf { it.recommendations.isNotEmpty() }
            }
            verify(state.error == null, "error: ${state.error}")
            recommendation = state.recommendations.first()
        }

        step("Save outfit to collection") {
            val vm = stylist ?: throw AssertionError("no stylist vm")
            val rec = recommendation ?: throw AssertionError("no recommendation")
            vm.saveOutfit(rec)
            await("saved outfit") { vm.state.value.takeIf { it.message == "Saved to your collection." } }
        }

        step("Send like feedback") {
            val vm = stylist ?: throw AssertionError("no stylist vm")
            val rec = recommendation ?: throw AssertionError("no recommendation")
            vm.sendFeedback(rec, "like")
            await("feedback") { vm.state.value.takeIf { it.feedback[rec.id] == "like" } }
        }

        step("Swap an item (replace-item)") {
            val vm = stylist ?: throw AssertionError("no stylist vm")
            val rec = recommendation ?: throw AssertionError("no recommendation")
            val slot = rec.outfit.items.firstOrNull()?.slot ?: throw AssertionError("outfit has no items")
            vm.openReplace(rec)
            vm.chooseReplaceSlot(slot)
            val ui = waitFor("replace options") { vm.state.value.replaceUi?.takeIf { it.options.isNotEmpty() } }
            vm.applyReplacement(ui.options.first())
            await("swap applied") {
                vm.state.value.takeIf { it.replaceUi == null && it.message?.startsWith("Swapped in") == true }
            }
        }

        // ---- Outfit detail ---------------------------------------------------
        step("Outfit detail toggles saved") {
            val rec = recommendation ?: throw AssertionError("no recommendation")
            val vm = OutfitDetailViewModel(container)
            vm.load(rec.outfit.id)
            await("outfit detail") { vm.state.value.takeIf { it.outfit != null && !it.loading } }
            vm.toggleSaved()
            await("unsaved") { vm.state.value.takeIf { !it.saving && it.favoriteId == null } }
            vm.toggleSaved()
            await("saved again") { vm.state.value.takeIf { !it.saving && it.favoriteId != null } }
        }

        // ---- Collections -----------------------------------------------------
        step("Collections load + remove favorite") {
            val vm = CollectionsViewModel(container)
            vm.load()
            val state = waitFor("collections") { vm.state.value.takeIf { !it.loading } }
            verify(state.data.favorites.isNotEmpty(), "no favorites")
            val fav = state.data.favorites.first { it.kind == "outfit" }
            vm.removeFavorite(fav.id, fav.outfitId, null)
            await("favorite removed") {
                vm.state.value.takeIf { it.removingFavoriteId == null && it.message == "Removed from your collection." }
            }
        }

        // ---- Try-on ----------------------------------------------------------
        step("Try-on uploads photo, generates, saves + deletes result") {
            val rec = recommendation ?: throw AssertionError("no recommendation")
            val vm = TryOnViewModel(container)
            vm.start(null, null)
            await("try-on start") { vm.state.value.takeIf { !it.loading && it.profile != null } }
            vm.selectOutfit(rec.outfit)
            vm.attachPersonPhoto(writePersonPhoto())
            await("photo uploaded", 90_000) { vm.state.value.takeIf { it.personPath != null } }
            vm.setConsent(true)
            vm.createTryOn()
            val session = waitFor("try-on completed", 150_000) {
                vm.state.value.activeSession?.takeIf { it.status == "completed" || it.status == "failed" }
            }
            verify(session.status == "completed", "status=${session.status} err=${session.errorMessage}")
            val result = session.results.firstOrNull() ?: throw AssertionError("no result image")
            vm.setResultSaved(result.id, true)
            await("result saved") {
                vm.state.value.takeIf { it.activeSession?.results?.any { r -> r.id == result.id && r.isSaved } == true }
            }
            vm.deleteResult(result.id)
            await("result deleted") {
                vm.state.value.takeIf { it.activeSession?.results?.none { r -> r.id == result.id } == true }
            }
        }

        // ---- Profile ---------------------------------------------------------
        var profile: ProfileViewModel? = null
        step("Profile loads with the name I entered") {
            val vm = ProfileViewModel(container)
            profile = vm
            vm.refresh()
            val state = waitFor("profile") { vm.state.value.takeIf { !it.loading && it.profile != null } }
            verify(state.error == null, "error: ${state.error}")
            verify(state.profile!!.displayName == "Lan Test", "display_name was '${state.profile!!.displayName}', expected 'Lan Test'")
            verify(state.meta != null, "no meta")
        }

        step("Profile save (PUT /profile)") {
            val vm = profile ?: throw AssertionError("no profile vm")
            var saved = false
            vm.saveProfile("Lan Updated", "young_adult", "Da Nang", null) { saved = true }
            await("profile saved") { if (saved) true else null }
            verify(vm.state.value.error == null, "error: ${vm.state.value.error}")
            verify(vm.state.value.profile?.displayName == "Lan Updated", "name not updated")
        }

        step("Measurements save") {
            val vm = profile ?: throw AssertionError("no profile vm")
            var saved = false
            vm.saveMeasurements(
                MeasurementsIn(heightCm = 170, weightKg = 56.0, shoeSize = 39.0, preferredFit = "relaxed")
            ) { saved = true }
            await("measurements saved") { if (saved) true else null }
            await("measurements applied") {
                vm.state.value.profile?.measurements?.takeIf { it.heightCm == 170 && it.preferredFit == "relaxed" }
            }
        }

        step("Preferences save") {
            val vm = profile ?: throw AssertionError("no profile vm")
            var saved = false
            vm.savePreferences(
                PreferencesIn(
                    styles = listOf("streetwear"),
                    favoriteColors = listOf("navy"),
                    preferredFormality = 4,
                    comfortPriority = 2,
                    includeCatalog = true,
                )
            ) { saved = true }
            await("preferences saved") { if (saved) true else null }
            await("preferences applied") {
                vm.state.value.profile?.preferences?.takeIf { it.styles == listOf("streetwear") }
            }
        }

        // ---- Sign out, demo mode, delete account ----------------------------
        step("Sign out returns to onboarding") {
            val vm = AppViewModel(container)
            await("ready before sign out") { if (vm.state.value is SessionState.Ready) true else null }
            vm.signOut()
            await("onboarding after sign out") { if (vm.state.value is SessionState.Onboarding) true else null }
        }

        var demoStarted = false
        step("Start demo creates a guest") {
            val vm = OnboardingViewModel(container)
            await("onboarding meta") { vm.state.value.meta }
            vm.useDemo { demoStarted = true }
            await("demo started") { if (demoStarted) true else null }
            verify(container.sessionStore.cachedToken != null, "demo token missing")
        }

        step("Delete my profile (DELETE /auth/me)") {
            val vm = ProfileViewModel(container)
            var deleted = false
            vm.deleteAccount { deleted = true }
            await("account deleted") { if (deleted) true else null }
            verify(vm.state.value.error == null, "error: ${vm.state.value.error}")
        }

        step("App returns to onboarding after account deletion") {
            val vm = AppViewModel(container)
            await("onboarding") { if (vm.state.value is SessionState.Onboarding) true else null }
        }

        // ---- report ----------------------------------------------------------
        println("\n========================================")
        println("PASSED ${total - failures.size} / $total feature checks")
        failures.forEach { (name, detail) -> println("  FAILED: $name :: $detail") }
        println("========================================")
        assertTrue(
            "Feature checks failed:\n" + failures.joinToString("\n") { " - ${it.first}: ${it.second}" },
            failures.isEmpty(),
        )
    }

    /** Real 256x256 PNG; the backend rejects anything smaller for try-on photos. */
    private fun writePersonPhoto(): Uri {
        val file = File(app.cacheDir, "person_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { it.write(png(256, 256)) }
        return Uri.fromFile(file)
    }

    private fun png(width: Int, height: Int): ByteArray {
        val raw = ByteArray(height * (1 + width * 3))
        var p = 0
        for (y in 0 until height) {
            raw[p++] = 0
            for (x in 0 until width) {
                raw[p++] = ((x * 3) % 256).toByte()
                raw[p++] = ((y * 3) % 256).toByte()
                raw[p++] = 180.toByte()
            }
        }
        val compressed = ByteArrayOutputStream().also { out ->
            DeflaterOutputStream(out).use { it.write(raw) }
        }.toByteArray()
        val ihdr = ByteBuffer.allocate(13)
            .putInt(width).putInt(height)
            .put(8.toByte()).put(2.toByte()).put(0.toByte()).put(0.toByte()).put(0.toByte())
            .array()
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
        out.write(chunk("IHDR", ihdr))
        out.write(chunk("IDAT", compressed))
        out.write(chunk("IEND", ByteArray(0)))
        return out.toByteArray()
    }

    private fun chunk(tag: String, data: ByteArray): ByteArray {
        val tagBytes = tag.toByteArray(Charsets.US_ASCII)
        val crc = CRC32().apply { update(tagBytes); update(data) }.value
        val out = ByteArrayOutputStream()
        out.write(ByteBuffer.allocate(4).putInt(data.size).array())
        out.write(tagBytes)
        out.write(data)
        out.write(ByteBuffer.allocate(4).putInt(crc.toInt()).array())
        return out.toByteArray()
    }
}
