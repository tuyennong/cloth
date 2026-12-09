package com.aifashionstylist.feature.onboarding

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.aifashionstylist.core.network.ApiConfig
import com.aifashionstylist.core.ui.LocalAppContainer
import com.aifashionstylist.core.ui.components.ChipFlow
import com.aifashionstylist.core.ui.components.ColorDot
import com.aifashionstylist.core.ui.components.InfoBanner
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.SelectChip
import com.aifashionstylist.core.ui.components.SecondaryAction
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.util.Vocabulary
import com.aifashionstylist.util.capitalized
import kotlin.math.roundToInt

@Composable
fun OnboardingFlow(onFinished: () -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: OnboardingViewModel = viewModel(
        factory = viewModelFactory { initializer { OnboardingViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> viewModel.setAvatar(uri) }

    val meta = state.meta
    val ageGroups = meta?.ageGroups?.takeIf { it.isNotEmpty() } ?: Vocabulary.ageGroups
    val styles = meta?.styles?.takeIf { it.isNotEmpty() } ?: Vocabulary.styles
    val colors = meta?.colors?.takeIf { it.isNotEmpty() } ?: Vocabulary.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Cream, SoftPink.copy(alpha = 0.35f), Cream)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            StepProgress(current = state.step, total = state.totalSteps)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                when (state.step) {
                    0 -> WelcomeStep()
                    1 -> YouStep(
                        state = state,
                        ageGroups = ageGroups,
                        onName = viewModel::setName,
                        onAgeGroup = viewModel::setAgeGroup,
                    )
                    2 -> StyleStep(
                        state = state,
                        styles = styles,
                        colors = colors,
                        onToggleStyle = viewModel::toggleStyle,
                        onToggleColor = viewModel::toggleColor,
                    )
                    3 -> FitStep(
                        state = state,
                        onHeight = viewModel::setHeight,
                        onWeight = viewModel::setWeight,
                        onChest = viewModel::setChest,
                        onWaist = viewModel::setWaist,
                        onHips = viewModel::setHips,
                        onShoe = viewModel::setShoeSize,
                        onFit = viewModel::setFit,
                        onComfort = viewModel::setComfort,
                        onFormality = viewModel::setFormality,
                        onIncludeCatalog = viewModel::setIncludeCatalog,
                    )
                    else -> LocationStep(
                        state = state,
                        onLocation = viewModel::setLocation,
                        onDemo = viewModel::setDemoWardrobe,
                        onPickAvatar = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    )
                }
            }

            Column(Modifier.padding(horizontal = 24.dp, vertical = 14.dp)) {
                if (state.error != null) {
                    InfoBanner(
                        text = state.error.orEmpty(),
                        emoji = "⚠️",
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    )
                    Spacer(Modifier.height(10.dp))
                }

                if (state.step == 0) {
                    PrimaryAction(
                        text = if (state.saving) "Creating…" else "Start styling",
                        onClick = viewModel::next,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.saving,
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = { viewModel.useDemo(onFinished) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.saving,
                    ) {
                        Text("Try it with a demo wardrobe")
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = viewModel::back, enabled = !state.saving) {
                            Text("Back")
                        }
                        Spacer(Modifier.width(8.dp))
                        val finalStep = state.step == state.totalSteps - 1
                        PrimaryAction(
                            text = if (finalStep) {
                                if (state.saving) "Creating your profile…" else "Create my profile"
                            } else {
                                "Continue"
                            },
                            onClick = {
                                if (finalStep) viewModel.finish(onFinished) else viewModel.next()
                            },
                            modifier = Modifier.weight(1f),
                            enabled = state.canContinue && !state.saving,
                            loading = state.saving,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Guest mode · no account needed · you can delete everything later",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                TextButton(
                    onClick = viewModel::openServerDialog,
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "⚙️ Server: ${ApiConfig.display()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (state.serverDialogOpen) {
        ServerDialog(
            url = state.serverUrl,
            checking = state.serverChecking,
            message = state.serverMessage,
            isError = state.serverMessageIsError,
            onUrlChange = viewModel::setServerUrl,
            onSave = viewModel::testAndSaveServer,
            onDismiss = viewModel::closeServerDialog,
        )
    }

    if (state.error != null && !state.serverDialogOpen) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text("Couldn't finish that", style = MaterialTheme.typography.titleLarge) },
            text = { Text(state.error.orEmpty(), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::clearError) { Text("OK") }
            },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
private fun ServerDialog(
    url: String,
    checking: Boolean,
    message: String?,
    isError: Boolean,
    onUrlChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!checking) onDismiss() },
        title = { Text("Stylist server", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(
                    "Point the app at the computer running the backend.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = onUrlChange,
                    label = { Text("Server address") },
                    placeholder = { Text("http://10.0.2.2:8000/") },
                    singleLine = true,
                    enabled = !checking,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Emulator: http://10.0.2.2:8000/\n" +
                        "USB device: http://127.0.0.1:8000/ (run adb reverse tcp:8000 tcp:8000)\n" +
                        "Wi-Fi phone: http://<PC-LAN-IP>:8000/",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (message != null) {
                    Spacer(Modifier.height(10.dp))
                    InfoBanner(
                        text = message,
                        emoji = if (isError) "⚠️" else "✅",
                        containerColor = if (isError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !checking) {
                if (checking) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Testing…")
                } else {
                    Text("Save & test")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !checking) { Text("Cancel") }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

@Composable
private fun StepProgress(current: Int, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= current) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(Modifier.fillMaxWidth()) {
        Text("👗", fontSize = 66.sp)
        Spacer(Modifier.height(18.dp))
        Text(
            "Your personal AI stylist",
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Outfits picked from the clothes you own, matched to the weather, your plans and the styles you love.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        FeatureRow("🌤️", "Weather-aware", "Today's forecast shapes every recommendation.")
        FeatureRow("🧺", "Your wardrobe", "Add real pieces with camera or gallery — or try the demo.")
        FeatureRow("🤖", "Try it on", "Preview an outfit on your own photo, privately.")
        Spacer(Modifier.height(18.dp))
        InfoBanner(
            "Body details and photos are always optional. You can explore with a sample avatar.",
            emoji = "🔒",
        )
    }
}

@Composable
private fun FeatureRow(emoji: String, title: String, body: String) {
    Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StepHeading(emoji: String, title: String, subtitle: String) {
    Text(emoji, fontSize = 40.sp)
    Spacer(Modifier.height(10.dp))
    Text(title, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(6.dp))
    Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun YouStep(
    state: OnboardingState,
    ageGroups: List<com.aifashionstylist.data.model.AgeGroupOption>,
    onName: (String) -> Unit,
    onAgeGroup: (String) -> Unit,
) {
    StepHeading("🌸", "Tell us about you", "This shapes the tone, styles and wording of your recommendations.")
    Spacer(Modifier.height(20.dp))
    OutlinedTextField(
        value = state.displayName,
        onValueChange = onName,
        label = { Text("Your name (optional)") },
        placeholder = { Text("Mia") },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(20.dp))
    Text("Age group", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    ChipFlow {
        ageGroups.forEach { group ->
            SelectChip(
                label = "${group.label} · ${group.range}",
                leading = Vocabulary.ageEmoji(group.value),
                selected = state.ageGroup == group.value,
                onClick = { onAgeGroup(group.value) },
            )
        }
    }
    val selected = ageGroups.firstOrNull { it.value == state.ageGroup }
    if (selected != null) {
        Spacer(Modifier.height(10.dp))
        InfoBanner(selected.note, emoji = "🎀", containerColor = MaterialTheme.colorScheme.primaryContainer)
    }
    val minor = state.ageGroup in setOf("baby", "primary_school", "middle_school", "high_school")
    if (minor) {
        Spacer(Modifier.height(10.dp))
        InfoBanner(
            "For profiles under 18, a parent or guardian should manage privacy and photo sharing. Photos are never public.",
            emoji = "🛡️",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        )
    }
}

@Composable
private fun StyleStep(
    state: OnboardingState,
    styles: List<String>,
    colors: List<com.aifashionstylist.data.model.ColorOption>,
    onToggleStyle: (String) -> Unit,
    onToggleColor: (String) -> Unit,
) {
    StepHeading("🎨", "Pick your style", "Choose a few directions and colours you reach for most.")
    Spacer(Modifier.height(20.dp))
    Text("Style preferences", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    ChipFlow {
        styles.forEach { style ->
            SelectChip(
                label = style.capitalized(),
                selected = style in state.styles,
                onClick = { onToggleStyle(style) },
            )
        }
    }
    Spacer(Modifier.height(22.dp))
    Text("Favourite colours", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    ChipFlow {
        colors.forEach { color ->
            ColorDot(
                name = color.name,
                hex = color.hex,
                selected = color.name in state.favoriteColors,
                onClick = { onToggleColor(color.name) },
            )
        }
    }
    Spacer(Modifier.height(18.dp))
    InfoBanner(
        "Recommendations prioritise what you already own. You can edit these preferences any time in Profile.",
        emoji = "✨",
    )
}

@Composable
private fun FitStep(
    state: OnboardingState,
    onHeight: (String) -> Unit,
    onWeight: (String) -> Unit,
    onChest: (String) -> Unit,
    onWaist: (String) -> Unit,
    onHips: (String) -> Unit,
    onShoe: (String) -> Unit,
    onFit: (String) -> Unit,
    onComfort: (Int) -> Unit,
    onFormality: (Int) -> Unit,
    onIncludeCatalog: (Boolean) -> Unit,
) {
    StepHeading("📏", "Fit & comfort", "Optional details help size-aware suggestions. Skip anything you like.")
    Spacer(Modifier.height(18.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumberField("Height", state.height, onHeight, "cm", Modifier.weight(1f))
        NumberField("Weight", state.weight, onWeight, "kg", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumberField("Chest", state.chest, onChest, "cm", Modifier.weight(1f))
        NumberField("Waist", state.waist, onWaist, "cm", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumberField("Hips", state.hips, onHips, "cm", Modifier.weight(1f))
        NumberField("Shoe", state.shoeSize, onShoe, "EU", Modifier.weight(1f))
    }
    Spacer(Modifier.height(20.dp))
    Text("Preferred fit", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    ChipFlow {
        Vocabulary.fitOptions().forEach { fit ->
            SelectChip(
                label = fit.capitalized(),
                selected = state.preferredFit == fit,
                onClick = { onFit(fit) },
            )
        }
    }
    Spacer(Modifier.height(18.dp))
    SliderRow(
        label = "Comfort priority",
        valueLabel = "${state.comfortPriority}/5",
        value = state.comfortPriority,
        onChange = onComfort,
    )
    SliderRow(
        label = "Usual formality",
        valueLabel = Vocabulary.formalityLabel(state.preferredFormality),
        value = state.preferredFormality,
        onChange = onFormality,
    )
    Spacer(Modifier.height(6.dp))
    ToggleRow(
        title = "Include catalog ideas",
        subtitle = "Mix owned pieces with shop items you don't own yet.",
        checked = state.includeCatalog,
        onCheckedChange = onIncludeCatalog,
    )
}

@Composable
private fun LocationStep(
    state: OnboardingState,
    onLocation: (String) -> Unit,
    onDemo: (Boolean) -> Unit,
    onPickAvatar: () -> Unit,
) {
    StepHeading("📍", "Almost there", "Weather and a quick demo wardrobe make your first recommendations shine.")
    Spacer(Modifier.height(18.dp))
    OutlinedTextField(
        value = state.location,
        onValueChange = onLocation,
        label = { Text("Location (optional)") },
        placeholder = { Text("Ho Chi Minh City") },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(18.dp))
    Text("Profile photo (optional)", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (state.avatarUri != null) {
                AsyncImage(
                    model = state.avatarUri,
                    contentDescription = "Chosen profile photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text("👤", fontSize = 32.sp)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column {
            SecondaryAction(text = if (state.avatarUri == null) "Choose a photo" else "Change photo", onClick = onPickAvatar)
            Spacer(Modifier.height(4.dp))
            Text(
                "Used only for your private try-on previews.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Spacer(Modifier.height(20.dp))
    ToggleRow(
        title = "Start with a demo wardrobe",
        subtitle = "24 curated pieces so you can try recommendations immediately. Replace them any time.",
        checked = state.demoWardrobe,
        onCheckedChange = onDemo,
    )
    Spacer(Modifier.height(12.dp))
    InfoBanner(
        "We only request camera, gallery or location access when you use those features. Photos stay in private storage.",
        emoji = "🔐",
    )
}

@Composable
private fun NumberField(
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
private fun SliderRow(label: String, valueLabel: String, value: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(valueLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
    Slider(
        value = value.toFloat(),
        onValueChange = { onChange(it.roundToInt()) },
        valueRange = 1f..5f,
        steps = 3,
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
