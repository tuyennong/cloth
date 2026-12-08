package com.aifashionstylist.feature.stylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.CategoryOption
import com.aifashionstylist.data.model.GenerateContext
import com.aifashionstylist.data.model.GenerateRequest
import com.aifashionstylist.data.model.OccasionOption
import com.aifashionstylist.data.model.Recommendation
import com.aifashionstylist.data.model.ReplaceItemRequest
import com.aifashionstylist.data.model.ReplaceOption
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.plannedTimeIso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReplaceUi(
    val recommendation: Recommendation,
    val slot: String? = null,
    val options: List<ReplaceOption> = emptyList(),
    val loading: Boolean = false,
    val applyingItemId: String? = null,
    val error: String? = null,
)

data class StylistState(
    val generating: Boolean = false,
    val occasion: String = "everyday",
    val style: String? = null,
    val formality: Int = 3,
    val plannedHours: Int = 0,
    val includeCatalog: Boolean = false,
    val count: Int = 6,
    val occasions: List<OccasionOption> = Vocabulary.occasions,
    val styles: List<String> = Vocabulary.styles,
    val formalityLevels: List<com.aifashionstylist.data.model.FormalityLevel> = Vocabulary.formalityLevels,
    val recommendations: List<Recommendation> = emptyList(),
    val context: GenerateContext? = null,
    val notice: String? = null,
    val disclaimer: String? = null,
    val feedback: Map<String, String> = emptyMap(),
    val replaceUi: ReplaceUi? = null,
    val error: String? = null,
    val message: String? = null,
)

class StylistViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(StylistState())
    val state: StateFlow<StylistState> = _state.asStateFlow()

    private var started = false

    fun start(initialOccasion: String?) {
        if (started) return
        started = true
        viewModelScope.launch {
            loadMeta()
            val profile = container.profile.profile().getOrNull()
            if (profile != null) {
                _state.update {
                    it.copy(
                        occasion = initialOccasion ?: it.occasion,
                        style = it.style ?: profile.preferences.styles.firstOrNull(),
                        formality = it.formality.takeIf { value -> value != 3 }
                            ?: profile.preferences.preferredFormality,
                        includeCatalog = profile.preferences.includeCatalog,
                    )
                }
            } else if (initialOccasion != null) {
                _state.update { it.copy(occasion = initialOccasion) }
            }
            generate()
        }
    }

    private suspend fun loadMeta() {
        container.meta.meta().onSuccess { meta ->
            _state.update {
                it.copy(
                    occasions = meta.occasions.ifEmpty { Vocabulary.occasions },
                    styles = meta.styles.ifEmpty { Vocabulary.styles },
                    formalityLevels = meta.formalityLevels.ifEmpty { Vocabulary.formalityLevels },
                )
            }
        }
    }

    fun setOccasion(value: String) = _state.update { it.copy(occasion = value) }
    fun setStyle(value: String?) = _state.update { it.copy(style = value) }
    fun setFormality(value: Int) = _state.update { it.copy(formality = value.coerceIn(1, 5)) }
    fun setPlannedHours(value: Int) = _state.update { it.copy(plannedHours = value) }
    fun setIncludeCatalog(value: Boolean) = _state.update { it.copy(includeCatalog = value) }
    fun setCount(value: Int) = _state.update { it.copy(count = value.coerceIn(5, 10)) }
    fun clearMessage() = _state.update { it.copy(message = null) }

    fun generate() {
        if (_state.value.generating) return
        _state.update { it.copy(generating = true, error = null, notice = null) }
        viewModelScope.launch {
            val current = _state.value
            val request = GenerateRequest(
                occasion = current.occasion,
                style = current.style,
                formality = current.formality,
                plannedTime = current.plannedHours.takeIf { it > 0 }?.let { plannedTimeIso(it) },
                includeCatalog = current.includeCatalog,
                count = current.count,
            )
            container.stylist.generate(request).fold(
                onSuccess = { response ->
                    _state.update {
                        it.copy(
                            generating = false,
                            recommendations = response.recommendations,
                            context = response.context,
                            notice = response.notice,
                            disclaimer = response.disclaimer,
                            error = null,
                            feedback = emptyMap(),
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            generating = false,
                            error = error.message ?: "Could not create outfits right now.",
                        )
                    }
                },
            )
        }
    }

    fun saveOutfit(recommendation: Recommendation) {
        val outfit = recommendation.outfit
        if (outfit.isSaved) return
        viewModelScope.launch {
            container.collections.addOutfitFavorite(outfit.id).fold(
                onSuccess = {
                    val saved = outfit.copy(isSaved = true)
                    container.intents.cacheOutfits(listOf(saved))
                    _state.update { current ->
                        current.copy(
                            recommendations = current.recommendations.map { rec ->
                                if (rec.id == recommendation.id) rec.copy(outfit = saved) else rec
                            },
                            message = "Saved to your collection.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(error = error.message ?: "Could not save that outfit.")
                    }
                },
            )
        }
    }

    fun sendFeedback(recommendation: Recommendation, value: String) {
        val existing = _state.value.feedback[recommendation.id]
        val next = if (existing == value) null else value
        if (next == null) return
        _state.update {
            it.copy(
                feedback = it.feedback + (recommendation.id to next),
                message = if (next == "like") "Noted — more looks like this." else "Noted — fewer looks like this.",
            )
        }
        viewModelScope.launch {
            container.stylist.feedback(recommendation.id, next).onFailure { error ->
                _state.update {
                    it.copy(
                        feedback = it.feedback - recommendation.id,
                        error = error.message ?: "Could not send feedback.",
                    )
                }
            }
        }
    }

    fun openReplace(recommendation: Recommendation) = _state.update {
        it.copy(replaceUi = ReplaceUi(recommendation = recommendation))
    }

    fun closeReplace() = _state.update { it.copy(replaceUi = null) }

    fun chooseReplaceSlot(slot: String) {
        val ui = _state.value.replaceUi ?: return
        if (ui.loading) return
        _state.update { it.copy(replaceUi = ui.copy(slot = slot, options = emptyList(), loading = true, error = null)) }
        viewModelScope.launch {
            container.stylist.replaceItem(
                ReplaceItemRequest(
                    recommendationId = ui.recommendation.id,
                    slot = slot,
                    includeCatalog = _state.value.includeCatalog,
                    limit = 8,
                )
            ).fold(
                onSuccess = { response ->
                    _state.update { current ->
                        val currentUi = current.replaceUi ?: return@update current
                        current.copy(
                            replaceUi = currentUi.copy(
                                slot = slot,
                                options = response.options,
                                loading = false,
                                error = null,
                            )
                        )
                    }
                },
                onFailure = { error ->
                    _state.update { current ->
                        val currentUi = current.replaceUi ?: return@update current
                        current.copy(
                            replaceUi = currentUi.copy(
                                loading = false,
                                error = error.message ?: "Could not find alternatives.",
                            )
                        )
                    }
                },
            )
        }
    }

    fun applyReplacement(option: ReplaceOption) {
        val ui = _state.value.replaceUi ?: return
        val slot = ui.slot ?: return
        if (ui.applyingItemId != null) return
        _state.update { it.copy(replaceUi = ui.copy(applyingItemId = option.item.id, error = null)) }
        viewModelScope.launch {
            container.stylist.replaceItem(
                ReplaceItemRequest(
                    recommendationId = ui.recommendation.id,
                    slot = slot,
                    includeCatalog = _state.value.includeCatalog,
                    replacementItemId = option.item.id,
                )
            ).fold(
                onSuccess = { response ->
                    val updated = response.updatedOutfit
                    _state.update { current ->
                        current.copy(
                            replaceUi = null,
                            recommendations = if (updated == null) {
                                current.recommendations
                            } else {
                                current.recommendations.map { rec ->
                                    if (rec.id == ui.recommendation.id) rec.copy(outfit = updated) else rec
                                }
                            },
                            message = "Swapped in ${option.item.name}.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update { current ->
                        val currentUi = current.replaceUi ?: return@update current
                        current.copy(
                            replaceUi = currentUi.copy(
                                applyingItemId = null,
                                error = error.message ?: "Could not apply that swap.",
                            )
                        )
                    }
                },
            )
        }
    }
}
