package com.earlixlabs.ebookapp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF111111)
private val White = Color.White
private val Gray50 = Color(0xFFF7F7F7)
private val Gray100 = Color(0xFFF2F2F2)
private val Gray200 = Color(0xFFE5E5E5)
private val Gray500 = Color(0xFF6B6B6B)

/**
 * Pure white and neutral greys, black as the accent. Every colour role is set on purpose:
 * Material 3's defaults for the unset ones carry a purple/indigo tint.
 */
private val EbooksColors = lightColorScheme(
    primary = Ink,
    onPrimary = White,
    primaryContainer = Gray100,
    onPrimaryContainer = Ink,
    secondary = Color(0xFF444444),
    onSecondary = White,
    secondaryContainer = Gray100,
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF444444),
    onTertiary = White,
    tertiaryContainer = Gray100,
    onTertiaryContainer = Ink,
    background = White,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Gray100,
    onSurfaceVariant = Gray500,
    surfaceTint = White,
    inverseSurface = Ink,
    inverseOnSurface = White,
    inversePrimary = White,
    outline = Color(0xFFBDBDBD),
    outlineVariant = Gray200,
    scrim = Color.Black,
    error = Color(0xFFB3261E),
    onError = White,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF410E0B),
    surfaceBright = White,
    surfaceDim = Gray100,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = Gray50,
    surfaceContainerHighest = Gray100,
)

/** Light only: the app background is always white, whatever the phone's dark-mode setting. */
@Composable
fun EbooksTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EbooksColors, content = content)
}
