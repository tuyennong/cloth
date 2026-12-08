package com.aifashionstylist.feature.wardrobe

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.CategoryOption
import com.aifashionstylist.data.model.ClothingItem
import com.aifashionstylist.data.model.ClothingItemCreate
import com.aifashionstylist.data.model.ClothingItemUpdate
import com.aifashionstylist.util.Vocabulary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemForm(
    val name: String,
    val categorySlug: String,
    val colorName: String,
    val colorHex: String,
    val pattern: String = "solid",
    val seasons: Set<String> = Vocabulary.seasons.toSet(),
    val styleTags: Set<String> = emptySet(),
    val formality: Int = 3,
    val brand: String = "",
    val notes: String = "",
)

data class WardrobeState(
    val loading: Boolean = false,
    val items: List<ClothingItem> = emptyList(),
    val total: Int = 0,
    val categories: List<CategoryOption> = Vocabulary.categories,
    val selectedCategory: String? = null,
    val query: String = "",
    val error: String? = null,
    val message: String? = null,
    val editorOpen: Boolean = false,
    val editingItem: ClothingItem? = null,
    val draftImageUri: Uri? = null,
    val draftImagePath: String? = null,
    val uploadingImage: Boolean = false,
    val saving: Boolean = false,
)

class WardrobeViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(WardrobeState())
    val state: StateFlow<WardrobeState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
    }

    fun load() {
        viewModelScope.launch { fetch() }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            container.meta.meta().onSuccess { meta ->
                if (meta.categories.isNotEmpty()) {
                    _state.update { it.copy(categories = meta.categories) }
                }
            }
        }
    }

    private suspend fun fetch() {
        _state.update { it.copy(loading = true, error = null) }
        val result = container.wardrobe.wardrobe(
            category = _state.value.selectedCategory,
            search = _state.value.query,
        )
        result.fold(
            onSuccess = { list ->
                _state.update {
                    it.copy(loading = false, items = list.items, total = list.total)
                }
            },
            onFailure = { error ->
                _state.update {
                    it.copy(loading = false, error = error.message ?: "Could not load your wardrobe.")
                }
            },
        )
    }

    fun selectCategory(slug: String?) {
        _state.update { it.copy(selectedCategory = slug) }
        load()
    }

    fun setQuery(value: String) {
        _state.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            fetch()
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun openNewItem() = _state.update {
        it.copy(
            editorOpen = true,
            editingItem = null,
            draftImageUri = null,
            draftImagePath = null,
            uploadingImage = false,
        )
    }

    fun openEditor(item: ClothingItem) = _state.update {
        it.copy(
            editorOpen = true,
            editingItem = item,
            draftImageUri = null,
            draftImagePath = null,
            uploadingImage = false,
        )
    }

    fun closeEditor() = _state.update {
        it.copy(
            editorOpen = false,
            editingItem = null,
            draftImageUri = null,
            draftImagePath = null,
            uploadingImage = false,
            saving = false,
        )
    }

    fun attachImage(uri: Uri) {
        _state.update {
            it.copy(
                editorOpen = true,
                draftImageUri = uri,
                draftImagePath = null,
                uploadingImage = true,
                error = null,
            )
        }
        viewModelScope.launch {
            container.wardrobe.uploadImage(uri).fold(
                onSuccess = { upload ->
                    _state.update { it.copy(draftImagePath = upload.path, uploadingImage = false) }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            uploadingImage = false,
                            error = error.message ?: "Could not upload that photo.",
                        )
                    }
                },
            )
        }
    }

    fun saveItem(form: ItemForm) {
        if (form.name.isBlank() || form.categorySlug.isBlank()) {
            _state.update { it.copy(error = "Give the item a name and a category.") }
            return
        }
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }

        viewModelScope.launch {
            val current = _state.value
            val editing = current.editingItem
            val result = if (editing == null) {
                container.wardrobe.createItem(
                    ClothingItemCreate(
                        name = form.name.trim(),
                        categorySlug = form.categorySlug,
                        imagePath = current.draftImagePath,
                        colorName = form.colorName,
                        colorHex = form.colorHex,
                        pattern = form.pattern,
                        seasons = form.seasons.toList(),
                        styleTags = form.styleTags.toList(),
                        formality = form.formality,
                        sourceType = "real",
                        brand = form.brand.trim().ifBlank { null },
                        notes = form.notes.trim().ifBlank { null },
                    )
                )
            } else {
                container.wardrobe.updateItem(
                    editing.id,
                    ClothingItemUpdate(
                        name = form.name.trim(),
                        categorySlug = form.categorySlug,
                        imagePath = current.draftImagePath,
                        colorName = form.colorName,
                        colorHex = form.colorHex,
                        pattern = form.pattern,
                        seasons = form.seasons.toList(),
                        styleTags = form.styleTags.toList(),
                        formality = form.formality,
                        brand = form.brand.trim().ifBlank { null },
                        notes = form.notes.trim().ifBlank { null },
                    )
                )
            }

            result.fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            saving = false,
                            editorOpen = false,
                            editingItem = null,
                            draftImageUri = null,
                            draftImagePath = null,
                            message = if (editing == null) "Added to your wardrobe." else "Wardrobe item updated.",
                        )
                    }
                    fetch()
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(saving = false, error = error.message ?: "Could not save this item.")
                    }
                },
            )
        }
    }

    fun deleteItem(item: ClothingItem) {
        viewModelScope.launch {
            container.wardrobe.deleteItem(item.id).fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            items = it.items.filterNot { row -> row.id == item.id },
                            total = (it.total - 1).coerceAtLeast(0),
                            message = "Item removed.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update { it.copy(error = error.message ?: "Could not remove this item.") }
                },
            )
        }
    }
}
