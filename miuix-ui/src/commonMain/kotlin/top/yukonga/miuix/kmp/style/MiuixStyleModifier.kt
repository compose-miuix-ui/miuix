// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalFoundationStyleApi::class)

package top.yukonga.miuix.kmp.style

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.Breadth
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.StyleProperty
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.foundation.style.StyleResolverScope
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
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.LocalColorSchemeMode
import top.yukonga.miuix.kmp.theme.LocalContentColor

/**
 * Wraps Foundation's [StyleResolver] with unified post-detach draw safety.
 *
 * Reads on a resolver that was never attached to `Modifier.styleResolver` still fail fast with
 * [IllegalStateException] so wiring errors are never masked. Once a resolver has successfully
 * resolved while attached, late draws after detach (e.g., disappearing `LazyColumn` items or
 * exiting `NavDisplay` transitions) gracefully return the caller's cached fallback value.
 */
@InternalMiuixStyleApi
@Stable
class MiuixStyleResolver(
    val raw: StyleResolver,
) {
    @PublishedApi
    internal var hasResolved: Boolean = false

    inline fun <T> resolve(fallback: T, block: StyleResolverScope.() -> T): T = try {
        val value = raw.resolve(block)
        hasResolved = true
        value
    } catch (e: IllegalStateException) {
        if (hasResolved) fallback else throw e
    }

    override fun equals(other: Any?): Boolean = other is MiuixStyleResolver && raw == other.raw

    override fun hashCode(): Int = raw.hashCode()
}

@Stable
internal class MiuixStyledContentScope(
    val resolver: MiuixStyleResolver,
    val baselineContentColor: Color,
    private val fallbackResolver: MiuixStyleResolver? = null,
) {
    private var lastResolvedColor: Color = Color.Unspecified
    private var lastFallbackColor: Color = Color.Unspecified

    fun resolveContentColor(fallback: Color): Color {
        val color = resolver.resolve(lastResolvedColor) { MiuixStyleProperties.ContentColor.value }
        lastResolvedColor = color
        if (color != Color.Unspecified) return color
        val inherited = fallbackResolver?.let { parent ->
            parent.resolve(lastFallbackColor) { MiuixStyleProperties.ContentColor.value }
                .also { lastFallbackColor = it }
        } ?: Color.Unspecified
        return inherited.takeOrElse { fallback }
    }

    override fun equals(other: Any?): Boolean = other is MiuixStyledContentScope &&
        resolver == other.resolver &&
        baselineContentColor == other.baselineContentColor &&
        fallbackResolver == other.fallbackResolver

    override fun hashCode(): Int {
        var result = resolver.hashCode()
        result = 31 * result + baselineContentColor.hashCode()
        result = 31 * result + (fallbackResolver?.hashCode() ?: 0)
        return result
    }
}

internal val LocalMiuixStyledContentScope = compositionLocalOf<MiuixStyledContentScope?> { null }

/**
 * Cached modifier segments bound to a single [MiuixStyleResolver], preserving [Modifier] element
 * identity across unrelated parent recompositions so deferred layout/draw nodes avoid redundant
 * invalidations.
 */
@InternalMiuixStyleApi
@Immutable
class MiuixStyleModifierSet(
    val outer: Modifier,
    val overlay: Modifier,
    val contentPadding: Modifier,
)

/**
 * Remembers a [MiuixStyleResolver] bound to [style] and [styleState].
 */
@InternalMiuixStyleApi
@Composable
fun rememberMiuixStyleResolver(
    style: MiuixStyle,
    styleState: StyleState = remember { MutableStyleState(null) },
): MiuixStyleResolver {
    val commonStyle = remember(style) { style.toInternalCommonStyle() }
    // Colours are snapshot state, but the colour-scheme mode is a static local that resolved values
    // do not observe; a new resolver re-reads `isDynamicColor` when only the mode flips.
    val colorSchemeMode = LocalColorSchemeMode.current
    val raw = remember(commonStyle, styleState, colorSchemeMode) { StyleResolver(commonStyle, styleState) }
    return remember(raw) { MiuixStyleResolver(raw) }
}

/**
 * Remembers a [MiuixStyleResolver] extracting only the [partKey] sub-part from [style], sharing
 * [styleState] with the parent component.
 */
@InternalMiuixStyleApi
@Composable
fun rememberMiuixStylePartResolver(
    style: MiuixStyle,
    partKey: MiuixStylePartKey,
    styleState: StyleState = remember { MutableStyleState(null) },
): MiuixStyleResolver {
    val commonStyle = remember(style, partKey) { style.toPartCommonStyle(partKey) }
    val colorSchemeMode = LocalColorSchemeMode.current
    val raw = remember(commonStyle, styleState, colorSchemeMode) { StyleResolver(commonStyle, styleState) }
    return remember(raw) { MiuixStyleResolver(raw) }
}

/**
 * Binds [resolver] directly to `Modifier.styleResolver` without attaching graphics-layer,
 * placement, surface, border, or padding nodes — useful for sub-parts rendered inside a parent
 * `Canvas` / `drawBehind` block (such as `SliderDefaults.ThumbPart` and `KeyPointPart`).
 */
@InternalMiuixStyleApi
fun Modifier.bindMiuixStyleResolver(resolver: MiuixStyleResolver): Modifier = this.styleResolver(resolver.raw)

/**
 * Lightweight modifier binding [resolver] plus optional graphics-layer transforms for non-surface
 * leaf sub-parts (such as `TextFieldDefaults.LabelPart`) without attaching surface, border,
 * shadow, or padding nodes.
 */
@InternalMiuixStyleApi
@Composable
fun rememberMiuixStyleNodeModifier(resolver: MiuixStyleResolver): Modifier = remember(resolver) {
    Modifier
        .styleResolver(resolver.raw)
        .miuixGraphicsLayer(resolver)
}

/**
 * Layout-capable modifier binding [resolver], optional graphics-layer transforms, and `placement`
 * sizing without surface/border/shadow/padding nodes — suited for custom-drawn indicators such as
 * `LinearProgressIndicator`, `CircularProgressIndicator`, and `InfiniteProgressIndicator`.
 */
@InternalMiuixStyleApi
@Composable
fun rememberMiuixStyleLayoutModifier(resolver: MiuixStyleResolver): Modifier = remember(resolver) {
    Modifier
        .styleResolver(resolver.raw)
        .miuixGraphicsLayer(resolver)
        .miuixPlacement(resolver)
}

/**
 * Remembers cached [MiuixStyleModifierSet] segments for surface-bearing components.
 */
@InternalMiuixStyleApi
@Composable
fun rememberMiuixStyleModifiers(resolver: MiuixStyleResolver): MiuixStyleModifierSet = remember(resolver) {
    val contentPaddingValues = MiuixStylePaddingValues(
        resolver = resolver,
        start = MiuixStyleProperties.ContentPaddingStart,
        top = MiuixStyleProperties.ContentPaddingTop,
        end = MiuixStyleProperties.ContentPaddingEnd,
        bottom = MiuixStyleProperties.ContentPaddingBottom,
    )

    var lastBgColor = Color.Transparent
    var lastBgBrush: Brush? = null
    var lastTopStart = 0.dp
    var lastTopEnd = 0.dp
    var lastBottomEnd = 0.dp
    var lastBottomStart = 0.dp
    var lastExtension = SquircleDefaults.Extension
    var lastClip = false
    var lastBorderWidth = 0.dp
    var lastBorderColor = Color.Transparent
    var lastBorderBrush: Brush? = null

    val outer = Modifier
        .styleResolver(resolver.raw)
        .miuixGraphicsLayer(resolver)
        .miuixPlacement(resolver)
        .appearance {
            resolver.resolve(Unit) {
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
            color = {
                resolver.resolve(lastBgColor) { MiuixStyleProperties.Background.value.asColor() }
                    .also { lastBgColor = it }
            },
            topStart = {
                resolver.resolve(lastTopStart) { MiuixStyleProperties.CornerTopStart.value }
                    .also { lastTopStart = it }
            },
            topEnd = {
                resolver.resolve(lastTopEnd) { MiuixStyleProperties.CornerTopEnd.value }
                    .also { lastTopEnd = it }
            },
            bottomEnd = {
                resolver.resolve(lastBottomEnd) { MiuixStyleProperties.CornerBottomEnd.value }
                    .also { lastBottomEnd = it }
            },
            bottomStart = {
                resolver.resolve(lastBottomStart) { MiuixStyleProperties.CornerBottomStart.value }
                    .also { lastBottomStart = it }
            },
            extension = {
                resolver.resolve(lastExtension) { MiuixStyleProperties.SquircleExtension.value }
                    .also { lastExtension = it }
            },
            clip = {
                resolver.resolve(lastClip) { MiuixStyleProperties.Clip.value }
                    .also { lastClip = it }
            },
            brush = {
                resolver.resolve(lastBgBrush) { MiuixStyleProperties.Background.value.brushOrNull() }
                    .also { lastBgBrush = it }
            },
        )

    val overlay = Modifier.squircleBorder(
        width = {
            resolver.resolve(lastBorderWidth) { MiuixStyleProperties.BorderWidth.value }
                .also { lastBorderWidth = it }
        },
        color = {
            resolver.resolve(lastBorderColor) { MiuixStyleProperties.BorderFill.value.asColor() }
                .also { lastBorderColor = it }
        },
        topStart = {
            resolver.resolve(lastTopStart) { MiuixStyleProperties.CornerTopStart.value }
                .also { lastTopStart = it }
        },
        topEnd = {
            resolver.resolve(lastTopEnd) { MiuixStyleProperties.CornerTopEnd.value }
                .also { lastTopEnd = it }
        },
        bottomEnd = {
            resolver.resolve(lastBottomEnd) { MiuixStyleProperties.CornerBottomEnd.value }
                .also { lastBottomEnd = it }
        },
        bottomStart = {
            resolver.resolve(lastBottomStart) { MiuixStyleProperties.CornerBottomStart.value }
                .also { lastBottomStart = it }
        },
        extension = {
            resolver.resolve(lastExtension) { MiuixStyleProperties.SquircleExtension.value }
                .also { lastExtension = it }
        },
        brush = {
            resolver.resolve(lastBorderBrush) { MiuixStyleProperties.BorderFill.value.brushOrNull() }
                .also { lastBorderBrush = it }
        },
    )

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
@InternalMiuixStyleApi
@Composable
fun ProvideMiuixStyleContent(
    resolver: MiuixStyleResolver,
    fallbackResolver: MiuixStyleResolver? = null,
    content: @Composable () -> Unit,
) {
    val baseline = LocalContentColor.current
    val scope = remember(resolver, baseline, fallbackResolver) {
        MiuixStyledContentScope(resolver, baseline, fallbackResolver)
    }
    CompositionLocalProvider(
        LocalMiuixStyledContentScope provides scope,
        content = content,
    )
}

private fun Modifier.miuixPlacement(resolver: MiuixStyleResolver): Modifier = placement {
    resolver.resolve(Unit) {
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

private fun Modifier.miuixGraphicsLayer(resolver: MiuixStyleResolver): Modifier {
    var lastNeeded = false
    return graphicsLayer(
        {
            resolver.resolve(lastNeeded) { anySet(MiuixStyleProperties.GraphicsLayerPropertySet) }
                .also { lastNeeded = it }
        },
    ) {
        resolver.resolve(Unit) {
            alpha = MiuixStyleProperties.Alpha.value
            scaleX = MiuixStyleProperties.ScaleX.value
            scaleY = MiuixStyleProperties.ScaleY.value
            translationX = MiuixStyleProperties.TranslationX.value
            translationY = MiuixStyleProperties.TranslationY.value
            rotationZ = MiuixStyleProperties.RotationZ.value
            val ox = MiuixStyleProperties.TransformOriginX.value
            val oy = MiuixStyleProperties.TransformOriginY.value
            if (ox != 0.5f || oy != 0.5f) {
                transformOrigin = TransformOrigin(ox, oy)
            }
        }
    }
}

/**
 * [PaddingValues] read from [this] resolver's `contentPadding` during layout. Sides that are
 * excluded resolve to zero, so a host can apply horizontal and bottom padding separately.
 */
@InternalMiuixStyleApi
fun MiuixStyleResolver.contentPaddingValues(
    start: Boolean = true,
    top: Boolean = true,
    end: Boolean = true,
    bottom: Boolean = true,
): PaddingValues = MiuixStylePaddingValues(
    resolver = this,
    start = MiuixStyleProperties.ContentPaddingStart.takeIf { start },
    top = MiuixStyleProperties.ContentPaddingTop.takeIf { top },
    end = MiuixStyleProperties.ContentPaddingEnd.takeIf { end },
    bottom = MiuixStyleProperties.ContentPaddingBottom.takeIf { bottom },
)

private class MiuixStylePaddingValues(
    private val resolver: MiuixStyleResolver,
    private val start: StyleProperty<Dp>?,
    private val top: StyleProperty<Dp>?,
    private val end: StyleProperty<Dp>?,
    private val bottom: StyleProperty<Dp>?,
) : PaddingValues {
    private var lastLeft = 0.dp
    private var lastTop = 0.dp
    private var lastRight = 0.dp
    private var lastBottom = 0.dp

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        val property = (if (layoutDirection == LayoutDirection.Rtl) end else start) ?: return 0.dp
        return resolver.resolve(lastLeft) { property.value.takeOrElse { 0.dp } }.also { lastLeft = it }
    }

    override fun calculateTopPadding(): Dp {
        val property = top ?: return 0.dp
        return resolver.resolve(lastTop) { property.value.takeOrElse { 0.dp } }.also { lastTop = it }
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        val property = (if (layoutDirection == LayoutDirection.Rtl) start else end) ?: return 0.dp
        return resolver.resolve(lastRight) { property.value.takeOrElse { 0.dp } }.also { lastRight = it }
    }

    override fun calculateBottomPadding(): Dp {
        val property = bottom ?: return 0.dp
        return resolver.resolve(lastBottom) { property.value.takeOrElse { 0.dp } }.also { lastBottom = it }
    }

    override fun equals(other: Any?): Boolean = other is MiuixStylePaddingValues &&
        resolver == other.resolver &&
        start == other.start &&
        top == other.top &&
        end == other.end &&
        bottom == other.bottom

    override fun hashCode(): Int {
        var result = resolver.hashCode()
        result = 31 * result + (start?.hashCode() ?: 0)
        result = 31 * result + (top?.hashCode() ?: 0)
        result = 31 * result + (end?.hashCode() ?: 0)
        result = 31 * result + (bottom?.hashCode() ?: 0)
        return result
    }
}

@InternalMiuixStyleApi
fun Fill.brushOrNull(): Brush? = if (this is Fill.Brush) brush else null

@InternalMiuixStyleApi
fun Breadth.dpOrNull(): Dp? = if (this is Breadth.Distance) value else null
