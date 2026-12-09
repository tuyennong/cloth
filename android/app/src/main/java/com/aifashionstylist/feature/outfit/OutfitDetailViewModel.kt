package com.aifashionstylist.feature.outfit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.Outfit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OutfitDetailState(
    val loading: Boolean = true,
    val outfit: Outfit? = null,
    val favoriteId: String? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val message: String? = null,
)

class OutfitDetailViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(OutfitDetailState())
    val state: StateFlow<OutfitDetailState> = _state.asStateFlow()

    private var loadedId: String? = null

    fun load(outfitId: String) {
        if (loadedId == outfitId) return
        loadedId = outfitId
        val cached = container.intents.outfit(outfitId)
        // Keep loading=true even with a cached outfit so the save toggle cannot
        // act before the current favorite state has been fetched.
        _state.update { it.copy(outfit = cached, loading = true) }
        viewModelScope.launch {
            val outfitsResult = container.stylist.outfits(48)
            val collectionResult = container.collections.collections()
            val outfit = outfitsResult.getOrNull()?.outfits?.firstOrNull { it.id == outfitId }
                ?: _state.value.outfit
            val favoriteId = collectionResult.getOrNull()?.favorites
                ?.firstOrNull { it.kind == "outfit" && it.outfitId == outfitId }
                ?.id
            if (outfit != null) {
                container.intents.cacheOutfits(listOf(outfit))
            }
            _state.update {
                it.copy(
                    loading = false,
                    outfit = outfit,
                    favoriteId = favoriteId,
                    error = if (outfit == null) {
                        outfitsResult.exceptionOrNull()?.message ?: "That outfit could not be found."
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun toggleSaved() {
        val current = _state.value
        val outfit = current.outfit ?: return
        if (current.saving || current.loading) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            if (current.favoriteId != null) {
                container.collections.removeFavorite(current.favoriteId).fold(
                    onSuccess = {
                        val updated = outfit.copy(isSaved = false)
                        container.intents.cacheOutfits(listOf(updated))
                        _state.update {
                            it.copy(
                                saving = false,
                                outfit = updated,
                                favoriteId = null,
                                message = "Removed from saved looks.",
                            )
                        }
                    },
                    onFailure = { error ->
                        _state.update {
                            it.copy(
                                saving = false,
                                error = error.message ?: "Could not update this look.",
                            )
                        }
                    },
                )
            } else {
                container.collections.addOutfitFavorite(outfit.id).fold(
                    onSuccess = { favorite ->
                        val updated = outfit.copy(isSaved = true)
                        container.intents.cacheOutfits(listOf(updated))
                        _state.update {
                            it.copy(
                                saving = false,
                                outfit = updated,
                                favoriteId = favorite.id,
                                message = "Saved to your collection.",
                            )
                        }
                    },
                    onFailure = { error ->
                        _state.update {
                            it.copy(
                                saving = false,
                                error = error.message ?: "Could not save this look.",
                            )
                        }
                    },
                )
            }
        }
    }
}
