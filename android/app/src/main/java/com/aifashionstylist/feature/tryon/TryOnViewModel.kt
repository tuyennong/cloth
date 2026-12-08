package com.aifashionstylist.feature.tryon

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.Outfit
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.data.model.TryOnCreateRequest
import com.aifashionstylist.data.model.TryOnSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TryOnState(
    val loading: Boolean = true,
    val profile: Profile? = null,
    val outfits: List<Outfit> = emptyList(),
    val sessions: List<TryOnSession> = emptyList(),
    val selectedOutfit: Outfit? = null,
    val personUri: Uri? = null,
    val personPath: String? = null,
    val personPreviewUrl: String? = null,
    val uploadingPhoto: Boolean = false,
    val consent: Boolean = false,
    val creating: Boolean = false,
    val polling: Boolean = false,
    val activeSession: TryOnSession? = null,
    val error: String? = null,
    val message: String? = null,
)

class TryOnViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(TryOnState())
    val state: StateFlow<TryOnState> = _state.asStateFlow()

    private var started = false
    private var pollJob: Job? = null

    fun start(initialOutfitId: String?, initialOutfitName: String?) {
        if (started) return
        started = true
        viewModelScope.launch {
            val profile = container.profile.profile().getOrNull()
            val initial = initialOutfitId?.let { id ->
                container.intents.outfit(id)
                    ?: Outfit(id = id, name = initialOutfitName ?: "Your look")
            }

            val demoPath = profile?.avatarPath?.takeIf { it.startsWith("person/") }
            _state.update {
                it.copy(
                    profile = profile,
                    selectedOutfit = initial,
                    personPath = demoPath,
                    personPreviewUrl = if (demoPath != null) profile?.avatarUrl else null,
                )
            }
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val outfitsResult = container.stylist.outfits(24)
            val sessionsResult = container.tryOn.sessions(20)
            _state.update { current ->
                val freshOutfits = outfitsResult.getOrNull()?.outfits ?: current.outfits
                val selected = current.selectedOutfit
                current.copy(
                    loading = false,
                    outfits = freshOutfits,
                    sessions = sessionsResult.getOrNull()?.sessions ?: current.sessions,
                    selectedOutfit = selected ?: freshOutfits.firstOrNull(),
                    error = outfitsResult.exceptionOrNull()?.message
                        ?: sessionsResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun selectOutfit(outfit: Outfit) = _state.update { it.copy(selectedOutfit = outfit) }

    fun setConsent(value: Boolean) = _state.update { it.copy(consent = value) }

    fun attachPersonPhoto(uri: Uri) {
        if (_state.value.uploadingPhoto) return
        _state.update { it.copy(personUri = uri, uploadingPhoto = true, error = null) }
        viewModelScope.launch {
            container.tryOn.uploadPersonPhoto(uri).fold(
                onSuccess = { upload ->
                    _state.update {
                        it.copy(
                            uploadingPhoto = false,
                            personPath = upload.path,
                            personPreviewUrl = upload.imageUrl,
                            message = "Photo ready for your private try-on.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            uploadingPhoto = false,
                            error = error.message ?: "Could not upload that photo.",
                        )
                    }
                },
            )
        }
    }

    fun createTryOn() {
        val current = _state.value
        if (current.creating) return
        val outfit = current.selectedOutfit
        val photo = current.personPath
        if (outfit == null) {
            _state.update { it.copy(error = "Pick an outfit first.") }
            return
        }
        if (photo == null) {
            _state.update { it.copy(error = "Upload a personal photo before starting a try-on.") }
            return
        }
        if (!current.consent) {
            _state.update { it.copy(error = "Please agree to the photo consent to continue.") }
            return
        }

        _state.update { it.copy(creating = true, error = null, activeSession = null) }
        viewModelScope.launch {
            container.tryOn.createSession(
                TryOnCreateRequest(
                    outfitId = outfit.id,
                    personImagePath = photo,
                    consent = true,
                )
            ).fold(
                onSuccess = { session ->
                    _state.update {
                        it.copy(
                            creating = false,
                            activeSession = session,
                            sessions = listOf(session) + it.sessions.filterNot { row -> row.id == session.id },
                            message = statusMessage(session.status),
                        )
                    }
                    when (session.status) {
                        "queued", "processing", "validating" -> pollSession(session.id)
                        "failed" -> _state.update {
                            it.copy(error = session.errorMessage ?: "The preview could not be generated.")
                        }
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            creating = false,
                            error = error.message ?: "Could not start the try-on.",
                        )
                    }
                },
            )
        }
    }

    fun openSession(session: TryOnSession) {
        _state.update { it.copy(activeSession = session, error = null, message = statusMessage(session.status)) }
        if (session.status in setOf("queued", "processing", "validating")) {
            pollSession(session.id)
        }
    }

    fun closeActive() {
        pollJob?.cancel()
        _state.update { it.copy(activeSession = null, polling = false) }
    }

    private fun pollSession(sessionId: String) {
        pollJob?.cancel()
        _state.update { it.copy(polling = true) }
        pollJob = viewModelScope.launch {
            var attempts = 0
            while (attempts < 80) {
                attempts++
                delay(1500)
                val result = container.tryOn.session(sessionId)
                if (result.isFailure) {
                    _state.update {
                        it.copy(
                            polling = false,
                            error = result.exceptionOrNull()?.message
                                ?: "Lost track of that try-on. Pull to refresh.",
                        )
                    }
                    return@launch
                }
                val session = result.getOrThrow()
                _state.update { current ->
                    current.copy(
                        polling = session.status in setOf("queued", "processing", "validating"),
                        activeSession = current.activeSession?.takeIf { it.id == session.id }?.let { session }
                            ?: current.activeSession,
                        sessions = current.sessions.map { row -> if (row.id == session.id) session else row },
                        message = if (session.status == "completed") "Your preview is ready ✨" else current.message,
                        error = if (session.status == "failed") {
                            session.errorMessage ?: "The preview could not be generated."
                        } else {
                            current.error
                        },
                    )
                }
                if (session.status == "completed" || session.status == "failed") return@launch
            }
            _state.update {
                it.copy(
                    polling = false,
                    error = "This try-on is taking longer than usual. Check the history again in a moment.",
                )
            }
        }
    }

    fun setResultSaved(resultId: String, saved: Boolean) {
        viewModelScope.launch {
            container.tryOn.saveResult(resultId, saved).fold(
                onSuccess = {
                    _state.update { current ->
                        current.copy(
                            activeSession = current.activeSession?.copy(
                                results = current.activeSession.results.map { result ->
                                    if (result.id == resultId) result.copy(isSaved = saved) else result
                                }
                            ),
                            sessions = current.sessions.map { session ->
                                session.copy(
                                    results = session.results.map { result ->
                                        if (result.id == resultId) result.copy(isSaved = saved) else result
                                    }
                                )
                            },
                            message = if (saved) "Preview saved." else "Preview removed from saved items.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update { it.copy(error = error.message ?: "Could not update that preview.") }
                },
            )
        }
    }

    fun deleteResult(resultId: String) {
        viewModelScope.launch {
            container.tryOn.deleteResult(resultId).fold(
                onSuccess = {
                    _state.update { current ->
                        current.copy(
                            activeSession = current.activeSession?.copy(
                                results = current.activeSession.results.filterNot { it.id == resultId }
                            ),
                            sessions = current.sessions.map { session ->
                                session.copy(results = session.results.filterNot { it.id == resultId })
                            },
                            message = "Preview deleted.",
                        )
                    }
                },
                onFailure = { error ->
                    _state.update { it.copy(error = error.message ?: "Could not delete that preview.") }
                },
            )
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }

    companion object {
        fun statusMessage(status: String): String = when (status) {
            "queued" -> "Waiting in the generation queue…"
            "validating" -> "Checking your photo…"
            "processing" -> "Styling your preview…"
            "completed" -> "Your preview is ready ✨"
            "failed" -> "Generation failed."
            else -> status
        }
    }
}
