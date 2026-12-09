package com.aifashionstylist.feature.collections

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.aifashionstylist.core.ui.components.ErrorPane
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.ScreenHeader
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.data.model.Outfit
import com.aifashionstylist.data.model.SavedTryOn
import com.aifashionstylist.util.capitalized
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsScreen(
    onBack: () -> Unit,
    onOpenOutfit: (String) -> Unit,
    initialTab: Int = 0,
) {
    val container = LocalAppContainer.current
    val viewModel: CollectionsViewModel = viewModel(
        factory = viewModelFactory { initializer { CollectionsViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()
    var tab by remember { mutableStateOf(initialTab) }
    var selectedTryOn by remember { mutableStateOf<SavedTryOn?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3000)
            viewModel.clearMessage()
        }
    }

    val data = state.data
    val outfitFavorites = data.favorites
        .filter { it.kind == "outfit" && it.outfitId != null }
        .associateBy { it.outfitId.orEmpty() }
    val tryOnFavorites = data.favorites
        .filter { it.kind == "tryon" && it.tryonResultId != null }
        .associateBy { it.tryonResultId.orEmpty() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        ScreenHeader(
            title = "Collections",
            subtitle = "Saved looks and private try-on previews",
            onBack = onBack,
        )

        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectChip(
                label = "Outfits · ${data.savedOutfits.size}",
                selected = tab == 0,
                onClick = { tab = 0 },
            )
            SelectChip(
                label = "Try-ons · ${data.tryonResults.size}",
                selected = tab == 1,
                onClick = { tab = 1 },
            )
        }

        Spacer(Modifier.height(8.dp))

        if (state.message != null) {
            InfoBanner(
                state.message.orEmpty(),
                emoji = "💗",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
        if (state.error != null) {
            InfoBanner(
                state.error.orEmpty(),
                emoji = "⚠️",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }

        Box(Modifier.weight(1f)) {
            when {
                state.loading -> LoadingPane("Opening your saved looks…")
                state.error != null && data.savedOutfits.isEmpty() && data.tryonResults.isEmpty() ->
                    ErrorPane(message = state.error.orEmpty(), onRetry = viewModel::load)
                tab == 0 && data.savedOutfits.isEmpty() -> EmptyPane(
                    emoji = "💖",
                    title = "No saved outfits yet",
                    body = "Tap the heart on a recommendation to keep it here.",
                )
                tab == 1 && data.tryonResults.isEmpty() -> EmptyPane(
                    emoji = "🪞",
                    title = "No saved try-ons",
                    body = "Generate a preview in Try On, then save the ones you love.",
                )
                tab == 0 -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(data.savedOutfits, key = { it.id }) { outfit ->
                        SavedOutfitCard(
                            outfit = outfit,
                            favoriteId = outfitFavorites[outfit.id]?.id,
                            removing = state.removingFavoriteId == outfitFavorites[outfit.id]?.id,
                            onOpen = { onOpenOutfit(outfit.id) },
                            onRemove = { favoriteId ->
                                viewModel.removeFavorite(favoriteId, outfit.id, null)
                            },
                        )
                    }
                }
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(data.tryonResults, key = { it.resultId }) { result ->
                        SavedTryOnCard(
                            result = result,
                            favoriteId = tryOnFavorites[result.resultId]?.id,
                            removing = state.removingFavoriteId == tryOnFavorites[result.resultId]?.id,
                            onOpen = { selectedTryOn = result },
                            onRemove = { favoriteId ->
                                viewModel.removeFavorite(favoriteId, null, result.resultId)
                            },
                        )
                    }
                }
            }
        }
    }

    selectedTryOn?.let { result ->
        ModalBottomSheet(
            onDismissRequest = { selectedTryOn = null },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Cream,
        ) {
            Column(Modifier.padding(horizontal = 22.dp)) {
                Text("Saved try-on", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    RemoteImage(
                        url = result.imageUrl,
                        contentDescription = "Saved try-on preview",
                        modifier = Modifier.fillMaxSize(),
                        fallbackEmoji = "🪞",
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Private preview · stored with your guest profile",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(26.dp))
            }
        }
    }
}

@Composable
private fun SavedOutfitCard(
    outfit: Outfit,
    favoriteId: String?,
    removing: Boolean,
    onOpen: () -> Unit,
    onRemove: (String) -> Unit,
) {
    PastelCard(onClick = onOpen, contentPadding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.88f)
        ) {
            RemoteImage(
                url = outfit.previewImageUrl,
                contentDescription = outfit.name,
                modifier = Modifier.fillMaxSize(),
                fallbackEmoji = "👗",
            )
            if (favoriteId != null) {
                Surface(
                    onClick = { onRemove(favoriteId) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (removing) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Favorite,
                                contentDescription = "Remove from saved",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            Surface(
                shape = CircleShape,
                color = SoftPink.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            ) {
                Text(
                    "${(outfit.score * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Column(Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
            Text(
                outfit.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${outfit.occasion.capitalized()} · ${outfit.items.size} pieces",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SavedTryOnCard(
    result: SavedTryOn,
    favoriteId: String?,
    removing: Boolean,
    onOpen: () -> Unit,
    onRemove: (String) -> Unit,
) {
    PastelCard(onClick = onOpen, contentPadding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.8f)
        ) {
            RemoteImage(
                url = result.imageUrl,
                contentDescription = "Saved try-on",
                modifier = Modifier.fillMaxSize(),
                fallbackEmoji = "🪞",
            )
            if (favoriteId != null) {
                Surface(
                    onClick = { onRemove(favoriteId) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (removing) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Favorite,
                                contentDescription = "Remove from saved",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
            Text("Private try-on", style = MaterialTheme.typography.titleSmall)
            Text(
                "Tap to view",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
