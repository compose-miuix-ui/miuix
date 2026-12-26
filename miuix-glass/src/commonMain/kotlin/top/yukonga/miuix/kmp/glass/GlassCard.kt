// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.glassCard
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

internal val LocalGlassSheetOpaqueCards = compositionLocalOf { false }

/**
 * A [Card] for content placed on a glass surface, such as a [GlassBottomSheet] or [GlassDialog].
 *
 * The card does not sample or blur the backdrop itself. It draws a translucent light fill so the
 * glass material underneath stays visible while the card reads as a raised group.
 *
 * Styles are merged from [GlassCardDefaults.DefaultStyle] -> `MiuixTheme.styles.glassCard` ->
 * [style], on top of the [Card] defaults and `MiuixTheme.styles.card`.
 *
 * @param modifier The modifier to be applied to the [GlassCard].
 * @param style The [MiuixStyle] overrides applied on top of the default and theme glass card styles.
 * @param pressFeedbackType The press feedback type of the [GlassCard].
 * @param showIndication Whether to show indication of the [GlassCard].
 * @param holdDownState Whether the [GlassCard] is in a hold-down state.
 * @param onClick The callback to be invoked when the [GlassCard] is clicked. `null` makes the card
 *   non-interactive.
 * @param onLongPress The callback to be invoked when the [GlassCard] is long pressed.
 * @param content The [Composable] content of the [GlassCard].
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val themeStyle = MiuixTheme.styles.glassCard
    val mergedStyle = remember(themeStyle, style) {
        GlassCardDefaults.DefaultStyle then themeStyle then style
    }
    Card(
        modifier = modifier,
        style = mergedStyle,
        pressFeedbackType = pressFeedbackType,
        showIndication = showIndication,
        holdDownState = holdDownState,
        onClick = onClick,
        onLongPress = onLongPress,
        content = content,
    )
}

/** Default values for [GlassCard]. */
object GlassCardDefaults {

    /** The default corner radius of the [GlassCard]. */
    val CornerRadius: Dp = 20.dp

    /** The default margin inside the [GlassCard]. */
    val InsideMargin: PaddingValues = CardDefaults.InsideMargin

    private const val LIGHT_ALPHA: Float = 0x8C / 255f
    private const val DARK_ALPHA: Float = 0x14 / 255f
    private const val DYNAMIC_LIGHT_ALPHA: Float = 0.62f
    private const val DYNAMIC_DARK_ALPHA: Float = 0.12f

    /**
     * Built-in default [MiuixStyle] for [GlassCard]: the translucent fill for the current theme
     * (opaque inside a sheet that disables translucent cards), content color, corner radius and
     * content padding.
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(
            glassCardColor(
                scheme = colors,
                isDynamicColor = isDynamicColor,
                opaque = LocalGlassSheetOpaqueCards.currentValue,
            ),
        )
        contentColor(colors.onSurfaceContainer)
        cornerRadius(CornerRadius)
        contentPadding(InsideMargin)
    }

    /** Translucent fill for the current theme. */
    @Deprecated(
        message = "Use GlassCardDefaults.DefaultStyle with GlassCard(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun color(): Color = glassCardColor(
        scheme = MiuixTheme.colorScheme,
        isDynamicColor = MiuixTheme.isDynamicColor,
        opaque = LocalGlassSheetOpaqueCards.current,
    )

    /** The default colors of the [GlassCard]. */
    @Deprecated(
        message = "Use GlassCardDefaults.DefaultStyle with GlassCard(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun colors(
        color: Color = color(),
        contentColor: Color = MiuixTheme.colorScheme.onSurfaceContainer,
    ): CardColors = CardDefaults.defaultColors(
        color = color,
        contentColor = contentColor,
    )

    private fun glassCardColor(scheme: Colors, isDynamicColor: Boolean, opaque: Boolean): Color {
        if (opaque) return scheme.surfaceContainer

        val isDark = scheme.background.luminance() < 0.5f
        return when {
            isDynamicColor -> if (isDark) {
                lerp(scheme.onSurfaceContainer, scheme.secondaryContainer, 0.30f).copy(alpha = DYNAMIC_DARK_ALPHA)
            } else {
                lerp(scheme.background, scheme.secondaryContainer, 0.32f).copy(alpha = DYNAMIC_LIGHT_ALPHA)
            }

            isDark -> scheme.onSurfaceContainer.copy(alpha = DARK_ALPHA)

            else -> scheme.surfaceContainer.copy(alpha = LIGHT_ALPHA)
        }
    }
}
