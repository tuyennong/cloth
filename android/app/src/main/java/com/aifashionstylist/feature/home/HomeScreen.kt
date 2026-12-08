package com.aifashionstylist.feature.home

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.aifashionstylist.core.ui.components.Avatar
import com.aifashionstylist.core.ui.components.EmptyPane
import com.aifashionstylist.core.ui.components.ErrorPane
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.SectionTitle
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.components.SourceBadge
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.Peach
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.data.model.Recommendation
import com.aifashionstylist.data.model.Weather
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import com.aifashionstylist.util.degrees
import com.aifashionstylist.util.hourLabel
import com.aifashionstylist.util.weatherEmoji
import java.time.LocalTime
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onOpenStylist: (String?) -> Unit,
    onOpenTryOn: (String, String) -> Unit,
    onOpenOutfit: (String) -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory { initializer { HomeViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    val hero = state.recommendations.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            HomeHeader(
                name = state.profile?.displayName ?: "there",
                location = state.profile?.locationName,
                avatarUrl = state.profile?.avatarUrl,
                refreshing = state.loading,
                onProfile = onOpenProfile,
                onRefresh = viewModel::load,
            )
        }

        if (state.error != null) {
            item {
                ErrorPane(message = state.error.orEmpty(), onRetry = viewModel::load)
            }
        } else {
            item { WeatherCard(weather = state.weather, loading = state.loading) }

            if (state.loading && state.recommendations.isEmpty()) {
                item { LoadingPane("Finding today's best look…") }
            } else if (hero != null) {
                item {
                    SectionTitle(
                        title = "Today's pick",
                        actionLabel = "See all",
                        onAction = { onOpenStylist(null) },
                    )
                }
                item {
                    HeroOutfitCard(
                        recommendation = hero,
                        onTryOn = { onOpenTryOn(hero.outfit.id, hero.outfit.name) },
                        onOpen = { onOpenOutfit(hero.outfit.id) },
                    )
                }
            } else {
                item {
                    EmptyPane(
                        emoji = "🧺",
                        title = "Let's fill your wardrobe",
                        body = state.stylistError
                            ?: "Add a top and a bottom, or save something from the catalog, to unlock outfit ideas.",
                        actionLabel = "Open wardrobe",
                        onAction = onOpenWardrobe,
                    )
                }
            }

            if (state.notice != null) {
                item { InfoBanner(state.notice.orEmpty()) }
            }

            item {
                SectionTitle(title = "What's the plan?")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Vocabulary.occasions) { occasion ->
                        SelectChip(
                            label = occasion.label,
                            leading = occasion.icon,
                            selected = false,
                            onClick = { onOpenStylist(occasion.value) },
                        )
                    }
                }
            }

            if (state.recommendations.size > 1) {
                item {
                    SectionTitle(
                        title = "More looks for today",
                        actionLabel = "Stylist",
                        onAction = { onOpenStylist(null) },
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.recommendations.drop(1)) { recommendation ->
                            MiniOutfitCard(
                                recommendation = recommendation,
                                onClick = { onOpenOutfit(recommendation.outfit.id) },
                            )
                        }
                    }
                }
            }

            item {
                InfoBanner(
                    "Suggestions and try-on previews are visual simulations — not a guarantee of fit, size or exact appearance.",
                    emoji = "✨",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    name: String,
    location: String?,
    avatarUrl: String?,
    refreshing: Boolean,
    onProfile: () -> Unit,
    onRefresh: () -> Unit,
) {
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(onClick = onProfile, shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
            Box(Modifier.padding(3.dp)) {
                Avatar(url = avatarUrl, name = name, size = 52.dp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "$greeting, $name 👋",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                location?.let { "📍 $it" } ?: "Set a location for local weather",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onRefresh, enabled = !refreshing) {
            Icon(
                Icons.Rounded.Refresh,
                contentDescription = "Refresh",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun WeatherCard(weather: Weather?, loading: Boolean) {
    PastelCard(
        containerColor = Peach.copy(alpha = 0.6f),
        contentPadding = 18.dp,
    ) {
        if (weather == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🌤️", fontSize = 32.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        if (loading) "Checking the weather…" else "Weather is taking a break",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "Recommendations use a mild 20°C fallback until the forecast loads.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return@PastelCard
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(weather.conditionCode.weatherEmoji(weather.isDay), fontSize = 44.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    weather.temperatureC.degrees(),
                    style = MaterialTheme.typography.displaySmall,
                )
                Text(
                    "${weather.condition} · feels ${weather.feelsLikeC.degrees()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    weather.locationName,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${weather.season.capitalized()} · ${weather.precipitationChance}% rain",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            weather.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (weather.hourly.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                weather.hourly.take(5).forEach { point ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(point.time.hourLabel(), style = MaterialTheme.typography.labelSmall)
                            Text(
                                point.conditionCode.weatherEmoji(point.isDay),
                                fontSize = 14.sp,
                            )
                            Text(
                                point.temperatureC.degrees(),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroOutfitCard(
    recommendation: Recommendation,
    onTryOn: () -> Unit,
    onOpen: () -> Unit,
) {
    val outfit = recommendation.outfit
    PastelCard(onClick = onOpen, contentPadding = 14.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(18.dp)),
        ) {
            RemoteImage(
                url = outfit.previewImageUrl,
                contentDescription = outfit.name,
                modifier = Modifier.fillMaxSize(),
                fallbackEmoji = "👗",
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                modifier = Modifier.padding(10.dp),
            ) {
                Text(
                    "✨ Best match",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            Surface(
                shape = CircleShape,
                color = SoftPink.copy(alpha = 0.95f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
            ) {
                Text(
                    "${(recommendation.score * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(outfit.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(
            recommendation.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            outfit.items.take(5).forEach { entry ->
                RemoteImage(
                    url = entry.item.imageUrl,
                    contentDescription = entry.item.name,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        PrimaryAction(
            text = "Try this outfit",
            onClick = onTryOn,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MiniOutfitCard(recommendation: Recommendation, onClick: () -> Unit) {
    val outfit = recommendation.outfit
    PastelCard(
        onClick = onClick,
        modifier = Modifier.width(210.dp),
        contentPadding = 10.dp,
    ) {
        RemoteImage(
            url = outfit.previewImageUrl,
            contentDescription = outfit.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp)),
        )
        Spacer(Modifier.height(9.dp))
        Text(outfit.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SourceBadge(outfit.source.let { if (it == "catalog") "catalog" else "real" })
            Spacer(Modifier.width(6.dp))
            Text(
                "${(recommendation.score * 100).roundToInt()}% match",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
