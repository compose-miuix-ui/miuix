// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.ui.graphics.Color
import com.materialkolor.palettes.TonalPalette

/** Resolves dynamic color palettes into Miuix roles for one appearance. */
internal fun monetColors(
    primaryPalette: TonalPalette,
    secondaryPalette: TonalPalette,
    tertiaryPalette: TonalPalette,
    neutralPalette: TonalPalette,
    neutralVariantPalette: TonalPalette,
    errorPalette: TonalPalette,
    dark: Boolean,
): Colors {
    fun TonalPalette.color(light: Int, darkTone: Int): Color = Color(tone(if (dark) darkTone else light))

    val primary = primaryPalette.color(42, 78)
    val onPrimary = primaryPalette.color(100, 14)
    val disabledPrimary = neutralPalette.color(90, 24)
    val disabledForeground = neutralPalette.color(72, 43)
    val onSurface = neutralPalette.color(10, 94)
    val surfaceContainer = neutralPalette.color(94, 15)
    val surfaceContainerHigh = neutralPalette.color(92, 17)
    val surfaceContainerHighest = neutralPalette.color(87, 22)
    val onSurfaceVariant = neutralVariantPalette.color(42, 77)

    return Colors(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primaryPalette.color(36, 85),
        onPrimaryVariant = onPrimary,
        error = errorPalette.color(40, 80),
        onError = errorPalette.color(100, 20),
        errorContainer = errorPalette.color(92, 28),
        onErrorContainer = errorPalette.color(15, 94),
        disabledPrimary = disabledPrimary,
        disabledOnPrimary = disabledForeground,
        disabledPrimaryButton = disabledPrimary,
        disabledOnPrimaryButton = disabledForeground,
        disabledPrimarySlider = neutralPalette.color(83, 32),
        primaryContainer = primaryPalette.color(90, 32),
        onPrimaryContainer = primaryPalette.color(15, 94),
        secondary = neutralVariantPalette.color(88, 32),
        onSecondary = neutralVariantPalette.color(47, 78),
        secondaryVariant = surfaceContainerHigh,
        onSecondaryVariant = onSurface,
        disabledSecondary = neutralPalette.color(91, 21),
        disabledOnSecondary = disabledForeground,
        disabledSecondaryVariant = neutralPalette.color(95, 14),
        disabledOnSecondaryVariant = disabledForeground,
        secondaryContainer = neutralPalette.color(90, 25),
        onSecondaryContainer = neutralPalette.color(68, 50),
        secondaryContainerVariant = secondaryPalette.color(86, 35),
        onSecondaryContainerVariant = secondaryPalette.color(25, 90),
        tertiaryContainer = tertiaryPalette.color(91, 29),
        onTertiaryContainer = tertiaryPalette.color(22, 91),
        tertiaryContainerVariant = tertiaryPalette.color(86, 35),
        background = neutralPalette.color(98, 6),
        onBackground = onSurface,
        onBackgroundVariant = primary,
        surface = neutralPalette.color(97, 7),
        onSurface = onSurface,
        surfaceVariant = neutralPalette.color(89, 9),
        onSurfaceSecondary = onSurface.copy(alpha = 0.8f),
        onSurfaceVariantSummary = onSurface.copy(alpha = 0.65f),
        onSurfaceVariantActions = onSurface.copy(alpha = 0.45f),
        disabledOnSurface = disabledForeground,
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = onSurface,
        onSurfaceContainerVariant = onSurfaceVariant,
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = onSurfaceVariant,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurfaceContainerHighest = onSurface,
        outline = neutralVariantPalette.color(54, 57),
        dividerLine = neutralPalette.color(83, 25),
        windowDimming = Color.Black.copy(alpha = if (dark) 0.6f else 0.3f),
        sliderKeyPoint = neutralVariantPalette.color(65, 55).copy(alpha = 0.3f),
        sliderKeyPointForeground = primaryPalette.color(70, 62),
        sliderBackground = onSurface.copy(alpha = if (dark) 0.15f else 0.06f),
    )
}
