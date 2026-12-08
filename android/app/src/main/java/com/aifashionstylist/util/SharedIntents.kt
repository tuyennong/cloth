package com.aifashionstylist.util

import com.aifashionstylist.data.model.Outfit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

data class StylistFilter(val occasion: String? = null)

data class TryOnTarget(val outfitId: String? = null, val outfitName: String? = null)

/**
 * Small in-memory event bus shared between tabs. It lets Home request a Stylist
 * generation or a Try-On run, and lets outfit cards resolve without re-fetching.
 */
class SharedIntents {

    private val _stylistFilter = MutableStateFlow<StylistFilter?>(null)
    val stylistFilter: StateFlow<StylistFilter?> = _stylistFilter.asStateFlow()

    fun requestStylist(occasion: String?) {
        _stylistFilter.value = StylistFilter(occasion)
    }

    fun consumeStylistFilter(): StylistFilter? = _stylistFilter.getAndUpdate { null }

    private val _tryOnTarget = MutableStateFlow<TryOnTarget?>(null)
    val tryOnTarget: StateFlow<TryOnTarget?> = _tryOnTarget.asStateFlow()

    fun requestTryOn(target: TryOnTarget) {
        _tryOnTarget.value = target
    }

    fun consumeTryOnTarget(): TryOnTarget? = _tryOnTarget.getAndUpdate { null }

    private val _cachedOutfits = MutableStateFlow<Map<String, Outfit>>(emptyMap())
    val cachedOutfits: StateFlow<Map<String, Outfit>> = _cachedOutfits.asStateFlow()

    fun cacheOutfits(outfits: Iterable<Outfit>) {
        _cachedOutfits.update { current ->
            current + outfits.filter { it.id.isNotBlank() }.associateBy { it.id }
        }
    }

    fun outfit(id: String): Outfit? = _cachedOutfits.value[id]
}
