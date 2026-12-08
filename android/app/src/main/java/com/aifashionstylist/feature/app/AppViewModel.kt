package com.aifashionstylist.feature.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.core.network.ApiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object Onboarding : SessionState
    data object Ready : SessionState
    data class Failed(val message: String) : SessionState
}

class AppViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        restore()
    }

    fun restore() {
        viewModelScope.launch {
            _state.value = SessionState.Loading
            container.sessionStore.loadBaseUrl()
            val token = container.sessionStore.loadToken()
            if (token.isNullOrBlank()) {
                _state.value = SessionState.Onboarding
                return@launch
            }
            val result = container.session.restore()
            val user = result.getOrNull()
            if (user != null) {
                _state.value = SessionState.Ready
                return@launch
            }
            val error = result.exceptionOrNull()
            val code = (error as? ApiException)?.code
            if (code == "UNAUTHENTICATED" || code == "INVALID_SESSION") {
                container.sessionStore.clear()
                _state.value = SessionState.Onboarding
            } else {
                _state.value = SessionState.Failed(
                    error?.message ?: "The stylist is taking a moment. Please try again."
                )
            }
        }
    }

    fun onOnboardingFinished() {
        restore()
    }

    fun signOut() {
        viewModelScope.launch {
            container.session.logout()
            _state.value = SessionState.Onboarding
        }
    }

    fun resetSession() {
        viewModelScope.launch {
            container.sessionStore.clear()
            _state.value = SessionState.Onboarding
        }
    }
}
