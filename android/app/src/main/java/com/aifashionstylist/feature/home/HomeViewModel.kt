package com.aifashionstylist.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifashionstylist.core.di.AppContainer
import com.aifashionstylist.data.model.GenerateRequest
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.data.model.Recommendation
import com.aifashionstylist.data.model.Weather
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val loading: Boolean = false,
    val profile: Profile? = null,
    val weather: Weather? = null,
    val recommendations: List<Recommendation> = emptyList(),
    val notice: String? = null,
    val error: String? = null,
    val stylistError: String? = null,
)

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }

            val profileResult = container.profile.profile()
            val profile = profileResult.getOrNull()
            if (profile == null) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = profileResult.exceptionOrNull()?.message
                            ?: "Could not load your profile.",
                    )
                }
                return@launch
            }

            coroutineScope {
                val weatherDeferred = async {
                    container.weather.current(
                        location = profile.locationName,
                        latitude = profile.latitude,
                        longitude = profile.longitude,
                    )
                }
                val outfitsDeferred = async {
                    container.stylist.generate(
                        GenerateRequest(
                            occasion = "everyday",
                            count = 6,
                            includeCatalog = profile.preferences.includeCatalog,
                        )
                    )
                }

                val weatherResult = weatherDeferred.await()
                val outfitsResult = outfitsDeferred.await()
                val generated = outfitsResult.getOrNull()

                _state.update {
                    it.copy(
                        loading = false,
                        profile = profile,
                        weather = weatherResult.getOrNull(),
                        recommendations = generated?.recommendations ?: emptyList(),
                        notice = generated?.notice,
                        stylistError = outfitsResult.exceptionOrNull()?.message,
                        error = null,
                    )
                }
            }
        }
    }
}
