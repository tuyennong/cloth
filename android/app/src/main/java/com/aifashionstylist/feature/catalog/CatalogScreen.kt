package com.aifashionstylist.feature.catalog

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.aifashionstylist.core.network.absoluteMediaUrl
import com.aifashionstylist.core.ui.LocalAppContainer
import com.aifashionstylist.core.ui.components.EmptyPane
import com.aifashionstylist.core.ui.components.ErrorPane
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.ScreenHeader
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.components.Tag
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.LavenderSoft
import com.aifashionstylist.core.ui.theme.MintSoft
import com.aifashionstylist.data.model.CatalogItem
import com.aifashionstylist.util.capitalized
import com.aifashionstylist.util.price
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: CatalogViewModel = viewModel(
        factory = viewModelFactory { initializer { CatalogViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3500)
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        ScreenHeader(
            title = "Virtual catalog",
            subtitle = "${state.total} pieces to try before you buy",
            onBack = onBack,
        )

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            placeholder = { Text("Search the catalog") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setQuery("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SelectChip(
                    label = "All",
                    selected = state.selectedCategory == null,
                    onClick = { viewModel.selectCategory(null) },
                )
            }
            items(state.categories) { category ->
                SelectChip(
                    label = category.name,
                    leading = category.icon,
                    selected = state.selectedCategory == category.slug,
                    onClick = { viewModel.selectCategory(category.slug) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (state.message != null) {
            InfoBanner(
                state.message.orEmpty(),
                emoji = "🛍️",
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

        when {
            state.loading && state.items.isEmpty() -> LoadingPane("Browsing the racks…")
            state.error != null && state.items.isEmpty() -> ErrorPane(
                message = state.error.orEmpty(),
                onRetry = viewModel::load,
            )
            state.items.isEmpty() -> EmptyPane(
                emoji = "🔎",
                title = "Nothing on this rack",
                body = "Try a different category or search term. Catalog pieces are virtual — save your favourites to try them on.",
            )
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.items, key = { it.id }) { item ->
                    CatalogCard(
                        item = item,
                        saved = item.id in state.savedIds,
                        saving = state.savingId == item.id,
                        onOpen = { viewModel.select(item) },
                        onSave = { viewModel.save(item) },
                    )
                }
            }
        }
    }

    state.selected?.let { item ->
        ModalBottomSheet(
            onDismissRequest = viewModel::clearSelection,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = Cream,
        ) {
            CatalogDetail(
                item = item,
                saved = item.id in state.savedIds,
                saving = state.savingId == item.id,
                onSave = { viewModel.save(item) },
            )
        }
    }
}

@Composable
private fun CatalogCard(
    item: CatalogItem,
    saved: Boolean,
    saving: Boolean,
    onOpen: () -> Unit,
    onSave: () -> Unit,
) {
    PastelCard(onClick = onOpen, contentPadding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f)
        ) {
            RemoteImage(
                url = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                fallbackEmoji = "👗",
            )
            if (!item.availability) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        "Unavailable",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Surface(
                onClick = onSave,
                shape = CircleShape,
                color = if (saved) MintSoft else MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (saving) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(17.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            if (saved) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = if (saved) "Saved" else "Save to wardrobe",
                            tint = if (saved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
            Text(
                item.brand,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Text(
                item.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.price.price(item.currency) ?: "",
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun CatalogDetail(
    item: CatalogItem,
    saved: Boolean,
    saving: Boolean,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp)),
        ) {
            AsyncImage(
                model = item.imageUrl.absoluteMediaUrl(),
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    item.brand.capitalized(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(item.title, style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                item.price.price(item.currency) ?: "",
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Tag(item.categoryName, color = LavenderSoft)
            item.colorName.takeIf { it.isNotBlank() }?.let { Tag(it.capitalized(), color = MintSoft) }
            Tag("Catalog")
        }
        if (!item.description.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (item.styleTags.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                item.styleTags.take(4).forEach { Tag(it.capitalized()) }
            }
        }
        Spacer(Modifier.height(12.dp))
        InfoBanner(
            "Catalog pieces are virtual until you save them. Try them on before deciding.",
            emoji = "🛍️",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        )
        Spacer(Modifier.height(16.dp))
        PrimaryAction(
            text = when {
                saved -> "Saved to wardrobe"
                saving -> "Saving…"
                else -> "Save to wardrobe"
            },
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !saved && item.availability,
            loading = saving,
            icon = Icons.Rounded.ShoppingBag,
        )
        Spacer(Modifier.height(26.dp))
    }
}
