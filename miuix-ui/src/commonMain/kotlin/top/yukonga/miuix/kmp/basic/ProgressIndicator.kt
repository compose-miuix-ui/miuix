// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A [LinearProgressIndicator] with Miuix style.
 *
 * @param progress A lambda returning the current progress value between 0.0f and 1.0f.
 * @param modifier The modifier to be applied to the indicator.
 * @param colors The colors used for the indicator.
 * @param height The height of the indicator.
 */
@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    val currentBackgroundColor = colors.backgroundColor()
    val currentForegroundColor = colors.foregroundColor(true)

    Spacer(
        modifier = modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress().coerceIn(0f, 1f), 0f..1f)
            }
            .fillMaxWidth()
            .height(height)
            .drawLinearProgress(
                backgroundColor = currentBackgroundColor,
                foregroundColor = currentForegroundColor,
                smoothCorners = isSquircleEnabled(),
                progressProvider = progress,
            ),
    )
}

/**
 * A [LinearProgressIndicator] with Miuix style.
 *
 * @param modifier The modifier to be applied to the indicator.
 * @param progress The current progress value between 0.0f and 1.0f, or null for indeterminate state.
 * @param colors The colors used for the indicator.
 * @param height The height of the indicator.
 */
@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    if (progress == null) {
        val currentBackgroundColor = colors.backgroundColor()
        val currentForegroundColor = colors.foregroundColor(true)
        val transition = rememberInfiniteTransition()
        val animatedValue = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        )

        Spacer(
            modifier = modifier
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
                .fillMaxWidth()
                .height(height)
                .drawLinearProgress(
                    backgroundColor = currentBackgroundColor,
                    foregroundColor = currentForegroundColor,
                    smoothCorners = isSquircleEnabled(),
                    indeterminate = true,
                    progressProvider = { animatedValue.value },
                ),
        )
    } else {
        val currentProgress = rememberUpdatedState(progress)
        val progressProvider = remember(currentProgress) { { currentProgress.value } }
        LinearProgressIndicator(
            progress = progressProvider,
            modifier = modifier,
            colors = colors,
            height = height,
        )
    }
}

/**
 * A [CircularProgressIndicator] with Miuix style.
 *
 * @param progress A lambda returning the current progress value between 0.0f and 1.0f.
 * @param modifier The modifier to be applied to the indicator.
 * @param colors The colors used for the indicator.
 * @param strokeWidth The width of the circular stroke.
 * @param size The size (diameter) of the circular indicator.
 */
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    val currentBackgroundColor = colors.backgroundColor()
    val currentForegroundColor = colors.foregroundColor(true)

    Spacer(
        modifier = modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress().coerceIn(0f, 1f), 0f..1f)
            }
            .size(size)
            .drawWithCache {
                val strokeWidthPx = strokeWidth.toPx()
                val bgStroke = Stroke(width = strokeWidthPx)
                val fgStroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                val radius = (this.size.minDimension - strokeWidthPx) / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val arcTopLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(2f * radius, 2f * radius)
                onDrawBehind {
                    drawCircle(
                        color = currentBackgroundColor,
                        radius = radius,
                        center = center,
                        style = bgStroke,
                    )
                    val progressValue = progress().coerceIn(0f, 1f)
                    val minSweepAngle = 0.1f
                    val sweepAngle = minSweepAngle + (360f - minSweepAngle) * progressValue
                    drawArc(
                        color = currentForegroundColor,
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = fgStroke,
                    )
                }
            },
    )
}

/**
 * A [CircularProgressIndicator] with Miuix style.
 *
 * @param modifier The modifier to be applied to the indicator.
 * @param progress The current progress value between 0.0f and 1.0f, or null for indeterminate state.
 * @param colors The colors used for the indicator.
 * @param strokeWidth The width of the circular stroke.
 * @param size The size (diameter) of the circular indicator.
 */
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    if (progress == null) {
        val currentBackgroundColor = colors.backgroundColor()
        val currentForegroundColor = colors.foregroundColor(true)
        val transition = rememberInfiniteTransition()

        val rotationAnim = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        )
        val sweepAnim = transition.animateFloat(
            initialValue = 30f,
            targetValue = 120f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1600
                    120f at 800 using LinearEasing
                    30f at 1600 using LinearEasing
                },
                repeatMode = RepeatMode.Restart,
            ),
        )

        Spacer(
            modifier = modifier
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
                .size(size)
                .drawWithCache {
                    val strokeWidthPx = strokeWidth.toPx()
                    val bgStroke = Stroke(width = strokeWidthPx)
                    val fgStroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                    val radius = (this.size.minDimension - strokeWidthPx) / 2f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val arcTopLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(2f * radius, 2f * radius)
                    onDrawBehind {
                        drawCircle(
                            color = currentBackgroundColor,
                            radius = radius,
                            center = center,
                            style = bgStroke,
                        )
                        drawArc(
                            color = currentForegroundColor,
                            startAngle = rotationAnim.value,
                            sweepAngle = sweepAnim.value,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = fgStroke,
                        )
                    }
                },
        )
    } else {
        val currentProgress = rememberUpdatedState(progress)
        val progressProvider = remember(currentProgress) { { currentProgress.value } }
        CircularProgressIndicator(
            progress = progressProvider,
            modifier = modifier,
            colors = colors,
            strokeWidth = strokeWidth,
            size = size,
        )
    }
}

/**
 * A [InfiniteProgressIndicator] with Miuix style.
 * The indicator is a circular indicator with an orbiting dot.
 *
 * @param modifier The modifier to be applied to the indicator.
 * @param color The color of the indicator.
 * @param size The size (diameter) of the circular indicator.
 * @param strokeWidth The width of the circular stroke.
 * @param orbitingDotSize The size of the orbiting dot.
 */
@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Gray,
    size: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorSize,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorStrokeWidth,
    orbitingDotSize: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorOrbitingDotSize,
) {
    val transition = rememberInfiniteTransition()
    val rotation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )

    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val strokeWidthPx = strokeWidth.toPx()
                val orbitingDotSizePx = orbitingDotSize.toPx()
                val bgStroke = Stroke(strokeWidthPx, cap = StrokeCap.Round)
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val radius = (this.size.minDimension - strokeWidthPx) / 2f
                val orbitRadius = radius - 2f * orbitingDotSizePx
                onDrawBehind {
                    drawCircle(
                        color = color,
                        radius = radius,
                        center = center,
                        style = bgStroke,
                    )
                    val angle = rotation.value * (PI / 180.0).toFloat()
                    val dotCenter = center + Offset(
                        x = orbitRadius * cos(angle),
                        y = orbitRadius * sin(angle),
                    )
                    drawCircle(
                        color = color,
                        radius = orbitingDotSizePx,
                        center = dotCenter,
                    )
                }
            },
    )
}

private fun Modifier.drawLinearProgress(
    backgroundColor: Color,
    foregroundColor: Color,
    smoothCorners: Boolean,
    indeterminate: Boolean = false,
    progressProvider: () -> Float,
): Modifier = drawWithCache {
    val cornerRadius = CornerRadius(size.height / 2f)
    val trackPath = if (smoothCorners && size.width > size.height && size.height > 0f) {
        Path().apply { addSquircleRect(size.width, size.height, cornerRadius.x) }
    } else {
        null
    }
    var segmentPath: Path? = null
    val fixedSegmentWidth = size.width * INDETERMINATE_SEGMENT_FRACTION
    val fixedSegmentPath = if (indeterminate && trackPath != null && fixedSegmentWidth > size.height) {
        Path().apply { addSquircleRect(fixedSegmentWidth, size.height, cornerRadius.x) }
    } else {
        null
    }

    fun DrawScope.drawSegments(position: Float) {
        val path = if (trackPath == null) null else segmentPath ?: Path().also { segmentPath = it }
        if (indeterminate) {
            drawIndeterminateSegment(position, foregroundColor, cornerRadius, path, fixedSegmentPath)
        } else {
            val progressWidth = size.height + (size.width - size.height) * position
            drawLinearProgressSegment(foregroundColor, progressWidth, cornerRadius, path)
        }
    }

    onDrawBehind {
        val progress = progressProvider()
        val position = if (indeterminate) progress else progress.coerceIn(0f, 1f)
        if (trackPath == null) {
            drawRoundRect(color = backgroundColor, cornerRadius = cornerRadius)
            drawSegments(position)
        } else {
            drawPath(trackPath, backgroundColor)
            when {
                !indeterminate && position == 1f -> drawPath(trackPath, foregroundColor)

                // A full track height at each end keeps the moving segment clear of both smooth caps.
                indeterminate && size.width * position >= size.height &&
                    size.width * position + fixedSegmentWidth <= size.width - size.height -> drawSegments(position)

                // Short segments and the empty-state dot have round caps that can cross the track.
                else -> clipPath(trackPath) { drawSegments(position) }
            }
        }
    }
}

private fun DrawScope.drawLinearProgressSegment(
    color: Color,
    width: Float,
    cornerRadius: CornerRadius,
    path: Path?,
    left: Float = 0f,
    passes: Int = 1,
) {
    val height = size.height
    if (path == null || width <= height) {
        val bounds = Size(width, height)
        val origin = Offset(left, 0f)
        repeat(passes) { drawRoundRect(color, origin, bounds, cornerRadius) }
        return
    }
    path.rewind()
    path.addSquircleRect(width, height, cornerRadius.x)
    if (left == 0f) {
        repeat(passes) { drawPath(path, color) }
    } else {
        translate(left = left) { repeat(passes) { drawPath(path, color) } }
    }
}

private fun DrawScope.drawIndeterminateSegment(
    position: Float,
    color: Color,
    cornerRadius: CornerRadius,
    path: Path?,
    fixedSegmentPath: Path?,
) {
    val left = size.width * position
    val width = size.width * INDETERMINATE_SEGMENT_FRACTION
    val remaining = size.width - left
    if (width <= remaining && fixedSegmentPath != null) {
        translate(left = left) { repeat(INDETERMINATE_PASSES) { drawPath(fixedSegmentPath, color) } }
        return
    }
    if (remaining > 0f) {
        drawLinearProgressSegment(color, minOf(width, remaining), cornerRadius, path, left, INDETERMINATE_PASSES)
    }
    if (width > remaining) {
        drawLinearProgressSegment(color, width - remaining, cornerRadius, path, passes = INDETERMINATE_PASSES)
    }
}

private const val INDETERMINATE_SEGMENT_FRACTION = 0.45f

// Preserve the opacity and edge coverage of the three coincident animation segments.
private const val INDETERMINATE_PASSES = 3

object ProgressIndicatorDefaults {
    /** The default height of [LinearProgressIndicator]. */
    val DefaultLinearProgressIndicatorHeight = 6.dp

    /** The default stroke width of [CircularProgressIndicator]. */
    val DefaultCircularProgressIndicatorStrokeWidth = 4.dp

    /** The default size of [CircularProgressIndicator]. */
    val DefaultCircularProgressIndicatorSize = 30.dp

    /** The default stroke width of [InfiniteProgressIndicator]. */
    val DefaultInfiniteProgressIndicatorStrokeWidth = 2.dp

    /** The default radius width of the orbiting dot in [InfiniteProgressIndicator]. */
    val DefaultInfiniteProgressIndicatorOrbitingDotSize = 2.dp

    /** The default size of [InfiniteProgressIndicator]. */
    val DefaultInfiniteProgressIndicatorSize = 20.dp

    /**
     * The default [ProgressIndicatorColors] used by [LinearProgressIndicator] and [CircularProgressIndicator].
     */
    @Composable
    fun progressIndicatorColors(
        foregroundColor: Color = MiuixTheme.colorScheme.primary,
        disabledForegroundColor: Color = MiuixTheme.colorScheme.disabledPrimarySlider,
        backgroundColor: Color = MiuixTheme.colorScheme.secondaryContainer,
    ): ProgressIndicatorColors = remember(foregroundColor, disabledForegroundColor, backgroundColor) {
        ProgressIndicatorColors(
            foregroundColor = foregroundColor,
            disabledForegroundColor = disabledForegroundColor,
            backgroundColor = backgroundColor,
        )
    }
}

@Immutable
data class ProgressIndicatorColors(
    private val foregroundColor: Color,
    private val disabledForegroundColor: Color,
    private val backgroundColor: Color,
) {
    @Stable
    internal fun foregroundColor(enabled: Boolean): Color = if (enabled) foregroundColor else disabledForegroundColor

    @Stable
    internal fun backgroundColor(): Color = backgroundColor
}
