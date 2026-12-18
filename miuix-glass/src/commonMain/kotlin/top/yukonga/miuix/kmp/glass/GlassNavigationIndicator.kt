// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class, InternalMiuixStyleApi::class)

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.style.InternalMiuixStyleApi
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.MiuixStyleResolver
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver

/**
 * The selected destination's own surface, shared by the glass navigation bar and
 * [GlassNavigationRail].
 *
 * It is only ever a tint of the glass under it: this composable draws a capsule and owns the press
 * feedback (the fill and the pressed scale). Size and placement belong to the caller, so the same
 * surface can hug an icon, stretch across a destination or travel between rows.
 *
 * The fill is the `background` of [partKey] in [style], resolved while drawing with [pressed] as
 * the style's `pressed` state, so `pressed { animate { background(...) } }` drives the press tint.
 *
 * @param pressed Whether the destination the indicator covers is held down.
 * @param style The owning component's merged [MiuixStyle].
 * @param partKey The part of [style] that holds the indicator fill.
 * @param modifier The modifier sizing and placing the indicator.
 * @param height The indicator's own height, used to derive the pressed scale.
 * @param scaleOnPress Whether a press scales the indicator down. Disable it when the press belongs
 *   to a row the indicator only spans visually, so the press feedback does not move the indicator.
 */
@Composable
internal fun GlassNavigationIndicator(
    pressed: Boolean,
    style: MiuixStyle,
    partKey: MiuixStylePartKey,
    modifier: Modifier = Modifier,
    height: Dp = GlassNavigationBarDefaults.Height - GlassNavigationBarDefaults.IndicatorPaddingVertical * 2,
    scaleOnPress: Boolean = true,
) {
    val density = LocalDensity.current
    val scale = animateFloatAsState(
        targetValue = if (pressed && scaleOnPress) {
            glassPressScale(with(density) { height.toPx() }, density.density)
        } else {
            1f
        },
        animationSpec = if (pressed) GlassMotion.pressDown() else GlassMotion.pressUp(),
        label = "glassNavigationIndicatorPress",
    )
    val styleState = rememberUpdatedStyleState(null) { state ->
        state.isPressed = pressed
    }
    val resolver = rememberMiuixStylePartResolver(style, partKey, styleState)
    Box(
        modifier = modifier
            .bindMiuixStyleResolver(resolver)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .drawBehind {
                // A late draw after detach keeps the capsule clear rather than throwing.
                val fill = resolver.resolve(Color.Transparent) { MiuixStyleProperties.Background.value.asColor() }
                if (fill.isSpecified) drawRect(fill)
            },
    )
}

/**
 * A destination tint read from [resolver]'s `contentColor` while drawing, so a selection change
 * animates through the style instead of recomposing. Bind [resolver] to the destination's node.
 */
@Stable
internal class GlassStyledTint(val resolver: MiuixStyleResolver) : ColorProducer {
    private var last = Color.Unspecified

    override fun invoke(): Color = resolver.resolve(last) { MiuixStyleProperties.ContentColor.value }
        .also { last = it }
}

/** The [partKey] tint of [style] with [selected] as the style's `selected` state. */
@Composable
internal fun rememberGlassStyledTint(style: MiuixStyle, partKey: MiuixStylePartKey, selected: Boolean): GlassStyledTint {
    val styleState = rememberUpdatedStyleState(null) { state ->
        state.isSelected = selected
    }
    val resolver = rememberMiuixStylePartResolver(style, partKey, styleState)
    return remember(resolver) { GlassStyledTint(resolver) }
}
