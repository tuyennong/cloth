package com.aifashionstylist.util

import com.aifashionstylist.data.model.AgeGroupOption
import com.aifashionstylist.data.model.CategoryOption
import com.aifashionstylist.data.model.ColorOption
import com.aifashionstylist.data.model.FormalityLevel
import com.aifashionstylist.data.model.OccasionOption

/**
 * Mirrors `backend/app/core/vocabulary.py`. Used as a friendly fallback when the
 * backend is unreachable so onboarding and pickers still render.
 */
object Vocabulary {

    val styles = listOf(
        "minimal", "classic", "casual", "street", "romantic",
        "sporty", "elegant", "bohemian", "preppy", "edgy",
    )

    val seasons = listOf("spring", "summer", "autumn", "winter")

    val ageGroups = listOf(
        AgeGroupOption("baby", "Baby", "0–5", "A parent or guardian manages the profile"),
        AgeGroupOption("primary_school", "Primary school", "6–10", "Simple visuals, guardian involved"),
        AgeGroupOption("middle_school", "Middle school", "11–14", "Comfortable, age-appropriate styles"),
        AgeGroupOption("high_school", "High school", "15–17", "Trend-aware and age-appropriate"),
        AgeGroupOption("young_adult", "Young adult", "18–30", "Work, study, dating, parties, travel"),
        AgeGroupOption("middle_age", "Middle age", "31–59", "Practical, versatile, occasion-aware"),
        AgeGroupOption("senior", "Senior", "60+", "Readable text, clear controls, comfort"),
    )

    fun ageEmoji(value: String): String = when (value) {
        "baby" -> "👶"
        "primary_school" -> "🎒"
        "middle_school" -> "📚"
        "high_school" -> "🎓"
        "young_adult" -> "🌸"
        "middle_age" -> "🍷"
        "senior" -> "🌿"
        else -> "✨"
    }

    val occasions = listOf(
        OccasionOption("work", "Work", "💼", listOf(3, 4), listOf("classic", "minimal", "elegant")),
        OccasionOption("school", "School", "🎒", listOf(1, 2), listOf("casual", "preppy", "sporty")),
        OccasionOption("date", "Date", "🌷", listOf(3, 4), listOf("romantic", "elegant", "minimal")),
        OccasionOption("party", "Party", "🎉", listOf(4, 5), listOf("elegant", "edgy", "romantic")),
        OccasionOption("travel", "Travel", "✈️", listOf(1, 3), listOf("casual", "sporty", "minimal")),
        OccasionOption("everyday", "Everyday", "☕", listOf(1, 3), listOf("casual", "minimal", "street")),
        OccasionOption("formal", "Formal event", "✨", listOf(5, 5), listOf("elegant", "classic")),
        OccasionOption("sport", "Sport", "🏃", listOf(1, 1), listOf("sporty")),
    )

    fun occasionLabel(value: String): String =
        occasions.firstOrNull { it.value == value }?.label ?: value.capitalized()

    fun occasionEmoji(value: String): String =
        occasions.firstOrNull { it.value == value }?.icon ?: "✨"

    val colors = listOf(
        ColorOption("cream", "#FFF7F2"),
        ColorOption("soft pink", "#FFDDE5"),
        ColorOption("lavender", "#E8DFFF"),
        ColorOption("mint", "#DFF2E7"),
        ColorOption("peach", "#FFE9C9"),
        ColorOption("charcoal", "#393542"),
        ColorOption("white", "#FFFFFF"),
        ColorOption("black", "#1F1E24"),
        ColorOption("beige", "#E8DCCB"),
        ColorOption("denim blue", "#7C9BC4"),
        ColorOption("sage", "#B9CDBA"),
        ColorOption("terracotta", "#C97A5D"),
    )

    val formalityLevels = listOf(
        FormalityLevel(1, "Very casual"),
        FormalityLevel(2, "Casual"),
        FormalityLevel(3, "Smart casual"),
        FormalityLevel(4, "Dressy"),
        FormalityLevel(5, "Formal"),
    )

    val categories = listOf(
        CategoryOption("tops", "Tops", "👕", 10),
        CategoryOption("bottoms", "Bottoms", "👖", 20),
        CategoryOption("dresses", "Dresses", "👗", 30),
        CategoryOption("outerwear", "Outerwear", "🧥", 40, true),
        CategoryOption("shoes", "Shoes", "👟", 50),
        CategoryOption("bags", "Bags", "👜", 60),
        CategoryOption("accessories", "Accessories", "💍", 70),
    )

    fun fitOptions() = listOf("slim", "regular", "relaxed", "oversized")

    fun formalityLabel(value: Int): String =
        formalityLevels.firstOrNull { it.value == value }?.label ?: "Formality $value"
}
