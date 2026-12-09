package com.aifashionstylist.feature.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.aifashionstylist.core.ui.components.Avatar
import com.aifashionstylist.core.ui.components.ChipFlow
import com.aifashionstylist.core.ui.components.ColorDot
import com.aifashionstylist.core.ui.components.ConfirmDialog
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.LoadingPane
import com.aifashionstylist.core.ui.components.PastelCard
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.SecondaryAction
import com.aifashionstylist.core.ui.components.SectionTitle
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.components.StatPill
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.LavenderSoft
import com.aifashionstylist.core.ui.theme.MintSoft
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.core.ui.theme.SurfaceTint
import com.aifashionstylist.data.model.AgeGroupOption
import com.aifashionstylist.data.model.ColorOption
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.PreferencesIn
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import com.aifashionstylist.util.dayLabel
import com.aifashionstylist.util.price
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    onOpenCollections: (Int) -> Unit,
) {
    val container = LocalAppContainer.current
    val viewModel: ProfileViewModel = viewModel(
        factory = viewModelFactory { initializer { ProfileViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    var showProfileEditor by remember { mutableStateOf(false) }
    var showMeasurements by remember { mutableStateOf(false) }
    var showPreferences by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingAvatar by remember { mutableStateOf<Uri?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        pendingAvatar = uri
    }

    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(showProfileEditor) {
        if (showProfileEditor) pendingAvatar = null
    }
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3500)
            viewModel.clearMessage()
        }
    }

    val profile = state.profile
    val meta = state.meta
    val ageGroups = meta?.ageGroups?.takeIf { it.isNotEmpty() } ?: Vocabulary.ageGroups
    val styles = meta?.styles?.takeIf { it.isNotEmpty() } ?: Vocabulary.styles
    val colors = meta?.colors?.takeIf { it.isNotEmpty() } ?: Vocabulary.colors

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Profile", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(vertical = 8.dp))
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
        if (state.message != null) {
            item {
                InfoBanner(
                    state.message.orEmpty(),
                    emoji = "💗",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                )
            }
        }

        if (state.loading && profile == null) {
            item { LoadingPane("Opening your profile…") }
        } else if (profile != null) {
            item {
                ProfileHero(
                    profile = profile,
                    ageGroups = ageGroups,
                    onEdit = { showProfileEditor = true },
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileStat(
                        emoji = "👗",
                        value = state.counts["outfits"] ?: 0,
                        label = "Saved looks",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenCollections(0) },
                    )
                    ProfileStat(
                        emoji = "🪞",
                        value = state.counts["tryon_results"] ?: 0,
                        label = "Try-ons",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenCollections(1) },
                    )
                    ProfileStat(
                        emoji = "💖",
                        value = state.counts["favorites"] ?: 0,
                        label = "Favourites",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenCollections(0) },
                    )
                }
            }

            item { SectionTitle(title = "Fit & comfort") }
            item {
                FitCard(
                    profile = profile,
                    onEdit = { showMeasurements = true },
                )
            }

            item { SectionTitle(title = "Style preferences") }
            item {
                PreferencesCard(
                    profile = profile,
                    onEdit = { showPreferences = true },
                )
            }

            item { SectionTitle(title = "Collections") }
            item {
                PastelCard(onClick = { onOpenCollections(0) }, contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = LavenderSoft) {
                            Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Saved outfits & try-ons", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${state.counts["outfits"] ?: 0} outfits · ${state.counts["tryon_results"] ?: 0} previews",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item { SectionTitle(title = "Privacy & photos") }
            item {
                PastelCard(containerColor = MintSoft.copy(alpha = 0.65f), contentPadding = 16.dp) {
                    Text("Your photos are private", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Wardrobe photos, body details and try-on previews are visible only to this guest profile. Nothing is posted publicly. Delete your profile any time to erase the media stored on the server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (profile.ageGroup in setOf("baby", "primary_school", "middle_school", "high_school")) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "A parent or guardian should manage this profile and its photos.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }

            item { SectionTitle(title = "Account") }
            item {
                PastelCard(contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Guest mode", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "No password or email — just a private device session.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatPill(emoji = "🌷", text = "Guest")
                    }
                    Spacer(Modifier.height(12.dp))
                    SecondaryAction(
                        text = "Sign out",
                        onClick = onSignOut,
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.deleting,
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Delete my profile and photos", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item {
            Text(
                "AI Stylist suggestions and try-on previews are visual simulations — not a guarantee of fit, size or exact appearance.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }

    if (showProfileEditor && profile != null) {
        ProfileEditSheet(
            profile = profile,
            ageGroups = ageGroups,
            saving = state.saving,
            error = state.error,
            pendingAvatar = pendingAvatar,
            onPickAvatar = {
                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDismiss = { showProfileEditor = false },
            onSave = { name, ageGroup, location ->
                viewModel.saveProfile(name, ageGroup, location, pendingAvatar) {
                    showProfileEditor = false
                }
            },
        )
    }

    if (showMeasurements && profile != null) {
        MeasurementsSheet(
            profile = profile,
            saving = state.saving,
            error = state.error,
            onDismiss = { showMeasurements = false },
            onSave = { measurements ->
                viewModel.saveMeasurements(measurements) { showMeasurements = false }
            },
        )
    }

    if (showPreferences && profile != null) {
        PreferencesSheet(
            profile = profile,
            styles = styles,
            colors = colors,
            saving = state.saving,
            error = state.error,
            onDismiss = { showPreferences = false },
            onSave = { preferences ->
                viewModel.savePreferences(preferences) { showPreferences = false }
            },
        )
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "Delete your profile?",
            text = "This erases your wardrobe photos, try-on previews, saved outfits and personal details from the server. It can't be undone.",
            confirmLabel = if (state.deleting) "Deleting…" else "Delete everything",
            destructive = true,
            onConfirm = {
                viewModel.deleteAccount { onSignOut() }
                showDeleteConfirm = false
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

@Composable
private fun ProfileHero(
    profile: Profile,
    ageGroups: List<AgeGroupOption>,
    onEdit: () -> Unit,
) {
    val age = ageGroups.firstOrNull { it.value == profile.ageGroup }
    PastelCard(containerColor = SoftPink.copy(alpha = 0.42f), contentPadding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                Box(Modifier.padding(3.dp)) {
                    Avatar(url = profile.avatarUrl, name = profile.displayName, size = 76.dp)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    profile.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    age?.let { "${Vocabulary.ageEmoji(it.value)} ${it.label} · ${it.range}" }
                        ?: profile.ageGroup.capitalized(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    profile.locationName?.let { "📍 $it" } ?: "📍 No location yet",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SecondaryAction(
            text = "Edit profile & photo",
            onClick = onEdit,
            icon = Icons.Rounded.Edit,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ProfileStat(
    emoji: String,
    value: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    PastelCard(onClick = onClick, modifier = modifier, contentPadding = 12.dp) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(value.toString(), style = MaterialTheme.typography.headlineSmall)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FitCard(profile: Profile, onEdit: () -> Unit) {
    val measurements = profile.measurements
    PastelCard(contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = LavenderSoft) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Straighten, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Preferred fit · ${measurements?.preferredFit?.capitalized() ?: "Regular"}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "Usual formality · ${Vocabulary.formalityLabel(profile.preferences.preferredFormality)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Comfort priority · ${profile.preferences.comfortPriority}/5",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MeasurementPill("Height", measurements?.heightCm?.let { "$it cm" })
            MeasurementPill("Weight", measurements?.weightKg?.let { "${it.roundToInt()} kg" })
            MeasurementPill("Shoe", measurements?.shoeSize?.let { "${it.roundToInt()} EU" })
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MeasurementPill("Chest", measurements?.chestCm?.let { "${it.roundToInt()} cm" })
            MeasurementPill("Waist", measurements?.waistCm?.let { "${it.roundToInt()} cm" })
            MeasurementPill("Hips", measurements?.hipsCm?.let { "${it.roundToInt()} cm" })
        }

        Spacer(Modifier.height(12.dp))
        SecondaryAction(
            text = "Edit fit details",
            onClick = onEdit,
            icon = Icons.Rounded.Edit,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MeasurementPill(label: String, value: String?) {
    Surface(shape = CircleShape, color = SurfaceTint) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value ?: "—", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PreferencesCard(profile: Profile, onEdit: () -> Unit) {
    val preferences = profile.preferences
    PastelCard(contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MintSoft) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("Your style direction", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (preferences.includeCatalog) "Catalog ideas are on" else "Owned wardrobe only",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        if (preferences.styles.isNotEmpty()) {
            ChipFlow {
                preferences.styles.forEach { style -> com.aifashionstylist.core.ui.components.Tag(style.capitalized()) }
            }
        }
        if (preferences.favoriteColors.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Favourite colours",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                preferences.favoriteColors.take(6).forEach { name ->
                    val hex = Vocabulary.colors.firstOrNull { it.name == name }?.hex ?: "#D8D2CE"
                    Box(
                        Modifier
                            .padding(end = 5.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(com.aifashionstylist.core.ui.components.parseColorHex(hex))
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SecondaryAction(
            text = "Edit style preferences",
            onClick = onEdit,
            icon = Icons.Rounded.Checkroom,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileEditSheet(
    profile: Profile,
    ageGroups: List<AgeGroupOption>,
    saving: Boolean,
    error: String?,
    pendingAvatar: Uri?,
    onPickAvatar: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by remember(profile.id) { mutableStateOf(profile.displayName) }
    var ageGroup by remember(profile.id) { mutableStateOf(profile.ageGroup) }
    var location by remember(profile.id) { mutableStateOf(profile.locationName.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Cream,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
        ) {
            Text("Edit profile", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .size(82.dp)
                            .clip(CircleShape)
                            .background(SurfaceTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        val model = pendingAvatar ?: profile.avatarUrl.absoluteMediaUrl()
                        if (model != null) {
                            AsyncImage(
                                model = model,
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Text(profile.displayName.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    SecondaryAction(
                        text = if (pendingAvatar == null) "Change photo" else "New photo chosen",
                        onClick = onPickAvatar,
                        icon = Icons.Rounded.PhotoCamera,
                        enabled = !saving,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Used as your avatar and for private try-on previews.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80) },
                label = { Text("Name") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))
            Text("Age group", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(7.dp))
            ChipFlow {
                ageGroups.forEach { group ->
                    SelectChip(
                        label = "${group.label} · ${group.range}",
                        leading = Vocabulary.ageEmoji(group.value),
                        selected = ageGroup == group.value,
                        onClick = { ageGroup = group.value },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = location,
                onValueChange = { location = it.take(120) },
                label = { Text("Location") },
                placeholder = { Text("Ho Chi Minh City") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                InfoBanner(error, emoji = "⚠️", containerColor = MaterialTheme.colorScheme.errorContainer)
            }

            Spacer(Modifier.height(18.dp))
            PrimaryAction(
                text = "Save profile",
                onClick = { onSave(name, ageGroup, location) },
                modifier = Modifier.fillMaxWidth(),
                loading = saving,
                enabled = name.isNotBlank() && !saving,
            )
            Spacer(Modifier.height(26.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MeasurementsSheet(
    profile: Profile,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (MeasurementsIn) -> Unit,
) {
    val measurements = profile.measurements
    var height by remember(profile.id) { mutableStateOf(measurements?.heightCm?.toString().orEmpty()) }
    var weight by remember(profile.id) { mutableStateOf(measurements?.weightKg?.trimNumber().orEmpty()) }
    var chest by remember(profile.id) { mutableStateOf(measurements?.chestCm?.trimNumber().orEmpty()) }
    var waist by remember(profile.id) { mutableStateOf(measurements?.waistCm?.trimNumber().orEmpty()) }
    var hips by remember(profile.id) { mutableStateOf(measurements?.hipsCm?.trimNumber().orEmpty()) }
    var inseam by remember(profile.id) { mutableStateOf(measurements?.inseamCm?.trimNumber().orEmpty()) }
    var shoe by remember(profile.id) { mutableStateOf(measurements?.shoeSize?.trimNumber().orEmpty()) }
    var notes by remember(profile.id) { mutableStateOf(measurements?.notes.orEmpty()) }
    var fit by remember(profile.id) { mutableStateOf(measurements?.preferredFit ?: "regular") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Cream,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
        ) {
            Text("Fit & comfort", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Everything here is optional. It only helps size-aware suggestions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileNumberField("Height", height, { height = it.filterNumeric() }, "cm", Modifier.weight(1f))
                ProfileNumberField("Weight", weight, { weight = it.filterDecimal() }, "kg", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileNumberField("Chest", chest, { chest = it.filterDecimal() }, "cm", Modifier.weight(1f))
                ProfileNumberField("Waist", waist, { waist = it.filterDecimal() }, "cm", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileNumberField("Hips", hips, { hips = it.filterDecimal() }, "cm", Modifier.weight(1f))
                ProfileNumberField("Inseam", inseam, { inseam = it.filterDecimal() }, "cm", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            ProfileNumberField("Shoe size", shoe, { shoe = it.filterDecimal() }, "EU", Modifier.fillMaxWidth())

            Spacer(Modifier.height(16.dp))
            Text("Preferred fit", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(7.dp))
            ChipFlow {
                Vocabulary.fitOptions().forEach { option ->
                    SelectChip(
                        label = option.capitalized(),
                        selected = fit == option,
                        onClick = { fit = option },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(240) },
                label = { Text("Fit notes (optional)") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                InfoBanner(error, emoji = "⚠️", containerColor = MaterialTheme.colorScheme.errorContainer)
            }

            Spacer(Modifier.height(18.dp))
            PrimaryAction(
                text = "Save fit details",
                onClick = {
                    onSave(
                        MeasurementsIn(
                            heightCm = height.toIntOrNull(),
                            weightKg = weight.toDoubleOrNull(),
                            chestCm = chest.toDoubleOrNull(),
                            waistCm = waist.toDoubleOrNull(),
                            hipsCm = hips.toDoubleOrNull(),
                            inseamCm = inseam.toDoubleOrNull(),
                            shoeSize = shoe.toDoubleOrNull(),
                            preferredFit = fit,
                            notes = notes.trim().ifBlank { null },
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                loading = saving,
            )
            Spacer(Modifier.height(26.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreferencesSheet(
    profile: Profile,
    styles: List<String>,
    colors: List<ColorOption>,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (PreferencesIn) -> Unit,
) {
    val preferences = profile.preferences
    var selectedStyles by remember(profile.id) { mutableStateOf(preferences.styles.toSet()) }
    var favoriteColors by remember(profile.id) { mutableStateOf(preferences.favoriteColors.toSet()) }
    var formality by remember(profile.id) { mutableStateOf(preferences.preferredFormality) }
    var comfort by remember(profile.id) { mutableStateOf(preferences.comfortPriority) }
    var includeCatalog by remember(profile.id) { mutableStateOf(preferences.includeCatalog) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Cream,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
        ) {
            Text("Style preferences", style = MaterialTheme.typography.headlineSmall)
            Text(
                "The stylist uses these to rank looks.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(14.dp))
            Text("Styles", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(7.dp))
            ChipFlow {
                styles.forEach { style ->
                    SelectChip(
                        label = style.capitalized(),
                        selected = style in selectedStyles,
                        onClick = {
                            selectedStyles = if (style in selectedStyles) selectedStyles - style
                            else selectedStyles + style
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Favourite colours", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(7.dp))
            ChipFlow {
                colors.forEach { color ->
                    ColorDot(
                        name = color.name,
                        hex = color.hex,
                        selected = color.name in favoriteColors,
                        onClick = {
                            favoriteColors = if (color.name in favoriteColors) favoriteColors - color.name
                            else favoriteColors + color.name
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            ProfileSliderRow(
                label = "Usual formality",
                valueLabel = Vocabulary.formalityLabel(formality),
                value = formality,
                onChange = { formality = it },
            )
            ProfileSliderRow(
                label = "Comfort priority",
                valueLabel = "$comfort/5",
                value = comfort,
                onChange = { comfort = it },
            )

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Include catalog ideas", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Mix virtual shop pieces into recommendations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = includeCatalog, onCheckedChange = { includeCatalog = it })
            }

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                InfoBanner(error, emoji = "⚠️", containerColor = MaterialTheme.colorScheme.errorContainer)
            }

            Spacer(Modifier.height(18.dp))
            PrimaryAction(
                text = "Save preferences",
                onClick = {
                    onSave(
                        PreferencesIn(
                            styles = selectedStyles.toList(),
                            favoriteColors = favoriteColors.toList(),
                            avoidColors = preferences.avoidColors,
                            preferredFormality = formality,
                            comfortPriority = comfort,
                            includeCatalog = includeCatalog,
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                loading = saving,
            )
            Spacer(Modifier.height(26.dp))
        }
    }
}

@Composable
private fun ProfileNumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    suffix: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        suffix = { Text(suffix, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    )
}

@Composable
private fun ProfileSliderRow(
    label: String,
    valueLabel: String,
    value: Int,
    onChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(valueLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
    Slider(
        value = value.toFloat(),
        onValueChange = { onChange(it.roundToInt().coerceIn(1, 5)) },
        valueRange = 1f..5f,
        steps = 3,
    )
}

private fun String.filterNumeric(): String = filter { it.isDigit() }.take(3)

private fun String.filterDecimal(): String {
    var dotUsed = false
    return buildString {
        for (char in this@filterDecimal) {
            when {
                char.isDigit() -> append(char)
                (char == '.' || char == ',') && !dotUsed -> {
                    append('.')
                    dotUsed = true
                }
            }
        }
    }
}

private fun Double.trimNumber(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString()
