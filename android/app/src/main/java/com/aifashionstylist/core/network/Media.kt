package com.aifashionstylist.core.network

import com.aifashionstylist.BuildConfig

/**
 * The backend returns short-lived, signed *relative* media URLs
 * (e.g. `/api/v1/media/seed/catalog/cloud-cotton-tee.png?exp=...&sig=...`).
 * Coil needs an absolute URL, so screens call this helper.
 */
fun String?.absoluteMediaUrl(): String? {
    if (this.isNullOrBlank()) return null
    if (startsWith("http://") || startsWith("https://")) return this
    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    return if (startsWith("/")) base + this else "$base/$this"
}
