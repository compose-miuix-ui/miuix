// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/** Miuix [Colors] built from the Apple system palette, light appearance. */
fun appleLightColorScheme(system: AppleSystemColors = AppleSystemColors.Light): Colors =
    system.toMiuixColors(dark = false)

/** Miuix [Colors] built from the Apple system palette, dark appearance. */
fun appleDarkColorScheme(system: AppleSystemColors = AppleSystemColors.Dark): Colors =
    system.toMiuixColors(dark = true)

/**
 * Maps the Apple system palette onto Miuix's color roles.
 *
 * Miuix naming notes: `surface` is the page behind cards, `surfaceContainer` is a card, and
 * `secondaryContainer` doubles as the "off"/inactive control fill (switch track, text field).
 */
fun AppleSystemColors.toMiuixColors(dark: Boolean): Colors {
    val card = secondarySystemGroupedBackground
    // Translucent system colors flattened onto the card color, for roles that expect opaque colors.
    fun Color.flat() = compositeOver(card)

    val accent = blue
    val control = secondaryFill.flat() // switch off-track, inactive fills

    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = Color.White,
        primaryVariant = accent,
        onPrimaryVariant = Color.White.copy(alpha = 0.7f),
        error = red,
        onError = Color.White,
        errorContainer = red.copy(alpha = 0.12f).compositeOver(card),
        onErrorContainer = red,
        disabledPrimary = accent.copy(alpha = 0.3f).compositeOver(card),
        disabledOnPrimary = Color.White.copy(alpha = 0.6f),
        disabledPrimaryButton = accent.copy(alpha = 0.3f).compositeOver(card),
        disabledOnPrimaryButton = Color.White.copy(alpha = 0.6f),
        disabledPrimarySlider = accent.copy(alpha = 0.3f).compositeOver(card),
        primaryContainer = accent,
        onPrimaryContainer = Color.White,
        secondary = control,
        onSecondary = label,
        secondaryVariant = tertiaryFill.flat(),
        onSecondaryVariant = label,
        disabledSecondary = quaternaryFill.flat(),
        disabledOnSecondary = tertiaryLabel.flat(),
        disabledSecondaryVariant = quaternaryFill.flat(),
        disabledOnSecondaryVariant = tertiaryLabel.flat(),
        secondaryContainer = control,
        onSecondaryContainer = secondaryLabel.flat(),
        secondaryContainerVariant = tertiaryFill.flat(),
        onSecondaryContainerVariant = tertiaryLabel.flat(),
        tertiaryContainer = accent.copy(alpha = 0.12f).compositeOver(card),
        onTertiaryContainer = accent,
        tertiaryContainerVariant = tertiaryFill.flat(),
        background = systemBackground,
        onBackground = label,
        onBackgroundVariant = secondaryLabel.flat(),
        surface = systemGroupedBackground,
        onSurface = label,
        surfaceVariant = card,
        onSurfaceSecondary = secondaryLabel.flat(),
        onSurfaceVariantSummary = secondaryLabel.flat(),
        onSurfaceVariantActions = tertiaryLabel.flat(),
        disabledOnSurface = tertiaryLabel.flat(),
        surfaceContainer = card,
        onSurfaceContainer = label,
        onSurfaceContainerVariant = secondaryLabel.flat(),
        surfaceContainerHigh = tertiarySystemGroupedBackground,
        onSurfaceContainerHigh = secondaryLabel.flat(),
        surfaceContainerHighest = control,
        onSurfaceContainerHighest = label,
        outline = opaqueSeparator,
        dividerLine = separator,
        windowDimming = Color.Black.copy(alpha = if (dark) 0.6f else 0.4f),
        sliderKeyPoint = quaternaryLabel,
        sliderKeyPointForeground = Color.White.copy(alpha = 0.6f),
        sliderBackground = secondaryFill,
    )
}
