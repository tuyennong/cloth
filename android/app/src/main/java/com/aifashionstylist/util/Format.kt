package com.aifashionstylist.util

import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val clockFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dayFormatter = DateTimeFormatter.ofPattern("EEE")

fun parseIso(value: String?): LocalDateTime? {
    if (value.isNullOrBlank()) return null
    return runCatching { LocalDateTime.parse(value) }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(value).toLocalDateTime() }.getOrNull()
}

fun String?.hourLabel(): String {
    val parsed = parseIso(this) ?: return "—"
    return parsed.format(clockFormatter)
}

fun String?.dayLabel(): String {
    val parsed = parseIso(this) ?: return ""
    return parsed.format(dayFormatter)
}

fun Double?.degrees(): String = this?.let { "${it.roundToInt()}°" } ?: "—"

fun Double?.temperature(celsius: Boolean = true): String {
    if (this == null) return "—"
    val unit = if (celsius) "°C" else "°F"
    return "${roundToInt()}$unit"
}

fun Double?.price(currency: String = "USD"): String? {
    if (this == null) return null
    val symbol = when (currency.uppercase()) {
        "USD" -> "$"
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$currency "
    }
    return "$symbol${"%.2f".format(this)}"
}

fun String.capitalized(): String =
    split(" ", "_", "-").filter { it.isNotBlank() }.joinToString(" ") { word ->
        word.replaceFirstChar { char -> char.uppercase() }
    }

fun String?.weatherEmoji(isDay: Boolean = true): String = when (this?.lowercase()) {
    "clear", "sunny" -> if (isDay) "☀️" else "🌙"
    "clouds", "cloudy", "partly_cloudy" -> "⛅"
    "rain", "showers", "drizzle" -> "🌧️"
    "thunderstorm", "storm" -> "⛈️"
    "snow" -> "❄️"
    "mist", "fog", "haze" -> "🌫️"
    "wind", "windy" -> "💨"
    else -> if (isDay) "🌤️" else "🌙"
}

fun String.initials(): String {
    val parts = trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "✨"
        parts.size == 1 -> parts.first().take(1).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}

fun String?.orDash(): String = if (this.isNullOrBlank()) "—" else this

/** Builds a local ISO timestamp for the backend's planned_time query/body. */
fun plannedTimeIso(hoursFromNow: Int): String =
    LocalDateTime.now().plusHours(hoursFromNow.toLong()).withSecond(0).withNano(0).toString()
