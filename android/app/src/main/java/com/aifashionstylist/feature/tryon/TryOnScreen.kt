package com.aifashionstylist.feature.tryon

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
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
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.RemoteImage
import com.aifashionstylist.core.ui.components.ScreenHeader
import com.aifashionstylist.core.ui.components.SecondaryAction
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.LavenderSoft
import com.aifashionstylist.core.ui.theme.MintSoft
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.core.ui.theme.SurfaceTint
import com.aifashionstylist.data.model.Outfit
import com.aifashionstylist.data.model.TryOnSession
import com.aifashionstylist.util.capitalized
import com.aifashionstylist.util.hourLabel
import kotlinx.coroutines.delay

@Composable
fun TryOnScreen(
    initialOutfitId: String? = null,
    initialOutfitName: String? = null,
    onOpenStylist: () -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: TryOnViewModel = viewModel(
        factory = viewModelFactory { initializer { TryOnViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::attachPersonPhoto)
    }

    LaunchedEffect(Unit) { viewModel.start(initialOutfitId, initialOutfitName) }

    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3500)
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
                title = "Try On",
                subtitle = "A private, photo-based preview",
                action = {
                    IconButton(onClick = viewModel::refresh, enabled = !state.loading) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Refresh try-ons",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        }

        item {
            InfoBanner(
                "This is a visual simulation, not a fitting room. Garment detail, size and fit are not guaranteed.",
                emoji = "🪞",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
        }

        if (state.message != null) {
            item {
                InfoBanner(
                    state.message.orEmpty(),
                    emoji = "✨",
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

        if (state.loading && state.outfits.isEmpty() && state.sessions.isEmpty()) {
            item { LoadingPane("Opening your private studio…") }
        } else {
            item {
                OutfitPicker(
                    outfits = state.outfits,
                    selected = state.selectedOutfit,
                    onSelect = viewModel::selectOutfit,
                    onOpenStylist = onOpenStylist,
                )
            }

            item {
                PersonPhotoCard(
                    previewModel = state.personUri ?: state.personPreviewUrl.absoluteMediaUrl(),
                    uploading = state.uploadingPhoto,
                    hasTryOnPhoto = state.personPath != null,
                    onPick = {
                        pickPhoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                )
            }

            item {
                PastelCard(contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Photo consent", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "I confirm I can use this photo for a private try-on. It stays in my profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = state.consent, onCheckedChange = viewModel::setConsent)
                    }
                }
            }

            item {
                PrimaryAction(
                    text = when {
                        state.uploadingPhoto -> "Uploading photo…"
                        state.creating -> "Starting try-on…"
                        else -> "Create my try-on"
                    },
                    onClick = viewModel::createTryOn,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.selectedOutfit != null && state.personPath != null && state.consent,
                    loading = state.creating || state.uploadingPhoto,
                    icon = Icons.Rounded.PhotoCamera,
                )
            }

            state.activeSession?.let { session ->
                item {
                    ActiveTryOnCard(
                        session = session,
                        polling = state.polling,
                        onSave = viewModel::setResultSaved,
                        onDelete = viewModel::deleteResult,
                        onDismiss = viewModel::closeActive,
                    )
                }
            }

            val history = state.sessions.filterNot { it.id == state.activeSession?.id }
            if (history.isNotEmpty()) {
                item {
                    Text(
                        "Recent try-ons",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(history, key = { it.id }) { session ->
                    SessionRow(session = session, onClick = { viewModel.openSession(session) })
                }
            }

            item {
                Text(
                    "Photos are stored privately with your guest profile. You can delete any preview, or remove your whole profile later.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OutfitPicker(
    outfits: List<Outfit>,
    selected: Outfit?,
    onSelect: (Outfit) -> Unit,
    onOpenStylist: () -> Unit,
) {
    PastelCard(contentPadding = 14.dp) {
        Text("1 · Choose a look", style = MaterialTheme.typography.titleLarge)
        Text(
            "Use a generated outfit or one saved in your collections.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        if (outfits.isEmpty()) {
            EmptyPane(
                emoji = "👗",
                title = "No looks yet",
                body = "Create a few outfits in the Stylist tab, or save one from the catalog.",
                actionLabel = "Open stylist",
                onAction = onOpenStylist,
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(outfits, key = { it.id }) { outfit ->
                    val isSelected = selected?.id == outfit.id
                    Column(
                        modifier = Modifier
                            .width(128.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(13.dp))
                                .then(
                                    Modifier
                                ),
                        ) {
                            RemoteImage(
                                url = outfit.previewImageUrl,
                                contentDescription = outfit.name,
                                modifier = Modifier.fillMaxSize(),
                                fallbackEmoji = "👗",
                            )
                            if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp),
                                ) {
                                    Text(
                                        "✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            outfit.name,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            outfit.items.size.toString() + " pieces",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(3.dp))
                        Surface(
                            onClick = { onSelect(outfit) },
                            shape = CircleShape,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else SurfaceTint,
                        ) {
                            Text(
                                if (isSelected) "Selected" else "Choose",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonPhotoCard(
    previewModel: Any?,
    uploading: Boolean,
    hasTryOnPhoto: Boolean,
    onPick: () -> Unit,
) {
    PastelCard(contentPadding = 14.dp) {
        Text("2 · Your photo", style = MaterialTheme.typography.titleLarge)
        Text(
            "A clear, front-facing photo with soft light works best. It never leaves your private profile.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceTint),
                contentAlignment = Alignment.Center,
            ) {
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "Try-on photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Text("👤", fontSize = 44.sp)
                }
                if (uploading) {
                    Surface(shape = CircleShape, color = Cream.copy(alpha = 0.9f)) {
                        Box(Modifier.padding(12.dp)) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                SecondaryAction(
                    text = if (hasTryOnPhoto) "Change photo" else "Upload a photo",
                    onClick = onPick,
                    enabled = !uploading,
                    icon = Icons.Rounded.PhotoCamera,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        uploading -> "Uploading privately…"
                        hasTryOnPhoto -> "Photo ready. Consent is still required below."
                        else -> "Your demo avatar can be used, or pick your own photo."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActiveTryOnCard(
    session: TryOnSession,
    polling: Boolean,
    onSave: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    PastelCard(containerColor = SoftPink.copy(alpha = 0.35f), contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Current try-on", style = MaterialTheme.typography.titleLarge)
                Text(
                    session.outfit?.name ?: "Custom look",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDismiss) { Text("✕", fontSize = 16.sp) }
        }

        if (session.status in setOf("queued", "processing", "validating")) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(
                TryOnViewModel.statusMessage(session.status),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (polling) {
                Text(
                    "Generation can take a few moments. You can keep browsing.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            AsyncImage(
                model = session.personImageUrl.absoluteMediaUrl(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop,
            )
        } else if (session.status == "failed") {
            Spacer(Modifier.height(6.dp))
            InfoBanner(
                session.errorMessage ?: "The preview could not be generated. Try a clearer photo.",
                emoji = "😕",
                containerColor = MaterialTheme.colorScheme.errorContainer,
            )
        } else if (session.results.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                "No preview yet. Try creating another one.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            session.results.forEach { result ->
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceTint),
                ) {
                    RemoteImage(
                        url = result.imageUrl,
                        contentDescription = "Your try-on preview",
                        modifier = Modifier.fillMaxSize(),
                        fallbackEmoji = "🪞",
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryAction(
                        text = if (result.isSaved) "Saved" else "Save preview",
                        onClick = { onSave(result.id, !result.isSaved) },
                        icon = if (result.isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryAction(
                        text = "Delete",
                        onClick = { onDelete(result.id) },
                        icon = Icons.Rounded.DeleteOutline,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionRow(session: TryOnSession, onClick: () -> Unit) {
    PastelCard(onClick = onClick, contentPadding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceTint),
            ) {
                RemoteImage(
                    url = session.results.firstOrNull()?.imageUrl ?: session.personImageUrl,
                    contentDescription = "Try-on history",
                    modifier = Modifier.fillMaxSize(),
                    fallbackEmoji = "🪞",
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    session.outfit?.name ?: "Custom look",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${TryOnViewModel.statusMessage(session.status)} · ${session.createdAt.hourLabel()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val (label, tint) = when (session.status) {
                "completed" -> "Ready" to MintSoft
                "failed" -> "Failed" to MaterialTheme.colorScheme.errorContainer
                else -> session.status.capitalized() to LavenderSoft
            }
            Surface(shape = CircleShape, color = tint) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
        }
    }
}
