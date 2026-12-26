// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedElementFraction
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedElementFrame

/** Reusable caches and scratch sets to avoid per-frame allocations in the debug overlay. */
internal class SharedTransitionDebugScratch {
    val pairedTokens: HashSet<Any> = HashSet()
    val drawnClipRects: ArrayList<Rect> = ArrayList()
    val labelCache: LinkedHashMap<String, TextLayoutResult> = LinkedHashMap()
    var cachedDensity: Float = -1f
    var cachedFontScale: Float = -1f

    val dashEffect: PathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
    val clipDashEffect: PathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
    val linkDashEffect: PathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

    fun resetFrame(density: Float, fontScale: Float) {
        pairedTokens.clear()
        drawnClipRects.clear()
        if (cachedDensity != density || cachedFontScale != fontScale) {
            cachedDensity = density
            cachedFontScale = fontScale
            labelCache.clear()
        }
    }

    fun measureLabel(
        textMeasurer: TextMeasurer,
        text: String,
    ): TextLayoutResult {
        labelCache[text]?.let { return it }
        if (labelCache.size >= MAX_LABEL_CACHE_SIZE) {
            labelCache.clear()
        }
        return textMeasurer.measure(
            text = text,
            style = DebugLabelTextStyle,
            maxLines = 1,
        ).also { labelCache[text] = it }
    }
}

/**
 * Renders diagnostic overlays above `SharedTransitionOverlay`: viewport clips (purple dashed),
 * unpaired/clipped/disabled nodes, and paired resting bounds (cyan dashed) + live bounds (green).
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun DrawScope.drawSharedTransitionDebugOverlay(
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    hostSize: IntSize,
    textMeasurer: TextMeasurer,
    scratch: SharedTransitionDebugScratch,
) {
    scratch.resetFrame(density = density, fontScale = fontScale)
    val solidStrokePx = 2.dp.toPx()
    val dashedStrokePx = 1.5.dp.toPx()
    val linkStrokePx = 1.25.dp.toPx()

    val liveSessions = coordinator.activeSessions
    for (s in liveSessions.indices) {
        val session = liveSessions[s]
        val flights = coordinator.resolveFlights(
            hostSize = hostSize,
            boundary = session.boundary,
            allowFrozenFallback = session.allowFrozenFallback,
        )
        val progress = session.progressProvider().coerceIn(0f, 1f)
        for (i in flights.indices) {
            val flight = flights[i]
            flight.lowerHandle?.let { scratch.pairedTokens.add(it.token) }
            scratch.pairedTokens.add(flight.upperHandle.token)

            val sizeFraction = evaluateSharedElementFraction(progress, flight.spec.boundsTransform)
            val viewportClipBounds = evaluateInterpolatedClipBounds(
                startClip = flight.resolveStartClipRegion(),
                endClip = flight.resolveEndClipRegion(),
                hostSize = hostSize,
                sizeFraction = sizeFraction,
            )
            if (viewportClipBounds != null) {
                drawClipRectOnce(viewportClipBounds, dashedStrokePx, textMeasurer, scratch)
            }
            drawPairedFlightDebug(
                flight = flight,
                progress = progress,
                isHeld = false,
                solidStrokePx = solidStrokePx,
                dashedStrokePx = dashedStrokePx,
                linkStrokePx = linkStrokePx,
                textMeasurer = textMeasurer,
                scratch = scratch,
            )
        }
    }

    coordinator.forEachHeldBoundary { boundary ->
        val flights = coordinator.resolveHeldBoundaryFlights(boundary, hostSize)
        for (i in flights.indices) {
            val flight = flights[i]
            val upperNew = scratch.pairedTokens.add(flight.upperHandle.token)
            flight.lowerHandle?.let { scratch.pairedTokens.add(it.token) }
            if (!upperNew) continue

            flight.resolveEndClipRegion()?.let {
                drawClipRectOnce(it.bounds, dashedStrokePx, textMeasurer, scratch)
            }
            drawPairedFlightDebug(
                flight = flight,
                progress = 1f,
                isHeld = true,
                solidStrokePx = solidStrokePx,
                dashedStrokePx = dashedStrokePx,
                linkStrokePx = linkStrokePx,
                textMeasurer = textMeasurer,
                scratch = scratch,
            )
        }
    }

    coordinator.forEachLiveHandle { handle ->
        val clipRegion = handle.resolveClipRegion()
        if (clipRegion != null) {
            drawClipRectOnce(clipRegion.bounds, dashedStrokePx, textMeasurer, scratch)
        }
        if (handle.token in scratch.pairedTokens) return@forEachLiveHandle

        val bounds = handle.boundsInHost ?: return@forEachLiveHandle
        if (!isValidRect(bounds)) return@forEachLiveHandle

        val keyText = formatDebugKey(handle.sharedKey)
        when {
            !handle.enabled -> {
                drawDebugRect(
                    rect = bounds,
                    color = DebugDisabledColor,
                    strokeWidth = dashedStrokePx,
                    pathEffect = scratch.dashEffect,
                )
                drawDebugBadge(
                    anchor = bounds.topLeft,
                    text = "[OFF] $keyText",
                    badgeColor = DebugDisabledColor,
                    textMeasurer = textMeasurer,
                    scratch = scratch,
                )
            }

            !isRectVisibleInClip(bounds, clipRegion, hostSize) -> {
                drawDebugRect(
                    rect = bounds,
                    color = DebugClippedOutColor,
                    strokeWidth = dashedStrokePx,
                    pathEffect = scratch.dashEffect,
                )
                drawDebugBadge(
                    anchor = bounds.topLeft,
                    text = "[CLIPPED] $keyText",
                    badgeColor = DebugClippedOutColor,
                    textMeasurer = textMeasurer,
                    scratch = scratch,
                )
            }

            else -> {
                drawDebugRect(
                    rect = bounds,
                    color = DebugUnpairedColor,
                    strokeWidth = solidStrokePx,
                )
                drawDebugBadge(
                    anchor = bounds.topLeft,
                    text = "[UNPAIRED] $keyText",
                    badgeColor = DebugUnpairedColor,
                    textMeasurer = textMeasurer,
                    scratch = scratch,
                )
            }
        }
    }
}

/**
 * Draws an in-place red warning outline for orphan nodes lacking a host or scope.
 * Avoids composable `TextMeasurer` so draw-phase diagnostics add zero composition cost.
 */
internal fun DrawScope.drawOrphanSharedDebugOutline() {
    if (size.width <= 0f || size.height <= 0f) return
    val strokePx = 2.dp.toPx()
    val half = strokePx * 0.5f
    val rect = Rect(
        left = half,
        top = half,
        right = (size.width - half).coerceAtLeast(half),
        bottom = (size.height - half).coerceAtLeast(half),
    )
    drawRect(
        color = DebugOrphanFillColor,
        topLeft = rect.topLeft,
        size = rect.size,
    )
    drawRect(
        color = DebugOrphanColor,
        topLeft = rect.topLeft,
        size = rect.size,
        style = Stroke(
            width = strokePx,
            pathEffect = OrphanDashEffect,
        ),
    )
    // Corner square distinguishes orphan (hostless) nodes from ordinary unpaired nodes.
    val markerSize = 8.dp.toPx().coerceAtMost(minOf(size.width, size.height) * 0.4f)
    if (markerSize >= 2f) {
        drawRect(
            color = DebugOrphanColor,
            topLeft = Offset.Zero,
            size = Size(markerSize, markerSize),
        )
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawPairedFlightDebug(
    flight: SharedElementFlight<GraphicsLayer>,
    progress: Float,
    isHeld: Boolean,
    solidStrokePx: Float,
    dashedStrokePx: Float,
    linkStrokePx: Float,
    textMeasurer: TextMeasurer,
    scratch: SharedTransitionDebugScratch,
) {
    val startBounds = flight.resolveStartBounds()
    val endBounds = flight.upperHandle.boundsInHost?.takeIf(::isValidRect)
    if (startBounds != null) {
        drawDebugRect(
            rect = startBounds,
            color = DebugRestingStartColor,
            strokeWidth = dashedStrokePx,
            pathEffect = scratch.dashEffect,
        )
        drawDebugBadge(
            anchor = Offset(startBounds.left, startBounds.bottom),
            text = "START",
            badgeColor = DebugRestingStartColor,
            textMeasurer = textMeasurer,
            scratch = scratch,
            alignBottom = true,
        )
    }
    if (endBounds != null) {
        drawDebugRect(
            rect = endBounds,
            color = DebugRestingEndColor,
            strokeWidth = dashedStrokePx,
            pathEffect = scratch.dashEffect,
        )
        drawDebugBadge(
            anchor = Offset(endBounds.right, endBounds.bottom),
            text = "END",
            badgeColor = DebugRestingEndColor,
            textMeasurer = textMeasurer,
            scratch = scratch,
            alignRight = true,
            alignBottom = true,
        )
    }
    if (startBounds != null && endBounds != null) {
        drawLine(
            color = DebugLinkColor,
            start = startBounds.center,
            end = endBounds.center,
            strokeWidth = linkStrokePx,
            pathEffect = scratch.linkDashEffect,
        )
    }

    val activeRect = if (!isHeld && startBounds != null && endBounds != null) {
        evaluateSharedElementFrame(
            startBounds = startBounds,
            endBounds = endBounds,
            progress = progress,
            transform = flight.spec.boundsTransform,
        ).bounds
    } else {
        endBounds ?: startBounds
    } ?: return

    val tag = if (isHeld) "[HELD]" else "[PAIRED]"
    val keyText = formatDebugKey(flight.sharedKey)
    drawDebugRect(
        rect = activeRect,
        color = DebugPairedColor,
        strokeWidth = solidStrokePx,
    )
    drawDebugBadge(
        anchor = activeRect.topLeft,
        text = "$tag $keyText",
        badgeColor = DebugPairedColor,
        textMeasurer = textMeasurer,
        scratch = scratch,
    )
}

private fun DrawScope.drawClipRectOnce(
    rect: Rect,
    strokeWidth: Float,
    textMeasurer: TextMeasurer,
    scratch: SharedTransitionDebugScratch,
) {
    if (!isValidRect(rect)) return
    for (i in scratch.drawnClipRects.indices) {
        if (scratch.drawnClipRects[i] == rect) return
    }
    scratch.drawnClipRects.add(rect)
    drawDebugRect(
        rect = rect,
        color = DebugClipRegionColor,
        strokeWidth = strokeWidth,
        pathEffect = scratch.clipDashEffect,
    )
    drawDebugBadge(
        anchor = Offset(rect.right, rect.top),
        text = "CLIP",
        badgeColor = DebugClipRegionColor,
        textMeasurer = textMeasurer,
        scratch = scratch,
        alignRight = true,
    )
}

private fun DrawScope.drawDebugRect(
    rect: Rect,
    color: Color,
    strokeWidth: Float,
    pathEffect: PathEffect? = null,
) {
    val half = strokeWidth * 0.5f
    val left = rect.left + half
    val top = rect.top + half
    val width = (rect.width - strokeWidth).coerceAtLeast(1f)
    val height = (rect.height - strokeWidth).coerceAtLeast(1f)
    drawRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(width, height),
        style = Stroke(
            width = strokeWidth,
            pathEffect = pathEffect,
        ),
    )
}

private fun DrawScope.drawDebugBadge(
    anchor: Offset,
    text: String,
    badgeColor: Color,
    textMeasurer: TextMeasurer,
    scratch: SharedTransitionDebugScratch,
    alignRight: Boolean = false,
    alignBottom: Boolean = false,
) {
    val layout = scratch.measureLabel(textMeasurer, text)
    val padH = 4.dp.toPx()
    val padV = 1.5.dp.toPx()
    val badgeWidth = layout.size.width + padH * 2f
    val badgeHeight = layout.size.height + padV * 2f
    val maxX = (size.width - badgeWidth).coerceAtLeast(0f)
    val maxY = (size.height - badgeHeight).coerceAtLeast(0f)
    val rawX = if (alignRight) anchor.x - badgeWidth else anchor.x
    val rawY = if (alignBottom) anchor.y - badgeHeight else anchor.y
    val left = rawX.coerceIn(0f, maxX)
    val top = rawY.coerceIn(0f, maxY)
    val radius = 3.dp.toPx()

    drawRoundRect(
        color = DebugBadgeBackgroundColor,
        topLeft = Offset(left, top),
        size = Size(badgeWidth, badgeHeight),
        cornerRadius = CornerRadius(radius, radius),
    )
    drawRoundRect(
        color = badgeColor.copy(alpha = 0.85f),
        topLeft = Offset(left, top),
        size = Size(badgeWidth, badgeHeight),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = 1.dp.toPx()),
    )
    drawText(
        textLayoutResult = layout,
        color = badgeColor,
        topLeft = Offset(left + padH, top + padV),
    )
}

internal fun formatDebugKey(sharedKey: Any): String {
    val raw = sharedKey.toString()
    return if (raw.length <= MAX_KEY_LABEL_LENGTH) raw else raw.take(MAX_KEY_LABEL_LENGTH - 1) + "…"
}

private const val MAX_LABEL_CACHE_SIZE = 128
private const val MAX_KEY_LABEL_LENGTH = 28

private val DebugPairedColor = Color(0xFF00E676)
private val DebugUnpairedColor = Color(0xFFFF6D00)
private val DebugClippedOutColor = Color(0xFFFFB300)
private val DebugDisabledColor = Color(0xFF9E9E9E)
private val DebugRestingStartColor = Color(0xFF29B6F6)
private val DebugRestingEndColor = Color(0xFF00E5FF)
private val DebugLinkColor = Color(0xAA29B6F6)
private val DebugClipRegionColor = Color(0xFFCE93D8)
private val DebugOrphanColor = Color(0xFFFF1744)
private val DebugOrphanFillColor = Color(0x18FF1744)
private val DebugBadgeBackgroundColor = Color(0xCC121212)

private val OrphanDashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

private val DebugLabelTextStyle = TextStyle(
    fontSize = 10.sp,
    lineHeight = 12.sp,
    fontWeight = FontWeight.SemiBold,
    fontFamily = FontFamily.Monospace,
)
