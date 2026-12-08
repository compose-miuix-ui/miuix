// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class)

package top.yukonga.miuix.kmp.style

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.StyleProperty
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.foundation.style.StyleState
import androidx.compose.foundation.style.appearance
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.foundation.style.placement
import androidx.compose.foundation.style.styleResolver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.LocalContentColor

@Stable
internal class MiuixStyledContentScope(
    val resolver: StyleResolver,
    val baselineContentColor: Color,
) {
    private var lastResolvedColor: Color = Color.Unspecified
    private var hasResolved: Boolean = false

    fun resolveContentColor(fallback: Color): Color = try {
        val color = resolver.resolve { MiuixStyleProperties.ContentColor.value }
        lastResolvedColor = color
        hasResolved = true
        color.takeOrElse { fallback }
    } catch (e: IllegalStateException) {
        // Tolerate late draws after detach (e.g., disappearing LazyColumn items or exiting
        // NavDisplay transitions), while failing loudly if the resolver was never bound.
        if (hasResolved) lastResolvedColor.takeOrElse { fallback } else throw e
    }

    override fun equals(other: Any?): Boolean = other is MiuixStyledContentScope &&
        resolver == other.resolver &&
        baselineContentColor == other.baselineContentColor

    override fun hashCode(): Int = 31 * resolver.hashCode() + baselineContentColor.hashCode()
}

internal val LocalMiuixStyledContentScope = compositionLocalOf<MiuixStyledContentScope?> { null }

/**
 * Cached modifier segments bound to a single [StyleResolver], preserving [ModifierNodeElement]
 * identity across unrelated parent recompositions so deferred layout/draw nodes avoid redundant
 * invalidations.
 */
@Immutable
internal class MiuixStyleModifierSet(
    val outer: Modifier,
    val overlay: Modifier,
    val contentPadding: Modifier,
)

/**
 * Remembers a [StyleResolver] bound to [style] and [styleState].
 */
@Composable
internal fun rememberMiuixStyleResolver(
    style: MiuixStyle,
    styleState: StyleState = remember { MutableStyleState(null) },
): StyleResolver {
    val commonStyle = remember(style) { style.toInternalCommonStyle() }
    return remember(commonStyle, styleState) { StyleResolver(commonStyle, styleState) }
}

/**
 * Remembers a [StyleResolver] extracting only the [partKey] sub-part from [style], sharing
 * [styleState] with the parent component.
 */
@Composable
internal fun rememberMiuixStylePartResolver(
    style: MiuixStyle,
    partKey: MiuixStylePartKey,
    styleState: StyleState = remember { MutableStyleState(null) },
): StyleResolver {
    val commonStyle = remember(style, partKey) { style.toPartCommonStyle(partKey) }
    return remember(commonStyle, styleState) { StyleResolver(commonStyle, styleState) }
}

/**
 * Remembers cached [MiuixStyleModifierSet] segments for [resolver].
 */
@Composable
internal fun rememberMiuixStyleModifiers(resolver: StyleResolver): MiuixStyleModifierSet = remember(resolver) {
    val externalPadding = MiuixStylePaddingValues(
        resolver = resolver,
        start = MiuixStyleProperties.ExternalPaddingStart,
        top = MiuixStyleProperties.ExternalPaddingTop,
        end = MiuixStyleProperties.ExternalPaddingEnd,
        bottom = MiuixStyleProperties.ExternalPaddingBottom,
    )
    val contentPaddingValues = MiuixStylePaddingValues(
        resolver = resolver,
        start = MiuixStyleProperties.ContentPaddingStart,
        top = MiuixStyleProperties.ContentPaddingTop,
        end = MiuixStyleProperties.ContentPaddingEnd,
        bottom = MiuixStyleProperties.ContentPaddingBottom,
    )
    val outer = Modifier
        .styleResolver(resolver)
        .padding(externalPadding)
        .graphicsLayer(
            { resolver.resolve { anySet(MiuixStyleProperties.GraphicsLayerPropertySet) } },
        ) {
            resolver.resolve {
                alpha = MiuixStyleProperties.Alpha.value
                scaleX = MiuixStyleProperties.ScaleX.value
                scaleY = MiuixStyleProperties.ScaleY.value
                translationX = MiuixStyleProperties.TranslationX.value
                translationY = MiuixStyleProperties.TranslationY.value
                rotationX = MiuixStyleProperties.RotationX.value
                rotationY = MiuixStyleProperties.RotationY.value
                rotationZ = MiuixStyleProperties.RotationZ.value
                val ox = MiuixStyleProperties.TransformOriginX.value
                val oy = MiuixStyleProperties.TransformOriginY.value
                if (ox != 0.5f || oy != 0.5f) {
                    transformOrigin = TransformOrigin(ox, oy)
                }
            }
        }
        .placement {
            resolver.resolve {
                if (anySet(MiuixStyleProperties.PlacementPropertySet)) {
                    width = MiuixStyleProperties.Width.value
                    height = MiuixStyleProperties.Height.value
                    minWidth = MiuixStyleProperties.MinWidth.value
                    maxWidth = MiuixStyleProperties.MaxWidth.value
                    minHeight = MiuixStyleProperties.MinHeight.value
                    maxHeight = MiuixStyleProperties.MaxHeight.value
                }
            }
        }
        .appearance {
            resolver.resolve {
                if (MiuixStyleProperties.DropShadow.isSet) {
                    dropShadow = MiuixStyleProperties.DropShadow.value
                    val ts = MiuixStyleProperties.CornerTopStart.value
                    val te = MiuixStyleProperties.CornerTopEnd.value
                    val be = MiuixStyleProperties.CornerBottomEnd.value
                    val bs = MiuixStyleProperties.CornerBottomStart.value
                    if (ts.value > 0f || te.value > 0f || be.value > 0f || bs.value > 0f) {
                        shape = RoundedCornerShape(
                            topStart = ts.coerceAtLeast(0.dp),
                            topEnd = te.coerceAtLeast(0.dp),
                            bottomEnd = be.coerceAtLeast(0.dp),
                            bottomStart = bs.coerceAtLeast(0.dp),
                        )
                    }
                }
            }
        }
        .squircleSurface(
            color = { resolver.resolve { MiuixStyleProperties.Background.value.asColor() } },
            topStart = { resolver.resolve { MiuixStyleProperties.CornerTopStart.value } },
            topEnd = { resolver.resolve { MiuixStyleProperties.CornerTopEnd.value } },
            bottomEnd = { resolver.resolve { MiuixStyleProperties.CornerBottomEnd.value } },
            bottomStart = { resolver.resolve { MiuixStyleProperties.CornerBottomStart.value } },
            extension = { resolver.resolve { MiuixStyleProperties.SquircleExtension.value } },
            clip = { resolver.resolve { MiuixStyleProperties.Clip.value } },
            brush = { resolver.resolve { MiuixStyleProperties.Background.value.brushOrNull() } },
        )

    val overlay = Modifier
        .squircleBorder(
            width = { resolver.resolve { MiuixStyleProperties.BorderWidth.value } },
            color = { resolver.resolve { MiuixStyleProperties.BorderFill.value.asColor() } },
            topStart = { resolver.resolve { MiuixStyleProperties.CornerTopStart.value } },
            topEnd = { resolver.resolve { MiuixStyleProperties.CornerTopEnd.value } },
            bottomEnd = { resolver.resolve { MiuixStyleProperties.CornerBottomEnd.value } },
            bottomStart = { resolver.resolve { MiuixStyleProperties.CornerBottomStart.value } },
            extension = { resolver.resolve { MiuixStyleProperties.SquircleExtension.value } },
            brush = { resolver.resolve { MiuixStyleProperties.BorderFill.value.brushOrNull() } },
        )
        .then(StyleForegroundElement(resolver))

    MiuixStyleModifierSet(
        outer = outer,
        overlay = overlay,
        contentPadding = Modifier.padding(contentPaddingValues),
    )
}

/**
 * Provides [resolver] to descendant Miuix content leaves (such as `Text` and `Icon`) so they can
 * read [MiuixStyleProperties.ContentColor] during the draw phase without recomposing while still
 * honoring any explicit inner [LocalContentColor] override.
 */
@Composable
internal fun ProvideMiuixStyleContent(
    resolver: StyleResolver,
    content: @Composable () -> Unit,
) {
    val baseline = LocalContentColor.current
    val scope = remember(resolver, baseline) { MiuixStyledContentScope(resolver, baseline) }
    CompositionLocalProvider(
        LocalMiuixStyledContentScope provides scope,
        content = content,
    )
}

private data class MiuixStylePaddingValues(
    private val resolver: StyleResolver,
    private val start: StyleProperty<Dp>,
    private val top: StyleProperty<Dp>,
    private val end: StyleProperty<Dp>,
    private val bottom: StyleProperty<Dp>,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = resolver.resolve {
        val property = if (layoutDirection == LayoutDirection.Rtl) end else start
        property.value.takeOrElse { 0.dp }
    }

    override fun calculateTopPadding(): Dp = resolver.resolve {
        top.value.takeOrElse { 0.dp }
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = resolver.resolve {
        val property = if (layoutDirection == LayoutDirection.Rtl) start else end
        property.value.takeOrElse { 0.dp }
    }

    override fun calculateBottomPadding(): Dp = resolver.resolve {
        bottom.value.takeOrElse { 0.dp }
    }
}

private data class StyleForegroundElement(
    val resolver: StyleResolver,
) : ModifierNodeElement<StyleForegroundNode>() {
    override fun create(): StyleForegroundNode = StyleForegroundNode(resolver)

    override fun update(node: StyleForegroundNode) {
        node.updateResolver(resolver)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "miuixStyleForeground"
    }
}

private class StyleForegroundNode(
    private var resolver: StyleResolver,
) : Modifier.Node(),
    DrawModifierNode {

    fun updateResolver(resolver: StyleResolver) {
        if (this.resolver != resolver) {
            this.resolver = resolver
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val fill = resolver.resolve { MiuixStyleProperties.Foreground.value }
        val brush = fill.brushOrNull()
        if (brush != null) {
            drawRect(brush = brush)
        } else {
            val color = fill.asColor()
            if (color.isSpecified && color.alpha > 0f) {
                drawRect(color = color)
            }
        }
    }
}

private fun Fill.brushOrNull(): Brush? = if (this is Fill.Brush) brush else null
