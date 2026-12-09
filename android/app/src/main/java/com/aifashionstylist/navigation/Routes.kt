package com.aifashionstylist.navigation

import android.net.Uri

object Routes {
    const val Home = "home"
    const val Wardrobe = "wardrobe"
    const val Stylist = "stylist?occasion={occasion}"
    const val TryOn = "tryon?outfitId={outfitId}&outfitName={outfitName}"
    const val Profile = "profile"
    const val Catalog = "catalog"
    const val Collections = "collections?tab={tab}"
    const val OutfitDetail = "outfit/{outfitId}"

    fun collections(tab: Int = 0): String = "collections?tab=$tab"

    val mainTabs = setOf(Home, Wardrobe, Stylist, TryOn, Profile)

    fun stylist(occasion: String? = null): String =
        if (occasion.isNullOrBlank()) "stylist" else "stylist?occasion=${Uri.encode(occasion)}"

    fun tryOn(outfitId: String? = null, outfitName: String? = null): String =
        if (outfitId.isNullOrBlank()) {
            "tryon"
        } else {
            "tryon?outfitId=${Uri.encode(outfitId)}&outfitName=${Uri.encode(outfitName.orEmpty())}"
        }

    fun outfit(outfitId: String): String = "outfit/${Uri.encode(outfitId)}"
}
