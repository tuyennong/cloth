package com.aifashionstylist.feature.onboarding

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.core.network.ApiConfig
import com.aifashionstylist.core.network.ApiException
import com.aifashionstylist.data.model.GuestCreateRequest
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.MetaResponse
import com.aifashionstylist.data.model.PreferencesIn
import com.aifashionstylist.data.model.ProfileUpdate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class OnboardingState(
    val step: Int = 0,
    val meta: MetaResponse? = null,
    val displayName: String = "",
    val ageGroup: String = "young_adult",
    val styles: Set<String> = setOf("minimal", "romantic"),
    val favoriteColors: Set<String> = setOf("soft pink", "cream", "lavender"),
    val height: String = "",
    val weight: String = "",
    val chest: String = "",
    val waist: String = "",
    val hips: String = "",
    val shoeSize: String = "",
    val preferredFit: String = "regular",
    val comfortPriority: Int = 3,
    val preferredFormality: Int = 3,
    val includeCatalog: Boolean = true,
    val location: String = "",
    val demoWardrobe: Boolean = true,
    val avatarUri: Uri? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val serverUrl: String = ApiConfig.baseUrl,
    val serverDialogOpen: Boolean = false,
    val serverChecking: Boolean = false,
    val serverMessage: String? = null,
    val serverMessageIsError: Boolean = false,
) {
    val totalSteps: Int get() = 5
    val canContinue: Boolean
        get() = when (step) {
            1 -> ageGroup.isNotBlank()
            2 -> styles.isNotEmpty()
            else -> true
        }
}

class OnboardingViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = container.sessionStore.loadBaseUrl()
            _state.update { it.copy(serverUrl = saved ?: ApiConfig.baseUrl) }
            refreshMeta()
        }
    }

    private suspend fun refreshMeta() {
        container.meta.meta().onSuccess { meta ->
            _state.update {
                it.copy(
                    meta = meta,
                    styles = it.styles.ifEmpty { meta.styles.take(3).toSet() },
                    favoriteColors = it.favoriteColors.ifEmpty { meta.colors.take(3).map { c -> c.name }.toSet() },
                )
            }
        }
    }

    fun openServerDialog() = _state.update {
        it.copy(
            serverDialogOpen = true,
            serverUrl = ApiConfig.baseUrl,
            serverMessage = null,
            serverMessageIsError = false,
        )
    }

    fun closeServerDialog() = _state.update { it.copy(serverDialogOpen = false) }

    fun setServerUrl(value: String) = _state.update { it.copy(serverUrl = value) }

    fun testAndSaveServer() {
        if (_state.value.serverChecking) return
        val normalized = ApiConfig.normalize(_state.value.serverUrl)
        if (normalized == null) {
            _state.update {
                it.copy(
                    serverMessage = "Enter a full address such as http://192.168.1.20:8000/",
                    serverMessageIsError = true,
                )
            }
            return
        }
        val previous = ApiConfig.baseUrl
        ApiConfig.update(normalized)
        _state.update { it.copy(serverChecking = true, serverMessage = null, serverMessageIsError = false) }
        viewModelScope.launch {
            container.meta.meta()
                .onSuccess { meta ->
                    container.sessionStore.setBaseUrl(normalized)
                    _state.update {
                        it.copy(
                            meta = meta,
                            serverUrl = normalized,
                            serverChecking = false,
                            serverDialogOpen = false,
                            serverMessage = null,
                            serverMessageIsError = false,
                            error = null,
                        )
                    }
                }
                .onFailure { failure ->
                    ApiConfig.update(previous)
                    _state.update {
                        it.copy(
                            serverChecking = false,
                            serverMessage = failure.message ?: "Couldn't reach that server. Check the address and try again.",
                            serverMessageIsError = true,
                        )
                    }
                }
        }
    }

    fun setName(value: String) = _state.update { it.copy(displayName = value) }
    fun setAgeGroup(value: String) = _state.update { it.copy(ageGroup = value) }
    fun toggleStyle(value: String) = _state.update {
        it.copy(styles = if (value in it.styles) it.styles - value else it.styles + value)
    }

    fun toggleColor(value: String) = _state.update {
        it.copy(favoriteColors = if (value in it.favoriteColors) it.favoriteColors - value else it.favoriteColors + value)
    }

    fun setHeight(value: String) = _state.update { it.copy(height = value.filterNumeric()) }
    fun setWeight(value: String) = _state.update { it.copy(weight = value.filterDecimal()) }
    fun setChest(value: String) = _state.update { it.copy(chest = value.filterDecimal()) }
    fun setWaist(value: String) = _state.update { it.copy(waist = value.filterDecimal()) }
    fun setHips(value: String) = _state.update { it.copy(hips = value.filterDecimal()) }
    fun setShoeSize(value: String) = _state.update { it.copy(shoeSize = value.filterDecimal()) }
    fun setFit(value: String) = _state.update { it.copy(preferredFit = value) }
    fun setComfort(value: Int) = _state.update { it.copy(comfortPriority = value.coerceIn(1, 5)) }
    fun setFormality(value: Int) = _state.update { it.copy(preferredFormality = value.coerceIn(1, 5)) }
    fun setIncludeCatalog(value: Boolean) = _state.update { it.copy(includeCatalog = value) }
    fun setLocation(value: String) = _state.update { it.copy(location = value) }
    fun setDemoWardrobe(value: Boolean) = _state.update { it.copy(demoWardrobe = value) }
    fun setAvatar(uri: Uri?) = _state.update { it.copy(avatarUri = uri) }
    fun clearError() = _state.update { it.copy(error = null) }

    fun next() = _state.update { it.copy(step = (it.step + 1).coerceAtMost(it.totalSteps - 1)) }

    fun back() = _state.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }

    /** Clears the wizard so a later sign-out starts onboarding from a blank first step. */
    fun reset() = _state.update { current ->
        OnboardingState(meta = current.meta, serverUrl = current.serverUrl)
    }

    fun finish(onFinished: () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            if (!probeServer()) return@launch
            val draft = _state.value
            val request = GuestCreateRequest(
                displayName = draft.displayName.trim().ifBlank { null },
                seedDemo = draft.demoWardrobe,
                ageGroup = draft.ageGroup.ifBlank { null },
                styles = draft.styles.toList().ifEmpty { null },
                favoriteColors = draft.favoriteColors.toList().ifEmpty { null },
                locationName = draft.location.trim().ifBlank { null },
            )
            val created = withTimeoutOrNull(30_000) {
                container.session.createGuest(request)
            }
            if (created == null) {
                showCreateFailure(
                    ApiException(
                        "NETWORK_ERROR",
                        "The ${ApiConfig.display()} server didn't answer in time. Please check the address and try again.",
                    ),
                    "Could not create your profile.",
                )
                return@launch
            }
            if (created.isFailure) {
                showCreateFailure(created.exceptionOrNull(), "Could not create your profile.")
                return@launch
            }

            // The guest now exists. Optional enrichment must not strand the user
            // halfway through onboarding if one call fails.
            applyOptionalSetup(draft)
            reset()
            onFinished()
        }
    }

    fun useDemo(onFinished: () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            if (!probeServer()) return@launch
            val created = withTimeoutOrNull(30_000) {
                container.session.createGuest(GuestCreateRequest(seedDemo = true))
            }
            if (created == null) {
                showCreateFailure(
                    ApiException(
                        "NETWORK_ERROR",
                        "The ${ApiConfig.display()} server didn't answer in time. Please check the address and try again.",
                    ),
                    "Could not start the demo.",
                )
                return@launch
            }
            if (created.isFailure) {
                showCreateFailure(created.exceptionOrNull(), "Could not start the demo.")
                return@launch
            }
            reset()
            onFinished()
        }
    }

    /**
     * Quick reachability check so a wrong server address fails in a few seconds
     * with the server dialog instead of leaving the user on a spinner.
     */
    private suspend fun probeServer(): Boolean {
        val result = withTimeoutOrNull(6_000) { container.meta.meta() }
        if (result != null && result.isSuccess) return true
        val failure = result?.exceptionOrNull() ?: ApiException(
            "NETWORK_ERROR",
            "I can't reach the stylist at ${ApiConfig.display()}. Check that the backend is running and that this phone is on the same Wi-Fi, then try again — or change the server address.",
        )
        showCreateFailure(failure, "Could not reach the stylist.")
        return false
    }

    private fun showCreateFailure(failure: Throwable?, fallback: String) {
        val message = failure?.message ?: fallback
        val network = (failure as? ApiException)?.code == "NETWORK_ERROR"
        _state.update {
            it.copy(
                saving = false,
                error = message,
                serverDialogOpen = network,
                serverMessage = if (network) message else null,
                serverMessageIsError = network,
            )
        }
    }

    private suspend fun applyOptionalSetup(draft: OnboardingState) {
        draft.avatarUri?.let { uri ->
            container.upload.upload(uri, "avatar").onSuccess { upload ->
                container.profile.updateProfile(ProfileUpdate(avatarPath = upload.path))
            }
        }

        container.profile.updatePreferences(
            PreferencesIn(
                styles = draft.styles.toList(),
                favoriteColors = draft.favoriteColors.toList(),
                preferredFormality = draft.preferredFormality,
                comfortPriority = draft.comfortPriority,
                includeCatalog = draft.includeCatalog,
            )
        )

        val measurements = MeasurementsIn(
            heightCm = draft.height.toIntOrNull(),
            weightKg = draft.weight.toDoubleOrNull(),
            chestCm = draft.chest.toDoubleOrNull(),
            waistCm = draft.waist.toDoubleOrNull(),
            hipsCm = draft.hips.toDoubleOrNull(),
            shoeSize = draft.shoeSize.toDoubleOrNull(),
            preferredFit = draft.preferredFit,
        )
        val hasMeasurements = listOf(
            measurements.heightCm,
            measurements.weightKg,
            measurements.chestCm,
            measurements.waistCm,
            measurements.hipsCm,
            measurements.shoeSize,
        ).any { it != null }
        if (hasMeasurements) {
            container.profile.updateMeasurements(measurements)
        }

        if (!draft.demoWardrobe) {
            container.profile.updateProfile(ProfileUpdate(onboardingCompleted = true))
        }
    }
}

private fun String.filterNumeric(): String = filter { it.isDigit() }.take(3)

private fun String.filterDecimal(): String {
    var dotUsed = false
    return buildString {
        for (char in this@filterDecimal) {
            when {
                char.isDigit() -> append(char)
                (char == '.' || char == ',') && !dotUsed -> {
                    append('.')
                    dotUsed = true
                }
            }
        }
    }
}
