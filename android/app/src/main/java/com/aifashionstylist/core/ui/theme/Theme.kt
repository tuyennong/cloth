package com.aifashionstylist.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CutePastelLight = lightColorScheme(
    primary = Rose,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = SoftPink,
    onPrimaryContainer = RoseDeep,
    secondary = LavenderDeep,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = Lavender,
    onSecondaryContainer = Ink,
    tertiary = MintDeep,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    tertiaryContainer = Mint,
    onTertiaryContainer = Ink,
    background = Cream,
    onBackground = Ink,
    surface = SurfaceWarm,
    onSurface = Ink,
    surfaceVariant = SurfaceTint,
    onSurfaceVariant = InkMuted,
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
    error = Danger,
    onError = androidx.compose.ui.graphics.Color.White,
    errorContainer = androidx.compose.ui.graphics.Color(0xFFFFE4E1),
    onErrorContainer = Danger,
    scrim = Ink,
)

@Composable
fun FashionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CutePastelLight,
        typography = FashionTypography,
        shapes = FashionShapes,
        content = content,
    )
}
