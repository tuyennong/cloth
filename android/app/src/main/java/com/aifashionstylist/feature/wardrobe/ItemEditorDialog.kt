package com.aifashionstylist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.KeyboardOptions
import coil.compose.AsyncImage
import com.aifashionstylist.core.network.absoluteMediaUrl
import com.aifashionstylist.core.ui.components.ChipFlow
import com.aifashionstylist.core.ui.components.ColorDot
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.SecondaryAction
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.Danger
import com.aifashionstylist.core.ui.theme.SurfaceTint
import com.aifashionstylist.data.model.ColorOption
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import kotlin.math.roundToInt

private val patternOptions = listOf(
    "solid", "striped", "floral", "plaid", "denim", "knit", "graphic", "polka dot", "other",
)

@Composable
fun ItemEditorDialog(
    state: WardrobeState,
    onDismiss: () -> Unit,
    onSave: (ItemForm) -> Unit,
    onPickPhoto: () -> Unit,
    onDelete: () -> Unit,
) {
    val item = state.editingItem

    var name by remember(item?.id) { mutableStateOf(item?.name.orEmpty()) }
    var category by remember(item?.id) {
        mutableStateOf(item?.categorySlug ?: state.categories.firstOrNull()?.slug.orEmpty())
    }
    var colorName by remember(item?.id) { mutableStateOf(item?.colorName ?: "cream") }
    var colorHex by remember(item?.id) { mutableStateOf(item?.colorHex ?: "#FFF7F2") }
    var pattern by remember(item?.id) { mutableStateOf(item?.pattern ?: "solid") }
    var seasons by remember(item?.id) {
        mutableStateOf(item?.seasons?.toSet() ?: Vocabulary.seasons.toSet())
    }
    var styleTags by remember(item?.id) { mutableStateOf(item?.styleTags?.toSet() ?: emptySet()) }
    var formality by remember(item?.id) { mutableStateOf(item?.formality ?: 3) }
    var brand by remember(item?.id) { mutableStateOf(item?.brand.orEmpty()) }
    var notes by remember(item?.id) { mutableStateOf(item?.notes.orEmpty()) }

    val colors = remember(item?.id) {
        if (item != null && Vocabulary.colors.none { it.name == item.colorName }) {
            Vocabulary.colors + ColorOption(item.colorName, item.colorHex)
        } else {
            Vocabulary.colors
        }
    }
    val imageModel: Any? = state.draftImageUri ?: item?.imageUrl.absoluteMediaUrl()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Cream,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 22.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (item == null) "Add a piece" else "Edit piece",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            "Every detail helps the stylist choose better.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceTint),
                    contentAlignment = Alignment.Center,
                ) {
                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = name.ifBlank { "Clothing piece" },
                            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("👕", fontSize = 48.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Add a photo (optional)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (state.uploadingImage) {
                        Surface(shape = CircleShape, color = Cream.copy(alpha = 0.9f)) {
                            Box(Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp,
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onPickPhoto,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (imageModel == null) "Add photo" else "Change",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                if (state.uploadingImage) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Uploading your photo privately…",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Name") },
                    placeholder = { Text("Cloud cotton tee") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(14.dp))
                EditorLabel("Category")
                Spacer(Modifier.height(7.dp))
                ChipFlow {
                    state.categories.forEach { option ->
                        SelectChip(
                            label = option.name,
                            leading = option.icon,
                            selected = category == option.slug,
                            onClick = { category = option.slug },
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                EditorLabel("Colour")
                Spacer(Modifier.height(7.dp))
                ChipFlow {
                    colors.forEach { option ->
                        ColorDot(
                            name = option.name,
                            hex = option.hex,
                            selected = colorName == option.name,
                            onClick = {
                                colorName = option.name
                                colorHex = option.hex
                            },
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                EditorLabel("Pattern")
                Spacer(Modifier.height(7.dp))
                ChipFlow {
                    patternOptions.forEach { option ->
                        SelectChip(
                            label = option.capitalized(),
                            selected = pattern == option,
                            onClick = { pattern = option },
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                EditorLabel("Seasons")
                Spacer(Modifier.height(7.dp))
                ChipFlow {
                    Vocabulary.seasons.forEach { season ->
                        SelectChip(
                            label = season.capitalized(),
                            selected = season in seasons,
                            onClick = {
                                seasons = if (season in seasons) seasons - season else seasons + season
                            },
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                EditorLabel("Style tags")
                Spacer(Modifier.height(7.dp))
                ChipFlow {
                    Vocabulary.styles.forEach { style ->
                        SelectChip(
                            label = style.capitalized(),
                            selected = style in styleTags,
                            onClick = {
                                styleTags = if (style in styleTags) styleTags - style else styleTags + style
                            },
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EditorLabel("Formality", modifier = Modifier.weight(1f))
                    Text(
                        Vocabulary.formalityLabel(formality),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = formality.toFloat(),
                    onValueChange = { formality = it.roundToInt().coerceIn(1, 5) },
                    valueRange = 1f..5f,
                    steps = 3,
                )

                Spacer(Modifier.height(6.dp))

                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it.take(60) },
                    label = { Text("Brand (optional)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(240) },
                    label = { Text("Notes (optional)") },
                    placeholder = { Text("Soft, true to size, best for warm days") },
                    minLines = 2,
                    maxLines = 4,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                )

                if (state.error != null) {
                    Spacer(Modifier.height(14.dp))
                    InfoBanner(
                        text = state.error,
                        emoji = "⚠️",
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    )
                }

                Spacer(Modifier.height(20.dp))

                PrimaryAction(
                    text = if (item == null) "Add to wardrobe" else "Save changes",
                    onClick = {
                        onSave(
                            ItemForm(
                                name = name,
                                categorySlug = category,
                                colorName = colorName,
                                colorHex = colorHex,
                                pattern = pattern,
                                seasons = seasons,
                                styleTags = styleTags,
                                formality = formality,
                                brand = brand,
                                notes = notes,
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    loading = state.saving,
                    enabled = name.isNotBlank() && category.isNotBlank() && !state.uploadingImage,
                )

                if (item != null) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        TextButton(onClick = onDelete, enabled = !state.saving) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = Danger,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Remove from wardrobe", color = Danger)
                        }
                    }
                } else {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Real photos stay private to your profile and are never shown publicly.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun EditorLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleSmall, modifier = modifier)
}
