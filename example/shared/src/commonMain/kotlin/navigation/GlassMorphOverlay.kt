// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.translate
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.sharedtransition.SharedTransitionScopeBox
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.isInDarkTheme
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** Source button geometry and pill style used as the starting endpoint of [GlassMorphOverlay]. */
@Stable
data class GlassMorphAnchor(
    val boundsProvider: () -> Rect?,
    val cornerRadiusPx: Float = 0f,
    val floating: Boolean = false,
)

/** Visual appearance configuration for [GlassMorphOverlay]. */
@Immutable
data class GlassMorphAppearance(
    val glass: Boolean = true,
    val targetCornerRadius: Dp = 0.dp,
    val surfaceColor: Color = Color.Unspecified,
    val style: GlassStyle = GlassDefaults.Style,
    val material: GlassMaterial? = null,
    val stroke: EdgeStroke? = null,
)

/** Factory helpers providing theme-aware defaults for [GlassMorphOverlay]. */
object GlassMorphDefaults {
    @Composable
    fun appearance(
        glass: Boolean = true,
        targetCornerRadius: Dp = 0.dp,
        surfaceColor: Color = MiuixTheme.colorScheme.surface,
        style: GlassStyle = GlassDefaults.style(isInDarkTheme()),
        material: GlassMaterial = GlassPopupDefaults.material(),
        stroke: EdgeStroke? = GlassPopupDefaults.stroke(),
    ): GlassMorphAppearance = remember(glass, targetCornerRadius, surfaceColor, style, material, stroke) {
        GlassMorphAppearance(
            glass = glass,
            targetCornerRadius = targetCornerRadius,
            surfaceColor = surfaceColor,
            style = style,
            material = material,
            stroke = stroke,
        )
    }
}

/**
 * Pure progress-driven liquid-glass morph overlay shared by both `NavDisplay` transitions and
 * standalone `SharedTransitionHost` in-page expansions.
 *
 * Composes three independent layers that all consume the same [evaluateGlassMorphFrame] timeline:
 * 1. [GlassMorphShellLayer]: live refracting `glassPanel`, unclipped drop shadow, and surface veil.
 * 2. [GlassMorphPageLayer]: host-clipped, scaled, and de-blurred destination page (optionally
 *    wrapped in [SharedTransitionScopeBox] for drift-free companion shared elements).
 * 3. [GlassMorphIconLayer]: sibling source icon handoff decoupled from panel opacity.
 */
@Composable
fun GlassMorphOverlay(
    progressProvider: () -> Float,
    anchor: GlassMorphAnchor,
    backdrop: LayerBackdrop?,
    sourceIconContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    sharedScopeKey: Any? = null,
    isTransitioning: Boolean = true,
    appearance: GlassMorphAppearance = GlassMorphDefaults.appearance(),
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val resolvedSurfaceColor = if (appearance.surfaceColor == Color.Unspecified) {
        MiuixTheme.colorScheme.surface
    } else {
        appearance.surfaceColor
    }
    val resolvedMaterial = appearance.material ?: GlassPopupDefaults.material()
    val timings = if (appearance.glass) GlassMorphTimings.Glass else GlassMorphTimings.Plain
    val targetRadiusPx = with(density) { appearance.targetCornerRadius.toPx() }
    val movingRadiusPx = with(density) { MOVING_CORNER_RADIUS_DP.dp.toPx() }

    Box(modifier = modifier.fillMaxSize()) {
        if (isTransitioning) {
            GlassMorphShellLayer(
                progressProvider = progressProvider,
                anchor = anchor,
                backdrop = backdrop,
                appearance = appearance,
                surfaceColor = resolvedSurfaceColor,
                material = resolvedMaterial,
                timings = timings,
                movingRadiusPx = movingRadiusPx,
                targetRadiusPx = targetRadiusPx,
            )
        }

        GlassMorphPageLayer(
            progressProvider = progressProvider,
            anchor = anchor,
            sharedScopeKey = sharedScopeKey,
            isTransitioning = isTransitioning,
            timings = timings,
            movingRadiusPx = movingRadiusPx,
            targetRadiusPx = targetRadiusPx,
            content = content,
        )

        if (isTransitioning && anchor.boundsProvider() != null) {
            GlassMorphIconLayer(
                progressProvider = progressProvider,
                anchor = anchor,
                timings = timings,
                movingRadiusPx = movingRadiusPx,
                targetRadiusPx = targetRadiusPx,
                sourceIconContent = sourceIconContent,
            )
        }
    }
}

/** Layer 1: real-time refracting glass shell with unclipped shadow and progressive surface veil. */
@Composable
private fun GlassMorphShellLayer(
    progressProvider: () -> Float,
    anchor: GlassMorphAnchor,
    backdrop: LayerBackdrop?,
    appearance: GlassMorphAppearance,
    surfaceColor: Color,
    material: GlassMaterial,
    timings: GlassMorphTimings,
    movingRadiusPx: Float,
    targetRadiusPx: Float,
) {
    val frameHolder = remember { GlassMorphFrameHolder() }
    val shellShape = remember(frameHolder) {
        val corner = DynamicMorphCorner(frameHolder)
        GlassShape(corner, corner, corner, corner)
    }
    val buttonMaterial = GlassTopAppBarDefaults.buttonMaterial()
    val buttonStroke = GlassTopAppBarDefaults.buttonStroke()
    val buttonFill = GlassTopAppBarDefaults.buttonFill()

    val outerSurfaceModifier = when {
        anchor.floating -> Modifier.glassPanel(
            backdrop = backdrop,
            shape = shellShape,
            style = appearance.style,
            alpha = 1f,
            material = buttonMaterial,
            stroke = buttonStroke,
            shadow = GlassShadows.Regular,
            shading = false,
            fallback = Modifier
                .clip(shellShape)
                .background(buttonFill),
        )

        appearance.glass -> Modifier.glassPanel(
            backdrop = backdrop,
            shape = shellShape,
            style = appearance.style,
            alpha = 1f,
            material = material,
            stroke = appearance.stroke,
            shadow = GlassShadows.Regular,
            shading = true,
            fallback = Modifier
                .clip(shellShape)
                .background(surfaceColor.copy(alpha = 0.88f)),
        )

        else -> Modifier
    }

    Layout(
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(
                        frameHolder.rect.left.fastRoundToInt(),
                        frameHolder.rect.top.fastRoundToInt(),
                    )
                }
            }
            .graphicsLayer {
                val p = progressProvider().coerceIn(0f, 1f)
                alpha = evaluatePanelAlpha(
                    progress = p,
                    hasAnchor = anchor.boundsProvider() != null,
                    anchorFloating = anchor.floating,
                    timings = timings,
                )
            }
            .then(outerSurfaceModifier),
        content = {
            Box(
                modifier = Modifier
                    .clip(shellShape)
                    .then(
                        if (appearance.glass && anchor.floating) {
                            Modifier
                                .graphicsLayer {
                                    alpha = smoothstep(0f, GLASS_PANEL_BLEND_END, progressProvider())
                                }
                                .glassPanel(
                                    backdrop = backdrop,
                                    shape = shellShape,
                                    style = appearance.style,
                                    alpha = 1f,
                                    material = material,
                                    stroke = appearance.stroke,
                                    shadow = null,
                                    shading = true,
                                    fallback = Modifier.background(surfaceColor.copy(alpha = 0.88f)),
                                )
                        } else {
                            Modifier
                        },
                    )
                    .drawBehind {
                        val veilAlpha = evaluateSurfaceVeilAlpha(
                            progress = progressProvider().coerceIn(0f, 1f),
                            anchorFloating = anchor.floating,
                            timings = timings,
                        )
                        if (veilAlpha > 0f) {
                            drawRect(surfaceColor.copy(alpha = veilAlpha))
                        }
                    },
            )
        },
    ) { measurables, constraints ->
        val hostW = constraints.maxWidth.coerceAtLeast(1)
        val hostH = constraints.maxHeight.coerceAtLeast(1)
        val frame = evaluateGlassMorphFrame(
            progress = progressProvider(),
            anchor = anchor,
            hostWidth = hostW.toFloat(),
            hostHeight = hostH.toFloat(),
            movingRadiusPx = movingRadiusPx,
            targetRadiusPx = targetRadiusPx,
            timings = timings,
        )
        frameHolder.rect = frame.rect
        frameHolder.cornerRadiusPx = frame.cornerRadiusPx

        val panelW = frame.rect.width.fastRoundToInt().coerceAtLeast(1)
        val panelH = frame.rect.height.fastRoundToInt().coerceAtLeast(1)
        val surfacePlaceable = measurables[0].measure(Constraints.fixed(panelW, panelH))
        layout(panelW, panelH) {
            surfacePlaceable.place(0, 0)
        }
    }
}

/**
 * Layer 2: full-size destination page clipped to the live silhouette in host space and scaled /
 * de-blurred inside. Wrapping with [SharedTransitionScopeBox] keeps `outerRestingCoords` fixed at
 * host `(0, 0)` while `contentRootCoords` sits inside `placeWithLayer` for zero-drift flights.
 */
@Composable
private fun GlassMorphPageLayer(
    progressProvider: () -> Float,
    anchor: GlassMorphAnchor,
    sharedScopeKey: Any?,
    isTransitioning: Boolean,
    timings: GlassMorphTimings,
    movingRadiusPx: Float,
    targetRadiusPx: Float,
    content: @Composable () -> Unit,
) {
    val clipHolder = remember { GlassMorphFrameHolder() }
    val hostClipShape = remember(clipHolder) {
        val corner = DynamicMorphCorner(clipHolder)
        DynamicHostMorphShape(GlassShape(corner, corner, corner, corner), clipHolder)
    }
    val preserveRecording = sharedScopeKey != null

    val pageTransformModifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
            val p = progressProvider().coerceIn(0f, 1f)
            val shouldClip = isTransitioning && p < 0.999f
            if (shouldClip && size.width > 0f && size.height > 0f) {
                val frame = evaluateGlassMorphFrame(
                    progress = p,
                    anchor = anchor,
                    hostWidth = size.width,
                    hostHeight = size.height,
                    movingRadiusPx = movingRadiusPx,
                    targetRadiusPx = targetRadiusPx,
                    timings = timings,
                )
                clipHolder.rect = frame.rect
                clipHolder.cornerRadiusPx = frame.cornerRadiusPx
            }
            shape = hostClipShape
            clip = shouldClip
            alpha = if (!isTransitioning) {
                1f
            } else {
                val raw = evaluatePanelAlpha(
                    progress = p,
                    hasAnchor = anchor.boundsProvider() != null,
                    anchorFloating = anchor.floating,
                    timings = timings,
                )
                if (preserveRecording) raw.coerceAtLeast(RECORDING_MIN_ALPHA) else raw
            }
        }
        .layout { measurable, constraints ->
            val hostW = constraints.maxWidth.coerceAtLeast(1)
            val hostH = constraints.maxHeight.coerceAtLeast(1)
            val pagePlaceable = measurable.measure(Constraints.fixed(hostW, hostH))
            layout(hostW, hostH) {
                val p = progressProvider().coerceIn(0f, 1f)
                if (!isTransitioning || p >= 0.999f) {
                    pagePlaceable.place(0, 0)
                    return@layout
                }
                val frame = evaluateGlassMorphFrame(
                    progress = p,
                    anchor = anchor,
                    hostWidth = hostW.toFloat(),
                    hostHeight = hostH.toFloat(),
                    movingRadiusPx = movingRadiusPx,
                    targetRadiusPx = targetRadiusPx,
                    timings = timings,
                )
                val contentAlpha = if (preserveRecording) {
                    frame.contentAlpha.coerceAtLeast(RECORDING_MIN_ALPHA)
                } else {
                    frame.contentAlpha
                }
                val centeredX = (frame.rect.width - hostW * frame.contentScale) * 0.5f
                pagePlaceable.placeWithLayer(0, 0) {
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = frame.rect.left + centeredX
                    translationY = frame.rect.top
                    scaleX = frame.contentScale
                    scaleY = frame.contentScale
                    alpha = contentAlpha
                    renderEffect = if (frame.contentBlurPx > 0.5f) {
                        BlurEffect(frame.contentBlurPx, frame.contentBlurPx, TileMode.Decal)
                    } else {
                        null
                    }
                }
            }
        }

    val pageHost: @Composable (@Composable () -> Unit) -> Unit = if (sharedScopeKey != null) {
        { inner ->
            SharedTransitionScopeBox(
                scopeKey = sharedScopeKey,
                modifier = Modifier.fillMaxSize(),
                contentModifier = pageTransformModifier,
                entryAlpha = {
                    if (!isTransitioning) {
                        1f
                    } else {
                        smoothstep(timings.contentFadeStart, timings.contentFadeEnd, progressProvider().coerceIn(0f, 1f))
                    }
                },
            ) {
                inner()
            }
        }
    } else {
        { inner ->
            Box(modifier = pageTransformModifier) {
                inner()
            }
        }
    }
    pageHost(content)
}

/** Layer 3: independent sibling copy of the source button icon for seamless bare-icon handoff. */
@Composable
private fun GlassMorphIconLayer(
    progressProvider: () -> Float,
    anchor: GlassMorphAnchor,
    timings: GlassMorphTimings,
    movingRadiusPx: Float,
    targetRadiusPx: Float,
    sourceIconContent: @Composable () -> Unit,
) {
    val hostSize = remember { GlassHostSizeHolder() }
    val initialAnchor = anchor.boundsProvider() ?: return
    Box(
        modifier = Modifier
            .layout { measurable, constraints ->
                val localAnchor = anchor.boundsProvider() ?: initialAnchor
                hostSize.width = constraints.maxWidth.coerceAtLeast(1)
                hostSize.height = constraints.maxHeight.coerceAtLeast(1)
                val iconW = localAnchor.width.fastRoundToInt().coerceAtLeast(1)
                val iconH = localAnchor.height.fastRoundToInt().coerceAtLeast(1)
                val placeable = measurable.measure(Constraints.fixed(iconW, iconH))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(
                        localAnchor.left.fastRoundToInt(),
                        localAnchor.top.fastRoundToInt(),
                    )
                }
            }
            .graphicsLayer {
                val p = progressProvider().coerceIn(0f, 1f)
                val localAnchor = anchor.boundsProvider()
                val hostW = hostSize.width.toFloat()
                val hostH = hostSize.height.toFloat()
                val frame = evaluateGlassMorphFrame(
                    progress = p,
                    anchor = anchor,
                    hostWidth = hostW.coerceAtLeast(1f),
                    hostHeight = hostH.coerceAtLeast(1f),
                    movingRadiusPx = movingRadiusPx,
                    targetRadiusPx = targetRadiusPx,
                    timings = timings,
                )
                if (p <= 0f || frame.iconOut >= 0.999f || localAnchor == null || hostW <= 0f || hostH <= 0f) {
                    alpha = 0f
                    return@graphicsLayer
                }
                translationX = frame.rect.center.x - localAnchor.center.x
                translationY = frame.rect.center.y - localAnchor.center.y
                transformOrigin = TransformOrigin(0.5f, 0.5f)
                scaleX = frame.iconScale
                scaleY = frame.iconScale
                alpha = 1f - frame.iconOut
                renderEffect = if (frame.iconBlurPx > 0.5f) {
                    BlurEffect(frame.iconBlurPx, frame.iconBlurPx, TileMode.Decal)
                } else {
                    null
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        sourceIconContent()
    }
}

// ---------------------------------------------------------------------------
// Timeline specification & pure per-frame geometry / opacity evaluator
// ---------------------------------------------------------------------------

/** Groups every normalized `[0f, 1f]` phase window for glass vs plain morph modes. */
@Immutable
private data class GlassMorphTimings(
    val iconFadeEnd: Float,
    val iconMaxScale: Float,
    val iconMaxBlurPx: Float,
    val contentFadeStart: Float,
    val contentFadeEnd: Float,
    val contentBlurEnd: Float,
    val contentMaxBlurPx: Float,
    val veilStart: Float,
    val veilEnd: Float,
    val opaqueVeilWhenBare: Boolean,
) {
    companion object {
        val Glass = GlassMorphTimings(
            iconFadeEnd = 0.34f,
            iconMaxScale = 2.0f,
            iconMaxBlurPx = GlassMotion.TRANSFORM_BLUR_PX,
            contentFadeStart = 0.16f,
            contentFadeEnd = 0.72f,
            contentBlurEnd = 0.78f,
            contentMaxBlurPx = 36f,
            veilStart = 0.38f,
            veilEnd = 0.92f,
            opaqueVeilWhenBare = false,
        )

        val Plain = GlassMorphTimings(
            iconFadeEnd = 0.22f,
            iconMaxScale = 1.3f,
            iconMaxBlurPx = 0f,
            contentFadeStart = 0.08f,
            contentFadeEnd = 0.55f,
            contentBlurEnd = 0.55f,
            contentMaxBlurPx = 0f,
            veilStart = 0f,
            veilEnd = 0.18f,
            opaqueVeilWhenBare = true,
        )
    }
}

private data class GlassMorphFrame(
    val rect: Rect,
    val cornerRadiusPx: Float,
    val contentScale: Float,
    val contentAlpha: Float,
    val contentBlurPx: Float,
    val iconOut: Float,
    val iconScale: Float,
    val iconBlurPx: Float,
)

private fun evaluateGlassMorphFrame(
    progress: Float,
    anchor: GlassMorphAnchor,
    hostWidth: Float,
    hostHeight: Float,
    movingRadiusPx: Float,
    targetRadiusPx: Float,
    timings: GlassMorphTimings,
): GlassMorphFrame {
    val p = progress.coerceIn(0f, 1f)
    val rect = computeGlassMorphRect(
        anchorLocal = anchor.boundsProvider(),
        hostWidth = hostWidth,
        hostHeight = hostHeight,
        progress = p,
    )
    val startRadiusPx = anchor.cornerRadiusPx.takeIf { it > 0f }
        ?: (min(rect.width, rect.height) * 0.5f)
    val cornerRadiusPx = lerp(
        lerp(startRadiusPx, max(startRadiusPx, movingRadiusPx), smoothstep(0f, 0.45f, p)),
        targetRadiusPx,
        smoothstep(0.55f, 1f, p),
    )
    val iconOut = smoothstep(0f, timings.iconFadeEnd, p)
    val contentScale = max(rect.width / hostWidth, rect.height / hostHeight)
    val contentAlpha = smoothstep(timings.contentFadeStart, timings.contentFadeEnd, p)
    val contentBlurPx = if (timings.contentMaxBlurPx > 0f) {
        (1f - smoothstep(timings.contentFadeStart, timings.contentBlurEnd, p)) * timings.contentMaxBlurPx
    } else {
        0f
    }
    return GlassMorphFrame(
        rect = rect,
        cornerRadiusPx = cornerRadiusPx,
        contentScale = contentScale,
        contentAlpha = contentAlpha,
        contentBlurPx = contentBlurPx,
        iconOut = iconOut,
        iconScale = lerp(1f, timings.iconMaxScale, iconOut),
        iconBlurPx = iconOut * timings.iconMaxBlurPx,
    )
}

private fun evaluatePanelAlpha(
    progress: Float,
    hasAnchor: Boolean,
    anchorFloating: Boolean,
    timings: GlassMorphTimings,
): Float = when {
    progress <= 0f -> 0f
    hasAnchor && anchorFloating -> 1f
    else -> smoothstep(0f, timings.iconFadeEnd, progress)
}

private fun evaluateSurfaceVeilAlpha(
    progress: Float,
    anchorFloating: Boolean,
    timings: GlassMorphTimings,
): Float = if (timings.opaqueVeilWhenBare && !anchorFloating) {
    1f
} else {
    smoothstep(timings.veilStart, timings.veilEnd, progress)
}

private class GlassMorphFrameHolder {
    var rect: Rect = Rect.Zero
    var cornerRadiusPx: Float = 0f
}

private class GlassHostSizeHolder {
    var width: Int = 0
    var height: Int = 0
}

private class DynamicMorphCorner(private val holder: GlassMorphFrameHolder) : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float = holder.cornerRadiusPx.coerceIn(0f, shapeSize.minDimension * 0.5f)
}

private class DynamicHostMorphShape(
    private val localShape: GlassShape,
    private val holder: GlassMorphFrameHolder,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val rect = holder.rect
        if (!rect.isFinite || rect.width <= 0f || rect.height <= 0f) {
            return Outline.Rectangle(Rect.Zero)
        }
        return when (val local = localShape.createOutline(rect.size, layoutDirection, density)) {
            is Outline.Rectangle -> Outline.Rectangle(local.rect.translate(rect.topLeft))

            is Outline.Rounded -> Outline.Rounded(local.roundRect.translate(rect.topLeft))

            is Outline.Generic -> Outline.Generic(
                Path().apply { addPath(local.path, rect.topLeft) },
            )
        }
    }
}

private fun computeGlassMorphRect(
    anchorLocal: Rect?,
    hostWidth: Float,
    hostHeight: Float,
    progress: Float,
): Rect {
    val viewport = Rect(0f, 0f, hostWidth, hostHeight)
    val start = anchorLocal?.intersect(viewport)?.takeUnless { it.isEmpty }
        ?: Rect(
            left = hostWidth * 0.075f,
            top = hostHeight * 0.075f,
            right = hostWidth * 0.925f,
            bottom = hostHeight * 0.925f,
        )
    val remaining = 1f - progress
    val horizontalRemaining = remaining * (1f - progress * remaining * remaining)
    val horizontalProgress = 1f - horizontalRemaining
    val horizontalAsymmetry = horizontalRemaining.pow(1f + 2f * smoothstep(0f, 1f, horizontalProgress))
    val asymmetry = remaining.pow(1f + 2f * smoothstep(0f, 1f, progress))
    val horizontalInset = min(start.left, hostWidth - start.right)
    val verticalInset = min(start.top, hostHeight - start.bottom)
    return Rect(
        left = horizontalInset * horizontalRemaining + (start.left - horizontalInset) * horizontalAsymmetry,
        top = verticalInset * remaining + (start.top - verticalInset) * asymmetry,
        right = hostWidth - horizontalInset * horizontalRemaining - (hostWidth - start.right - horizontalInset) * horizontalAsymmetry,
        bottom = hostHeight - verticalInset * remaining - (hostHeight - start.bottom - verticalInset) * asymmetry,
    )
}

internal fun smoothEndpointProgress(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    val distance = min(p, 1f - p)
    val rest = 0.005f
    val approach = 0.07f
    if (distance >= approach) return p
    if (distance <= rest) return if (p < 0.5f) 0f else 1f
    val t = (distance - rest) / (approach - rest)
    val eased = approach * t * t * (3f - 2f * t)
    return if (p < 0.5f) eased else 1f - eased
}

private fun smoothstep(start: Float, end: Float, value: Float): Float {
    val t = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private const val MOVING_CORNER_RADIUS_DP = 32f
private const val GLASS_PANEL_BLEND_END = 0.35f
private const val RECORDING_MIN_ALPHA = 0.001f
