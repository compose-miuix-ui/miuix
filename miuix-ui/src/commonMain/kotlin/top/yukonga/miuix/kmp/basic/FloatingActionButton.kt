// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A [FloatingActionButton] component with Miuix style.
 *
 * Styles are merged from [FloatingActionButtonDefaults.DefaultStyle] ->
 * `MiuixTheme.styles.floatingActionButton` -> [style]. Descendant Miuix `Icon` and `Text`
 * components inherit `contentColor` in the draw phase without recomposing.
 *
 * @param onClick The callback when the [FloatingActionButton] is clicked.
 * @param modifier The modifier to be applied to the [FloatingActionButton].
 * @param enabled Whether the [FloatingActionButton] is enabled.
 * @param style The [MiuixStyle] overrides applied on top of default and theme FAB styles.
 * @param interactionSource An optional hoisted [MutableInteractionSource] for observing interactions.
 * @param indication The [Indication] to be shown when interacted with.
 * @param content The [Composable] content of the [FloatingActionButton].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val themeStyle = MiuixTheme.styles.floatingActionButton
    val mergedStyle = remember(themeStyle, style) {
        FloatingActionButtonDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { state ->
        state.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    // Preserve baseline LocalContentColor (onPrimary) for non-Miuix children while Miuix Text/Icon
    // still override it in the draw phase via ProvideMiuixStyleContent.
    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onPrimary) {
        ProvideMiuixStyleContent(resolver) {
            Box(
                modifier = modifier
                    .semantics { role = Role.Button }
                    .then(styleModifiers.outer)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = indication,
                        enabled = enabled,
                        onClick = onClick,
                    )
                    .then(styleModifiers.overlay),
                contentAlignment = Alignment.Center,
                propagateMinConstraints = true,
            ) {
                Box(
                    modifier = styleModifiers.contentPadding,
                    contentAlignment = Alignment.Center,
                ) {
                    content()
                }
            }
        }
    }
}

internal fun fabShadow(elevation: Dp): Shadow = if (elevation > 0.dp) {
    Shadow(
        radius = elevation * 2f,
        color = Color.Black.copy(alpha = 0.22f),
        offset = DpOffset(0.dp, elevation * 0.5f),
    )
} else {
    Shadow(radius = 0.dp, color = Color.Transparent)
}

/** Contains default values used by [FloatingActionButton]. */
object FloatingActionButtonDefaults {
    /** The default minimum width of the [FloatingActionButton]. */
    val MinWidth = 60.dp

    /** The default minimum height of the [FloatingActionButton]. */
    val MinHeight = 60.dp

    /** The default corner radius of the [FloatingActionButton] (circular for default bounds). */
    val CornerRadius = 30.dp

    /** The default shadow elevation of the [FloatingActionButton]. */
    val ShadowElevation = 4.dp

    /**
     * Default [MiuixStyle] for [FloatingActionButton].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        minSize(width = MinWidth, height = MinHeight)
        cornerRadius(CornerRadius)
        background(colors.primary)
        contentColor(colors.onPrimary)
        dropShadow(fabShadow(ShadowElevation))
        clip(true)
        disabled {
            background(colors.disabledPrimaryButton)
            contentColor(colors.disabledOnPrimaryButton)
        }
    }
}
