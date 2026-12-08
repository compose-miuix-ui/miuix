// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check")

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val FAB_DEPRECATION_MESSAGE =
    "Use the style-based FloatingActionButton(onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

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
    val currentOnClick by rememberUpdatedState(onClick)
    val themeStyle = MiuixTheme.styles.floatingActionButton
    val mergedStyle = remember(themeStyle, style) {
        FloatingActionButtonDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { state ->
        state.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val styleModifiers = rememberMiuixStyleModifiers(resolver)

    ProvideMiuixStyleContent(resolver) {
        Box(
            modifier = modifier
                .semantics { role = Role.Button }
                .then(styleModifiers.outer)
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClick = { currentOnClick() },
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

@Suppress("DEPRECATION")
@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape,
    containerColor: Color = MiuixTheme.colorScheme.primary,
    shadowElevation: Dp = FloatingActionButtonDefaults.ShadowElevation,
    minWidth: Dp = FloatingActionButtonDefaults.MinWidth,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .semantics { role = Role.Button },
        shape = shape,
        color = containerColor,
        contentColor = MiuixTheme.colorScheme.onPrimary,
        shadowElevation = shadowElevation,
    ) {
        Box(
            modifier = Modifier.defaultMinSize(
                minWidth = minWidth,
                minHeight = minHeight,
            ),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    shadowElevation: Dp = FloatingActionButtonDefaults.ShadowElevation,
    minWidth: Dp = FloatingActionButtonDefaults.MinWidth,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(containerColor, shadowElevation, minWidth, minHeight) {
        MiuixStyle {
            background(containerColor)
            minSize(width = minWidth, height = minHeight)
            dropShadow(fabShadow(shadowElevation))
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shadowElevation: Dp,
    minWidth: Dp = FloatingActionButtonDefaults.MinWidth,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation, minWidth, minHeight) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
            dropShadow(fabShadow(shadowElevation))
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp,
    minHeight: Dp = FloatingActionButtonDefaults.MinHeight,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth, minHeight) {
        MiuixStyle {
            minSize(width = minWidth, height = minHeight)
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = FAB_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight) {
        MiuixStyle {
            minHeight(minHeight)
        }
    }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

private fun fabShadow(elevation: Dp): Shadow = if (elevation > 0.dp) {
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
