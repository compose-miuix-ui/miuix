// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A [Surface] component with Miuix style.
 *
 * Styles are merged from [SurfaceDefaults.DefaultStyle] -> `MiuixTheme.styles.surface` -> [style].
 * Descendant Miuix `Text` and `Icon` components inherit `contentColor` in the draw phase without
 * recomposing.
 *
 * @param modifier The modifier to be applied to the [Surface].
 * @param style The [MiuixStyle] overrides applied on top of default and theme surface styles.
 * @param content The [Composable] content of the [Surface].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.surface
    val mergedStyle = remember(themeStyle, style) {
        SurfaceDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .semantics(mergeDescendants = false) { isTraversalGroup = true }
                .then(styleModifiers.outer)
                .then(styleModifiers.overlay),
            propagateMinConstraints = true,
        ) {
            Box(
                modifier = styleModifiers.contentPadding,
                propagateMinConstraints = true,
            ) {
                content()
            }
        }
    }
}

/**
 * A clickable [Surface] component with Miuix style.
 *
 * Styles are merged from [SurfaceDefaults.DefaultStyle] -> `MiuixTheme.styles.surface` -> [style].
 * State changes (`pressed`, `hovered`, `focused`, `disabled`) resolve in layout and draw phases
 * without recomposing [content].
 *
 * @param onClick The callback when the [Surface] is clicked.
 * @param modifier The modifier to be applied to the [Surface].
 * @param enabled Whether the [Surface] is enabled.
 * @param style The [MiuixStyle] overrides applied on top of default and theme surface styles.
 * @param interactionSource The [MutableInteractionSource] to be used for the [Surface].
 * @param indication The [Indication] to be used for the [Surface].
 * @param content The [Composable] content of the [Surface].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun Surface(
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
    val themeStyle = MiuixTheme.styles.surface
    val mergedStyle = remember(themeStyle, style) {
        SurfaceDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { state ->
        state.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .then(styleModifiers.outer)
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClick = onClick,
                )
                .then(styleModifiers.overlay),
            propagateMinConstraints = true,
        ) {
            Box(
                modifier = styleModifiers.contentPadding,
                propagateMinConstraints = true,
            ) {
                content()
            }
        }
    }
}

object SurfaceDefaults {
    /** The default [Shape] of the [Surface]. */
    val Shape: Shape = RectangleShape

    /** The default shadow elevation of the [Surface]. */
    val ShadowElevation: Dp = 0.dp

    /**
     * Default [MiuixStyle] for [Surface].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surface)
        contentColor(colors.onSurface)
        cornerRadius(0.dp)
        clip(true)
    }
}
