// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.glassDialogButton
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication

/** Visual roles for dialog actions. */
enum class GlassDialogButtonRole {
    Normal,
    Primary,
    Destructive,
}

/**
 * A dialog action button for use over [glassDialogSurface].
 *
 * Normal and destructive actions use a translucent tint; primary actions use the theme's primary
 * fill. The button adds no backdrop blur. Press feedback overlays both the fill and content.
 *
 * Styles are merged from `ButtonDefaults.DefaultStyle` -> `MiuixTheme.styles.button` ->
 * [GlassDialogButtonDefaults.DefaultStyle] -> the [role] style -> `MiuixTheme.styles.glassDialogButton`
 * -> [style].
 *
 * @param onClick Called when the enabled action is clicked.
 * @param modifier Modifier applied to the action.
 * @param enabled Whether the action accepts input.
 * @param role The tonal, primary or destructive treatment.
 * @param style The [MiuixStyle] for the action: fill and content colors (including `disabled`),
 *   `cornerRadius`, minimum size and `contentPadding`.
 * @param interactionSource Optional source for observing or driving interactions.
 * @param indication Press feedback drawn over the fill and content.
 * @param content Centered action content. Use MiuixTheme.textStyles.button for text.
 */
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    style: MiuixStyle = MiuixStyle,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = GlassDialogButtonDefaults.indication(),
    content: @Composable RowScope.() -> Unit,
) {
    val themeStyle = MiuixTheme.styles.glassDialogButton
    val mergedStyle = remember(role, themeStyle, style) {
        GlassDialogButtonDefaults.DefaultStyle then
            GlassDialogButtonDefaults.roleStyle(role) then
            themeStyle then
            style
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = mergedStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

object GlassDialogButtonDefaults {
    val CornerRadius = 16.dp
    val MinWidth = 0.dp
    val MinHeight = 50.dp
    val InsideMargin = PaddingValues(horizontal = 24.dp)

    /** Built-in [MiuixStyle] for [GlassDialogButton]: the tonal [GlassDialogButtonRole.Normal] action. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        val isDark = colors.background.luminance() < 0.5f
        val tonal = glassDialogButtonTonal(colors, isDynamicColor)
        background(tonal)
        contentColor(colors.onBackground.copy(alpha = if (isDark) 0.8f else 0.9f))
        cornerRadius(CornerRadius)
        clip(true)
        minSize(width = MinWidth, height = MinHeight)
        contentPadding(InsideMargin)
        disabled {
            background(tonal)
            contentColor(colors.onBackground.copy(alpha = 0.38f))
        }
    }

    /** Overrides for a [GlassDialogButtonRole.Primary] action, layered on [DefaultStyle]. */
    val PrimaryStyle: MiuixStyle = MiuixStyle {
        background(colors.primary)
        contentColor(colors.onPrimary)
        disabled {
            background(colors.disabledPrimaryButton)
            contentColor(colors.disabledOnPrimaryButton)
        }
    }

    /** Overrides for a [GlassDialogButtonRole.Destructive] action, layered on [DefaultStyle]. */
    val DestructiveStyle: MiuixStyle = MiuixStyle {
        contentColor(colors.error)
        disabled {
            contentColor(colors.error.copy(alpha = 0.3f))
        }
    }

    /** The role overrides layered on [DefaultStyle]; [MiuixStyle] for [GlassDialogButtonRole.Normal]. */
    fun roleStyle(role: GlassDialogButtonRole): MiuixStyle = when (role) {
        GlassDialogButtonRole.Normal -> MiuixStyle
        GlassDialogButtonRole.Primary -> PrimaryStyle
        GlassDialogButtonRole.Destructive -> DestructiveStyle
    }

    /** Enabled and disabled action colors for the current theme. */
    @Deprecated(
        message = "Use GlassDialogButtonDefaults.DefaultStyle / roleStyle(role) with GlassDialogButton(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun buttonColors(role: GlassDialogButtonRole = GlassDialogButtonRole.Normal): ButtonColors {
        val scheme = MiuixTheme.colorScheme
        val isDark = scheme.background.luminance() < 0.5f
        val tonal = glassDialogButtonTonal(scheme, MiuixTheme.isDynamicColor)
        val color = if (role == GlassDialogButtonRole.Primary) scheme.primary else tonal
        val disabledColor = if (role == GlassDialogButtonRole.Primary) scheme.disabledPrimaryButton else tonal
        val contentColor = when (role) {
            GlassDialogButtonRole.Normal -> scheme.onBackground.copy(alpha = if (isDark) 0.8f else 0.9f)
            GlassDialogButtonRole.Primary -> scheme.onPrimary
            GlassDialogButtonRole.Destructive -> scheme.error
        }
        val disabledContentColor = when (role) {
            GlassDialogButtonRole.Normal -> scheme.onBackground.copy(alpha = 0.38f)
            GlassDialogButtonRole.Primary -> scheme.disabledOnPrimaryButton
            GlassDialogButtonRole.Destructive -> scheme.error.copy(alpha = 0.3f)
        }
        return remember(color, disabledColor, contentColor, disabledContentColor) {
            ButtonColors(color, disabledColor, contentColor, disabledContentColor)
        }
    }

    /** Press overlay color for the current theme. */
    @Composable
    @ReadOnlyComposable
    fun pressedColor(): Color {
        val scheme = MiuixTheme.colorScheme
        return scheme.onBackground.copy(alpha = if (scheme.background.luminance() < 0.5f) 36f / 255f else 31f / 255f)
    }

    /** Press feedback drawn over the action's fill and content, tinted with [pressedColor]. */
    @Composable
    fun indication(pressedColor: Color = pressedColor()): Indication = remember(pressedColor) {
        MiuixIndication(color = pressedColor.copy(alpha = 1f), pressAlpha = pressedColor.alpha)
    }
}

private fun glassDialogButtonTonal(scheme: Colors, isDynamicColor: Boolean): Color {
    val isDark = scheme.background.luminance() < 0.5f
    return if (isDynamicColor) {
        if (isDark) {
            scheme.secondaryContainer.copy(alpha = 0.50f)
        } else {
            lerp(scheme.secondaryContainer, scheme.onSecondaryContainer, 0.14f).copy(alpha = 0.72f)
        }
    } else {
        scheme.onBackground.copy(alpha = if (isDark) 36f / 255f else 15f / 255f)
    }
}
