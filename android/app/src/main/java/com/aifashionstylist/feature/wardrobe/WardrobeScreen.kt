package com.aifashionstylist.feature.wardrobe

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aifashionstylist.core.ui.LocalAppContainer
import com.aifashionstylist.core.ui.components.ConfirmDialog
import com.aifashionstylist.core.ui.components.EmptyPane
import com.aifashionstylist.core.ui.components.ErrorPane
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.ScreenHeader
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.components.SourceBadge
import com.aifashionstylist.core.ui.components.parseColorHex
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.data.model.ClothingItem
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import java.io.File
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeScreen(onOpenCatalog: () -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: WardrobeViewModel = viewModel(
        factory = viewModelFactory { initializer { WardrobeViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var showAddSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<ClothingItem?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) cameraUri?.let(viewModel::attachImage)
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::attachImage)
    }

    fun launchCamera() {
        val uri = createCameraUri(context)
        cameraUri = uri
        takePicture.launch(uri)
    }

    fun launchGallery() {
        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    LaunchedEffect(Unit) { viewModel.load() }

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
            title = "Wardrobe",
            subtitle = "${state.total} pieces · ${state.items.count { it.isOwned }} owned",
            action = {
                IconButton(onClick = onOpenCatalog) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = "Catalog", tint = MaterialTheme.colorScheme.primary)
                }
            },
        )

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            placeholder = { Text("Search name, colour or tag") },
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

        Spacer(Modifier.height(6.dp))

        if (state.message != null) {
            InfoBanner(
                state.message.orEmpty(),
                emoji = "✅",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
        if (state.error != null && !state.editorOpen) {
            InfoBanner(
                state.error.orEmpty(),
                emoji = "⚠️",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }

        Box(Modifier.weight(1f)) {
            when {
                state.loading && state.items.isEmpty() -> LoadingPane("Opening your wardrobe…")
                state.error != null && state.items.isEmpty() -> ErrorPane(
                    message = state.error.orEmpty(),
                    onRetry = viewModel::load,
                )
                state.items.isEmpty() -> EmptyPane(
                    emoji = if (state.query.isBlank() && state.selectedCategory == null) "🧺" else "🔍",
                    title = if (state.query.isBlank() && state.selectedCategory == null) "Your wardrobe is empty" else "Nothing matches yet",
                    body = if (state.query.isBlank() && state.selectedCategory == null) {
                        "Add your first piece with a photo, or save something from the virtual catalog."
                    } else {
                        "Try a different category or search term."
                    },
                    actionLabel = if (state.query.isBlank() && state.selectedCategory == null) "Add a piece" else null,
                    onAction = if (state.query.isBlank() && state.selectedCategory == null) {
                        ({ showAddSheet = true })
                    } else {
                        null
                    },
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        WardrobeCard(item = item, onClick = { viewModel.openEditor(item) })
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add piece") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
            )
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 6.dp)) {
                Text("Add a piece", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Real photos stay private to your profile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                AddOption("📷", "Take a photo", "Use the camera for a quick capture") {
                    showAddSheet = false
                    launchCamera()
                }
                AddOption("🖼️", "Choose from gallery", "Pick a photo you already have") {
                    showAddSheet = false
                    launchGallery()
                }
                AddOption("✍️", "Add without a photo", "Fill in the details manually") {
                    showAddSheet = false
                    viewModel.openNewItem()
                }
                AddOption("🛍️", "Browse the catalog", "Save virtual pieces to try them on") {
                    showAddSheet = false
                    onOpenCatalog()
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }

    if (state.editorOpen) {
        ItemEditorDialog(
            state = state,
            onDismiss = viewModel::closeEditor,
            onSave = viewModel::saveItem,
            onPickPhoto = {
                if (state.editingItem == null) launchGallery() else launchGallery()
            },
            onDelete = {
                state.editingItem?.let { deleteTarget = it }
            },
        )
    }

    if (deleteTarget != null) {
        ConfirmDialog(
            title = "Remove this piece?",
            text = "It will disappear from your wardrobe and future recommendations. This can't be undone.",
            confirmLabel = "Remove",
            destructive = true,
            onConfirm = {
                deleteTarget?.let { item ->
                    viewModel.deleteItem(item)
                    viewModel.closeEditor()
                }
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun WardrobeCard(item: ClothingItem, onClick: () -> Unit) {
    PastelCard(onClick = onClick, contentPadding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            RemoteImage(
                url = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                fallbackEmoji = item.categoryIcon.ifBlank { "👕" },
            )
            SourceBadge(
                sourceType = item.sourceType,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            )
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AddOption(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 21.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun createCameraUri(context: Context): Uri {
    val file = File.createTempFile("camera_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
