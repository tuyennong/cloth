package com.aifashionstylist.feature.stylist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aifashionstylist.core.ui.LocalAppContainer
import com.aifashionstylist.core.ui.components.EmptyPane
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.ScoreBar
import com.aifashionstylist.core.ui.components.ScreenHeader
import com.aifashionstylist.core.ui.components.SecondaryAction
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.Lavender
import com.aifashionstylist.core.ui.theme.Peach
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.data.model.Recommendation
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import com.aifashionstylist.util.degrees
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StylistScreen(
    initialOccasion: String? = null,
    onTryOn: (String, String) -> Unit,
    onOpenOutfit: (String) -> Unit,
    onOpenWardrobe: () -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: StylistViewModel = viewModel(
        factory = viewModelFactory { initializer { StylistViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.start(initialOccasion) }

    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3000)
            viewModel.clearMessage()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                title = "AI Stylist",
                subtitle = "Five to ten looks, built around your day",
            )
        }

        item {
            StylistControls(
                state = state,
                onOccasion = viewModel::setOccasion,
                onStyle = viewModel::setStyle,
                onFormality = viewModel::setFormality,
                onPlannedHours = viewModel::setPlannedHours,
                onIncludeCatalog = viewModel::setIncludeCatalog,
                onCount = viewModel::setCount,
                onGenerate = viewModel::generate,
            )
        }

        if (state.message != null) {
            item {
                InfoBanner(
                    state.message.orEmpty(),
                    emoji = "💗",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
            }
        }
        if (state.error != null) {
            item {
                InfoBanner(
                    state.error.orEmpty(),
                    emoji = "⚠️",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                )
            }
        }

        if (state.generating && state.recommendations.isEmpty()) {
            item { LoadingPane("Mixing and matching your wardrobe…") }
        } else if (state.recommendations.isEmpty() && state.error != null) {
            item {
                EmptyPane(
                    emoji = "🧺",
                    title = "Add a few more pieces",
                    body = state.error.orEmpty(),
                    actionLabel = "Open wardrobe",
                    onAction = onOpenWardrobe,
                )
            }
        } else if (state.recommendations.isNotEmpty()) {
            item {
                ContextStrip(state)
            }
            items(state.recommendations, key = { it.id }) { recommendation ->
                RecommendationCard(
                    recommendation = recommendation,
                    feedback = state.feedback[recommendation.id],
                    onTryOn = { onTryOn(recommendation.outfit.id, recommendation.outfit.name) },
                    onOpen = { onOpenOutfit(recommendation.outfit.id) },
                    onSave = { viewModel.saveOutfit(recommendation) },
                    onSwap = { viewModel.openReplace(recommendation) },
                    onFeedback = { value -> viewModel.sendFeedback(recommendation, value) },
                )
            }
            item {
                InfoBanner(
                    state.disclaimer
                        ?: "AI Stylist suggestions are visual simulations, not a guarantee of fit or exact appearance.",
                    emoji = "✨",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
            }
        }
    }

    state.replaceUi?.let { ui ->
        ModalBottomSheet(
            onDismissRequest = viewModel::closeReplace,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Cream,
        ) {
            ReplaceSheet(
                ui = ui,
                onSlot = viewModel::chooseReplaceSlot,
                onApply = viewModel::applyReplacement,
            )
        }
    }
}

@Composable
private fun StylistControls(
    state: StylistState,
    onOccasion: (String) -> Unit,
    onStyle: (String?) -> Unit,
    onFormality: (Int) -> Unit,
    onPlannedHours: (Int) -> Unit,
    onIncludeCatalog: (Boolean) -> Unit,
    onCount: (Int) -> Unit,
    onGenerate: () -> Unit,
) {
    PastelCard(contentPadding = 16.dp) {
        Text("Style my day", style = MaterialTheme.typography.titleLarge)
        Text(
            "Pick the context — the stylist handles the rest.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))
        Text("Occasion", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(7.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.occasions) { occasion ->
                SelectChip(
                    label = occasion.label,
                    leading = occasion.icon,
                    selected = state.occasion == occasion.value,
                    onClick = { onOccasion(occasion.value) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Style direction", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(7.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                SelectChip(
                    label = "Surprise me",
                    selected = state.style == null,
                    onClick = { onStyle(null) },
                )
            }
            items(state.styles) { style ->
                SelectChip(
                    label = style.capitalized(),
                    selected = state.style == style,
                    onClick = { onStyle(style) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Formality", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(
                Vocabulary.formalityLabel(state.formality),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = state.formality.toFloat(),
            onValueChange = { onFormality(it.roundToInt()) },
            valueRange = 1f..5f,
            steps = 3,
        )

        Text("When?", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(7.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf(0 to "Now", 3 to "In 3 hours", 24 to "Tomorrow")) { (hours, label) ->
                SelectChip(
                    label = label,
                    selected = state.plannedHours == hours,
                    onClick = { onPlannedHours(hours) },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Include catalog ideas", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Mix owned pieces with virtual shop items.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.includeCatalog, onCheckedChange = onIncludeCatalog)
        }

        Spacer(Modifier.height(12.dp))
        Text("Number of looks", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(7.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf(5, 6, 8, 10)) { count ->
                SelectChip(
                    label = "$count",
                    selected = state.count == count,
                    onClick = { onCount(count) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        PrimaryAction(
            text = if (state.generating) "Styling…" else "Create outfits",
            onClick = onGenerate,
            modifier = Modifier.fillMaxWidth(),
            loading = state.generating,
            icon = Icons.Rounded.Refresh,
        )
    }
}

@Composable
private fun ContextStrip(state: StylistState) {
    val context = state.context ?: return
    val weather = context.weather
    Surface(
        shape = CircleShape,
        color = Peach.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emojiFor(weather.condition, weather.isDay != false), fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                "${weather.temperatureC.degrees()} · ${weather.locationName ?: "your area"}",
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${context.wardrobeItemsConsidered} pieces",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RecommendationCard(
    recommendation: Recommendation,
    feedback: String?,
    onTryOn: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onSwap: () -> Unit,
    onFeedback: (String) -> Unit,
) {
    val outfit = recommendation.outfit
    var expanded by remember(recommendation.id) { mutableStateOf(false) }

    PastelCard(contentPadding = 12.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpen),
        ) {
            RemoteImage(
                url = outfit.previewImageUrl,
                contentDescription = outfit.name,
                modifier = Modifier.fillMaxSize(),
                fallbackEmoji = "👗",
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                modifier = Modifier.padding(9.dp),
            ) {
                Text(
                    "Look ${recommendation.rank + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
            Surface(
                shape = CircleShape,
                color = SoftPink.copy(alpha = 0.95f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(9.dp),
            ) {
                Text(
                    "${(recommendation.score * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
            if (outfit.isSaved) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(9.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.tertiary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Saved", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(11.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(outfit.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${Vocabulary.occasionLabel(outfit.occasion)} · ${outfit.style.capitalized()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onSave, enabled = !outfit.isSaved) {
                Icon(
                    if (outfit.isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (outfit.isSaved) "Saved" else "Save outfit",
                    tint = if (outfit.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            recommendation.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(outfit.items, key = { it.item.id.ifBlank { it.slot } }) { entry ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RemoteImage(
                        url = entry.item.imageUrl,
                        contentDescription = entry.item.name,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(13.dp)),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        entry.slot.capitalized(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PrimaryAction(
                text = "Try on",
                onClick = onTryOn,
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PhotoCamera,
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                onClick = onSwap,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap an item")
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onFeedback("like") }) {
                Icon(
                    Icons.Rounded.ThumbUp,
                    contentDescription = "Like this look",
                    tint = if (feedback == "like") MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { onFeedback("dislike") }) {
                Icon(
                    Icons.Rounded.ThumbDown,
                    contentDescription = "Dislike this look",
                    tint = if (feedback == "dislike") MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Hide scoring" else "Why this look")
                Icon(
                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        if (expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recommendation.reasons.forEach { reason ->
                    ScoreBar(
                        label = reason.label,
                        score = reason.score,
                        weight = reason.weight,
                        detail = reason.detail,
                    )
                }
                SecondaryAction(
                    text = "View full look",
                    onClick = onOpen,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ReplaceSheet(
    ui: ReplaceUi,
    onSlot: (String) -> Unit,
    onApply: (com.aifashionstylist.data.model.ReplaceOption) -> Unit,
) {
    Column(Modifier.padding(horizontal = 22.dp)) {
        Text("Swap an item", style = MaterialTheme.typography.headlineSmall)
        Text(
            ui.recommendation.outfit.name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Text("Which piece?", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(7.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ui.recommendation.outfit.items, key = { it.slot }) { entry ->
                SelectChip(
                    label = entry.slot.capitalized(),
                    selected = ui.slot == entry.slot,
                    onClick = { onSlot(entry.slot) },
                )
            }
        }

        if (ui.error != null) {
            Spacer(Modifier.height(12.dp))
            InfoBanner(
                ui.error,
                emoji = "⚠️",
                containerColor = MaterialTheme.colorScheme.errorContainer,
            )
        }

        Spacer(Modifier.height(12.dp))

        when {
            ui.slot == null -> {
                Text(
                    "Choose a slot to see better alternatives from your wardrobe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ui.loading -> LoadingPane("Finding alternatives…")
            ui.options.isEmpty() -> {
                Text(
                    "No alternatives for this slot yet. Add more pieces to your wardrobe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ui.options.forEach { option ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RemoteImage(
                                url = option.item.imageUrl,
                                contentDescription = option.item.name,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(option.item.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    option.reason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${(option.score * 100).roundToInt()}% match",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (ui.applyingItemId == option.item.id) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Surface(
                                    onClick = { onApply(option) },
                                    shape = CircleShape,
                                    color = Lavender,
                                ) {
                                    Text(
                                        "Use",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(26.dp))
    }
}

private fun emojiFor(code: String?, isDay: Boolean): String = when (code?.lowercase()) {
    "clear", "sunny" -> if (isDay) "☀️" else "🌙"
    "clouds", "cloudy", "partly_cloudy" -> "⛅"
    "rain", "showers", "drizzle" -> "🌧️"
    "thunderstorm", "storm" -> "⛈️"
    "snow" -> "❄️"
    "mist", "fog", "haze" -> "🌫️"
    "wind", "windy" -> "💨"
    else -> if (isDay) "🌤️" else "🌙"
}
