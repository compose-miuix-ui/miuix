// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check")

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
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

private const val SURFACE_DEPRECATION_MESSAGE =
    "Use the style-based Surface(modifier, style, content) or Surface(onClick, modifier, enabled, style, ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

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

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape,
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    LegacySurface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = shadowElevation,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    color: Color,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, contentColor, border, shadowElevation) {
        MiuixStyle {
            background(color)
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            modifier = modifier,
            style = legacyStyle,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    contentColor: Color,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(contentColor, border, shadowElevation) {
        MiuixStyle {
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            modifier = modifier,
            style = legacyStyle,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    border: BorderStroke?,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(border, shadowElevation) {
        MiuixStyle {
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shadowElevation: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation) {
        MiuixStyle {
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        modifier = modifier,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape,
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    LegacyClickableSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = shadowElevation,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(color, contentColor, border, shadowElevation) {
        MiuixStyle {
            background(color)
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = legacyStyle,
            interactionSource = interactionSource,
            indication = indication,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(contentColor, border, shadowElevation) {
        MiuixStyle {
            contentColor(contentColor)
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = legacyStyle,
            interactionSource = interactionSource,
            indication = indication,
            content = content,
        )
    }
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    border: BorderStroke?,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(border, shadowElevation) {
        MiuixStyle {
            if (border != null) border(border.width, border.brush)
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Deprecated(message = SURFACE_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shadowElevation: Dp,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(shadowElevation) {
        MiuixStyle {
            if (shadowElevation > 0.dp) dropShadow(surfaceShadow(shadowElevation))
        }
    }
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        style = legacyStyle,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

@Composable
private fun LegacySurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    color: Color,
    contentColor: Color,
    border: BorderStroke?,
    shadowElevation: Dp,
    content: @Composable () -> Unit,
) {
    val shadowElevationPx = with(LocalDensity.current) { shadowElevation.toPx() }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .semantics(mergeDescendants = false) { isTraversalGroup = true }
                .surface(
                    shape = shape,
                    backgroundColor = color,
                    border = border,
                    shadowElevation = shadowElevationPx,
                ),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

@Composable
private fun LegacyClickableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    shape: Shape,
    color: Color,
    contentColor: Color,
    border: BorderStroke?,
    shadowElevation: Dp,
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    content: @Composable () -> Unit,
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val shadowElevationPx = with(LocalDensity.current) { shadowElevation.toPx() }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .surface(
                    shape = shape,
                    backgroundColor = color,
                    border = border,
                    shadowElevation = shadowElevationPx,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClick = onClick,
                ),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

@Stable
private fun Modifier.surface(
    shape: Shape,
    backgroundColor: Color,
    border: BorderStroke?,
    shadowElevation: Float,
) = this.then(
    if (shadowElevation > 0f) {
        Modifier.graphicsLayer(
            shadowElevation = shadowElevation,
            shape = shape,
            clip = false,
        )
    } else {
        Modifier
    },
)
    .then(if (border != null) Modifier.border(border, shape) else Modifier)
    .clip(shape)
    .background(color = backgroundColor)

private fun surfaceShadow(elevation: Dp): Shadow = Shadow(
    radius = elevation * 2f,
    color = Color.Black.copy(alpha = 0.2f),
    offset = DpOffset(0.dp, elevation * 0.25f),
)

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
