package com.aifashionstylist.feature.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.MetaResponse
import com.aifashionstylist.data.model.PreferencesIn
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.data.model.ProfileUpdate
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val loading: Boolean = true,
    val profile: Profile? = null,
    val meta: MetaResponse? = null,
    val counts: Map<String, Int> = emptyMap(),
    val saving: Boolean = false,
    val deleting: Boolean = false,
    val error: String? = null,
    val message: String? = null,
)

class ProfileViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private var loaded = false

    fun load() {
        if (loaded) return
        loaded = true
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            coroutineScope {
                val profileDeferred = async { container.profile.profile() }
                val collectionsDeferred = async { container.collections.collections() }
                val metaDeferred = async { container.meta.meta() }
                val profileResult = profileDeferred.await()
                val collectionsResult = collectionsDeferred.await()
                val metaResult = metaDeferred.await()
                _state.update {
                    it.copy(
                        loading = false,
                        profile = profileResult.getOrNull() ?: it.profile,
                        counts = collectionsResult.getOrNull()?.counts ?: it.counts,
                        meta = metaResult.getOrNull() ?: it.meta,
                        error = profileResult.exceptionOrNull()?.message
                            ?: collectionsResult.exceptionOrNull()?.message,
                    )
                }
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun saveProfile(
        displayName: String,
        ageGroup: String,
        location: String,
        avatarUri: Uri?,
        onSaved: () -> Unit,
    ) {
        if (_state.value.saving) return
        if (displayName.isBlank()) {
            _state.update { it.copy(error = "Add a name for your profile.") }
            return
        }
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val avatarPath = avatarUri?.let { uri ->
                container.upload.upload(uri, "avatar").fold(
                    onSuccess = { it.path },
                    onFailure = { error ->
                        _state.update {
                            it.copy(
                                saving = false,
                                error = error.message ?: "Could not upload that photo.",
                            )
                        }
                        return@launch
                    },
                )
            }
            container.profile.updateProfile(
                ProfileUpdate(
                    displayName = displayName.trim(),
                    ageGroup = ageGroup,
                    avatarPath = avatarPath,
                    locationName = location.trim(),
                )
            ).fold(
                onSuccess = { profile ->
                    _state.update {
                        it.copy(
                            saving = false,
                            profile = profile,
                            message = "Profile updated.",
                        )
                    }
                    onSaved()
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            saving = false,
                            error = error.message ?: "Could not update your profile.",
                        )
                    }
                },
            )
        }
    }

    fun saveMeasurements(measurements: MeasurementsIn, onSaved: () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            container.profile.updateMeasurements(measurements).fold(
                onSuccess = {
                    refresh()
                    _state.update {
                        it.copy(saving = false, message = "Fit details saved.")
                    }
                    onSaved()
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            saving = false,
                            error = error.message ?: "Could not save your measurements.",
                        )
                    }
                },
            )
        }
    }

    fun savePreferences(preferences: PreferencesIn, onSaved: () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            container.profile.updatePreferences(preferences).fold(
                onSuccess = {
                    refresh()
                    _state.update {
                        it.copy(saving = false, message = "Style preferences updated.")
                    }
                    onSaved()
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            saving = false,
                            error = error.message ?: "Could not update preferences.",
                        )
                    }
                },
            )
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        if (_state.value.deleting) return
        _state.update { it.copy(deleting = true, error = null) }
        viewModelScope.launch {
            container.session.deleteAccount().fold(
                onSuccess = {
                    _state.update { it.copy(deleting = false) }
                    onDeleted()
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            deleting = false,
                            error = error.message ?: "Could not delete your profile.",
                        )
                    }
                },
            )
        }
    }
}
