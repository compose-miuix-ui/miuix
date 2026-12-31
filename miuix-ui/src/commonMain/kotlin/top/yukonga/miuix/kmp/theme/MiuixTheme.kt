// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import top.yukonga.miuix.kmp.utils.MiuixOverscrollFactory
import top.yukonga.miuix.kmp.utils.rememberMiuixIndication

/**
 * The Miuix theme that provides color and text styles for the Miuix components.
 * This theme supports dynamic color schemes through the [ThemeController].
 *
 * @param controller The [ThemeController] that controls the current color scheme.
 * @param textStyles The text styles for the Miuix components.
 * @param content The content of the Miuix theme.
 */
@Composable
fun MiuixTheme(
    controller: ThemeController,
    textStyles: TextStyles = MiuixTheme.textStyles,
    content: @Composable () -> Unit,
) {
    ProvideDisplayCutoutFix()
    val rawColors = controller.currentColors()
    val miuixColors = remember { rawColors.copy() }.apply { updateColorsFrom(rawColors) }
    val miuixTextStyles = remember { textStyles.copy() }.apply { updateTextStylesFrom(textStyles) }
    val miuixIndication = rememberMiuixIndication(miuixColors.onBackground, miuixColors.background)
    val autofillHighlight = rememberAutofillHighlight(miuixColors.primary)
    CompositionLocalProvider(
        LocalColors provides miuixColors,
        LocalTextStyles provides miuixTextStyles,
        LocalIndication provides miuixIndication,
        LocalContentColor provides miuixColors.onBackground,
        LocalColorSchemeMode provides controller.colorSchemeMode,
        LocalOverscrollFactory provides MiuixOverscrollFactory,
        LocalAutofillHighlightBrush provides autofillHighlight,
    ) {
        content()
    }
}

/**
 * The Miuix theme that provides color and text styles for the Miuix components.
 * This theme uses the provided [colors] and [textStyles].
 *
 * @param colors The color scheme for the Miuix components.
 * @param textStyles The text styles for the Miuix components.
 * @param content The content of the Miuix theme.
 */
@Composable
fun MiuixTheme(
    colors: Colors = MiuixTheme.colorScheme,
    textStyles: TextStyles = MiuixTheme.textStyles,
    content: @Composable () -> Unit,
) {
    ProvideDisplayCutoutFix()
    val miuixColors = remember { colors.copy() }.apply { updateColorsFrom(colors) }
    val miuixTextStyles = remember { textStyles.copy() }.apply { updateTextStylesFrom(textStyles) }
    val miuixIndication = rememberMiuixIndication(miuixColors.onBackground, miuixColors.background)
    val autofillHighlight = rememberAutofillHighlight(miuixColors.primary)
    CompositionLocalProvider(
        LocalColors provides miuixColors,
        LocalTextStyles provides miuixTextStyles,
        LocalIndication provides miuixIndication,
        LocalOverscrollFactory provides MiuixOverscrollFactory,
        LocalAutofillHighlightBrush provides autofillHighlight,
    ) {
        content()
    }
}

/** Marks autofilled text fields. It is drawn over their content, so it has to stay translucent. */
@Composable
private fun rememberAutofillHighlight(primary: Color): Brush = remember(primary) { SolidColor(primary.copy(alpha = 0.2f)) }

object MiuixTheme {
    val colorScheme: Colors
        @Composable @ReadOnlyComposable
        get() = LocalColors.current

    val textStyles: TextStyles
        @Composable @ReadOnlyComposable
        get() = LocalTextStyles.current

    val colorSchemeMode: ColorSchemeMode?
        @Composable @ReadOnlyComposable
        get() = LocalColorSchemeMode.current

    val isDynamicColor: Boolean
        @Composable @ReadOnlyComposable
        get() = when (colorSchemeMode) {
            ColorSchemeMode.MonetSystem,
            ColorSchemeMode.MonetLight,
            ColorSchemeMode.MonetDark,
            -> true

            else -> false
        }
}
