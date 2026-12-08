package com.aifashionstylist.feature.outfit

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.aifashionstylist.core.ui.components.ErrorPane
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.ScreenHeader
import com.aifashionstylist.core.ui.components.SourceBadge
import com.aifashionstylist.core.ui.components.Tag
import com.aifashionstylist.core.ui.components.parseColorHex
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.Peach
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.data.model.OutfitItem
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import com.aifashionstylist.util.degrees
import com.aifashionstylist.util.price
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun OutfitDetailScreen(
    outfitId: String,
    onBack: () -> Unit,
    onTryOn: (String, String) -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: OutfitDetailViewModel = viewModel(
        factory = viewModelFactory { initializer { OutfitDetailViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    LaunchedEffect(outfitId) { viewModel.load(outfitId) }
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3000)
            viewModel.clearMessage()
        }
    }

    val outfit = state.outfit

    if (state.loading && outfit == null) {
        Box(Modifier.fillMaxSize().background(Cream)) {
            LoadingPane("Opening this look…")
        }
        return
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
                title = "Outfit details",
                subtitle = outfit?.let { "${Vocabulary.occasionLabel(it.occasion)} · ${it.style.capitalized()}" },
                onBack = onBack,
            )
        }

        if (state.error != null && outfit == null) {
            item { ErrorPane(message = state.error.orEmpty()) }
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
        if (state.error != null && outfit != null) {
            item {
                InfoBanner(
                    state.error.orEmpty(),
                    emoji = "⚠️",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                )
            }
        }

        if (outfit != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    RemoteImage(
                        url = outfit.previewImageUrl,
                        contentDescription = outfit.name,
                        modifier = Modifier.fillMaxSize(),
                        fallbackEmoji = "👗",
                    )
                    Surface(
                        shape = CircleShape,
                        color = SoftPink.copy(alpha = 0.95f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    ) {
                        Text(
                            "${(outfit.score * 100).roundToInt()}% match",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    if (outfit.isSaved) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        ) {
                            Text(
                                "💖 Saved",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }

            item {
                Text(outfit.name, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(5.dp))
                Text(
                    outfit.explanation ?: "A balanced look picked from your wardrobe and the day's context.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                val weather = outfit.weather
                Surface(shape = CircleShape, color = Peach.copy(alpha = 0.7f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("🌤️", fontSize = 16.sp)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            "${weather.condition ?: "Mild"} ${weather.temperatureC.degrees()} · ${weather.locationName ?: "your area"}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Formality ${outfit.formalityTarget}/5",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PrimaryAction(
                        text = "Try this outfit",
                        onClick = { onTryOn(outfit.id, outfit.name) },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.PhotoCamera,
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = viewModel::toggleSaved,
                        shape = CircleShape,
                        color = if (outfit.isSaved) SoftPink else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (state.saving) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    if (outfit.isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (outfit.isSaved) "Remove from saved" else "Save outfit",
                                    tint = if (outfit.isSaved) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("The pieces", style = MaterialTheme.typography.titleLarge)
            }

            items(outfit.items.sortedBy { it.position }, key = { it.slot + it.item.id }) { entry ->
                OutfitItemCard(entry)
            }

            item {
                InfoBanner(
                    "Try-on previews are a visual simulation. Fit, fabric behaviour and exact garment detail may differ.",
                    emoji = "✨",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
            }
        }
    }
}

@Composable
private fun OutfitItemCard(entry: OutfitItem) {
    val item = entry.item
    PastelCard(contentPadding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RemoteImage(
                url = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(16.dp)),
                fallbackEmoji = "👕",
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    entry.slot.capitalized(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(parseColorHex(item.colorHex))
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        item.colorName.capitalized(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    item.brand?.takeIf { it.isNotBlank() }?.let { brand ->
                        Text(
                            " · $brand",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SourceBadge(item.sourceType)
                    item.price.price(item.currency)?.let { Tag(it) }
                }
            }
        }
    }
}
