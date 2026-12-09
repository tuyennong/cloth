package com.aifashionstylist.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.CatalogItem
import com.aifashionstylist.data.model.CategoryOption
import com.aifashionstylist.util.Vocabulary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogState(
    val loading: Boolean = false,
    val items: List<CatalogItem> = emptyList(),
    val total: Int = 0,
    val query: String = "",
    val categories: List<CategoryOption> = Vocabulary.categories,
    val selectedCategory: String? = null,
    val savedIds: Set<String> = emptySet(),
    val savingId: String? = null,
    val selected: CatalogItem? = null,
    val error: String? = null,
    val message: String? = null,
)

class CatalogViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(CatalogState())
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            container.meta.meta().onSuccess { meta ->
                if (meta.categories.isNotEmpty()) {
                    _state.update { it.copy(categories = meta.categories) }
                }
            }
        }
        viewModelScope.launch {
            container.wardrobe.wardrobe().onSuccess { wardrobe ->
                val saved = wardrobe.items.mapNotNull { it.catalogItemId }.toSet()
                if (saved.isNotEmpty()) {
                    _state.update { it.copy(savedIds = it.savedIds + saved) }
                }
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch { fetch() }
    }

    private suspend fun fetch() {
        _state.update { it.copy(loading = true, error = null) }
        container.catalog.search(
            query = _state.value.query,
            category = _state.value.selectedCategory,
        ).fold(
            onSuccess = { result ->
                _state.update {
                    it.copy(loading = false, items = result.items, total = result.total)
                }
            },
            onFailure = { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Could not load the catalog.",
                    )
                }
            },
        )
    }

    fun setQuery(value: String) {
        _state.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            fetch()
        }
    }

    fun selectCategory(slug: String?) {
        _state.update { it.copy(selectedCategory = slug) }
        load()
    }

    fun select(item: CatalogItem) = _state.update { it.copy(selected = item) }

    fun clearSelection() = _state.update { it.copy(selected = null) }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun save(item: CatalogItem) {
        if (item.id in _state.value.savedIds || _state.value.savingId != null) return
        _state.update { it.copy(savingId = item.id, error = null) }
        viewModelScope.launch {
            container.wardrobe.saveCatalogItem(item.id).fold(
                onSuccess = {
                    _state.update { current ->
                        current.copy(
                            savingId = null,
                            savedIds = current.savedIds + item.id,
                            message = "${item.title} was added to your wardrobe.",
                            selected = current.selected?.takeIf { it.id != item.id },
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            savingId = null,
                            error = error.message ?: "Could not save this catalog item.",
                        )
                    }
                },
            )
        }
    }
}
