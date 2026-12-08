package com.aifashionstylist.feature.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.CollectionResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionsState(
    val loading: Boolean = true,
    val data: CollectionResponse = CollectionResponse(),
    val removingFavoriteId: String? = null,
    val error: String? = null,
    val message: String? = null,
)

class CollectionsViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(CollectionsState())
    val state: StateFlow<CollectionsState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            container.collections.collections().fold(
                onSuccess = { data ->
                    _state.update { it.copy(loading = false, data = data) }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = error.message ?: "Could not load your collections.",
                        )
                    }
                },
            )
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun removeFavorite(favoriteId: String, removedOutfitId: String?, removedTryOnId: String?) {
        if (_state.value.removingFavoriteId != null) return
        _state.update { it.copy(removingFavoriteId = favoriteId, error = null) }
        viewModelScope.launch {
            container.collections.removeFavorite(favoriteId).fold(
                onSuccess = {
                    _state.update { current ->
                        current.copy(
                            removingFavoriteId = null,
                            data = current.data.copy(
                                savedOutfits = current.data.savedOutfits.filterNot { it.id == removedOutfitId },
                                tryonResults = current.data.tryonResults.filterNot { it.resultId == removedTryOnId },
                                favorites = current.data.favorites.filterNot { it.id == favoriteId },
                                counts = mapOf(
                                    "outfits" to current.data.savedOutfits.count { it.id != removedOutfitId },
                                    "tryon_results" to current.data.tryonResults.count { it.resultId != removedTryOnId },
                                    "favorites" to current.data.favorites.count { it.id != favoriteId },
                                ),
                            ),
                            message = "Removed from your collection.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            removingFavoriteId = null,
                            error = error.message ?: "Could not remove that item.",
                        )
                    }
                },
            )
        }
    }
}
