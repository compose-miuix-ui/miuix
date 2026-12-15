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
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.rememberMiuixStyleLayoutModifier
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A [LinearProgressIndicator] with Miuix style.
 *
 * Styles are merged from [ProgressIndicatorDefaults.LinearDefaultStyle] ->
 * `MiuixTheme.styles.linearProgressIndicator` -> [style]. Use `background(...)` for the track,
 * `contentColor(...)` for the active progress bar, `height(...)` for thickness, `cornerRadius(...)`
 * for bar rounding, and `border(...)` for an optional outline.
 *
 * @param progress A lambda returning the current progress value between 0.0f and 1.0f.
 * @param modifier The modifier to be applied to the indicator.
 * @param style The [MiuixStyle] overrides applied on top of default and theme indicator styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
) {
    val themeStyle = MiuixTheme.styles.linearProgressIndicator
    val mergedStyle = remember(themeStyle, style) {
        ProgressIndicatorDefaults.LinearDefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val layoutModifier = rememberMiuixStyleLayoutModifier(resolver)

    Spacer(
        modifier = modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress().coerceIn(0f, 1f), 0f..1f)
            }
            .fillMaxWidth()
            .then(layoutModifier)
            .drawWithCache {
                var lastTrackColor = Color.Transparent
                var lastActiveColor = Color.Transparent
                var lastCornerRadius = 50.dp
                var lastBorderWidth = 0.dp
                var lastBorderColor = Color.Transparent
                var lastBorderStrokePx = Float.NaN
                var cachedBorderStroke: Stroke? = null

                onDrawBehind {
                    val trackColor = resolver.resolve(lastTrackColor) {
                        MiuixStyleProperties.Background.value.asColor()
                    }.also { lastTrackColor = it }
                    val activeColor = resolver.resolve(lastActiveColor) {
                        MiuixStyleProperties.ContentColor.value
                    }.also { lastActiveColor = it }
                    val cornerDp = resolver.resolve(lastCornerRadius) {
                        MiuixStyleProperties.CornerTopStart.value
                    }.also { lastCornerRadius = it }
                    val borderWidthDp = resolver.resolve(lastBorderWidth) {
                        MiuixStyleProperties.BorderWidth.value
                    }.also { lastBorderWidth = it }
                    val borderColor = resolver.resolve(lastBorderColor) {
                        MiuixStyleProperties.BorderFill.value.asColor()
                    }.also { lastBorderColor = it }

                    val cornerPx = cornerDp.toPx().coerceIn(0f, this.size.height / 2f)
                    val cornerRadius = CornerRadius(cornerPx)
                    val minWidth = cornerPx * 2f
                    drawRoundRect(
                        color = trackColor,
                        size = this.size,
                        cornerRadius = cornerRadius,
                    )
                    val progressValue = progress().coerceIn(0f, 1f)
                    val progressWidth = minWidth + (this.size.width - minWidth) * progressValue
                    drawRoundRect(
                        color = activeColor,
                        size = Size(progressWidth, this.size.height),
                        cornerRadius = cornerRadius,
                    )
                    val bw = borderWidthDp.toPx()
                    if (bw > 0f && borderColor.isSpecified && borderColor.alpha > 0f) {
                        val stroke = if (lastBorderStrokePx == bw && cachedBorderStroke != null) {
                            cachedBorderStroke!!
                        } else {
                            Stroke(width = bw).also {
                                lastBorderStrokePx = bw
                                cachedBorderStroke = it
                            }
                        }
                        val inset = bw * 0.5f
                        drawRoundRect(
                            color = borderColor,
                            topLeft = Offset(inset, inset),
                            size = Size((this.size.width - bw).coerceAtLeast(0f), (this.size.height - bw).coerceAtLeast(0f)),
                            cornerRadius = CornerRadius((cornerPx - inset).coerceAtLeast(0f)),
                            style = stroke,
                        )
                    }
                }
            },
    )
}

/**
 * A [LinearProgressIndicator] with Miuix style.
 *
 * @param modifier The modifier to be applied to the indicator.
 * @param progress The current progress value between 0.0f and 1.0f, or null for indeterminate state.
 * @param style The [MiuixStyle] overrides applied on top of default and theme indicator styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    style: MiuixStyle = MiuixStyle,
) {
    if (progress == null) {
        val themeStyle = MiuixTheme.styles.linearProgressIndicator
        val mergedStyle = remember(themeStyle, style) {
            ProgressIndicatorDefaults.LinearDefaultStyle then themeStyle then style
        }
        val styleState = remember { MutableStyleState(null) }
        val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
        val layoutModifier = rememberMiuixStyleLayoutModifier(resolver)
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
                .then(layoutModifier)
                .drawWithCache {
                    var lastTrackColor = Color.Transparent
                    var lastActiveColor = Color.Transparent
                    var lastCornerRadius = 50.dp
                    var lastBorderWidth = 0.dp
                    var lastBorderColor = Color.Transparent
                    var lastBorderStrokePx = Float.NaN
                    var cachedBorderStroke: Stroke? = null

                    onDrawBehind {
                        val trackColor = resolver.resolve(lastTrackColor) {
                            MiuixStyleProperties.Background.value.asColor()
                        }.also { lastTrackColor = it }
                        val activeColor = resolver.resolve(lastActiveColor) {
                            MiuixStyleProperties.ContentColor.value
                        }.also { lastActiveColor = it }
                        val cornerDp = resolver.resolve(lastCornerRadius) {
                            MiuixStyleProperties.CornerTopStart.value
                        }.also { lastCornerRadius = it }
                        val borderWidthDp = resolver.resolve(lastBorderWidth) {
                            MiuixStyleProperties.BorderWidth.value
                        }.also { lastBorderWidth = it }
                        val borderColor = resolver.resolve(lastBorderColor) {
                            MiuixStyleProperties.BorderFill.value.asColor()
                        }.also { lastBorderColor = it }

                        val cornerPx = cornerDp.toPx().coerceIn(0f, this.size.height / 2f)
                        val cornerRadius = CornerRadius(cornerPx)
                        drawRoundRect(
                            color = trackColor,
                            size = this.size,
                            cornerRadius = cornerRadius,
                        )
                        val value = animatedValue.value
                        for (i in 0 until 3) {
                            drawIndeterminateSegment(value, i, activeColor, cornerRadius)
                        }
                        val bw = borderWidthDp.toPx()
                        if (bw > 0f && borderColor.isSpecified && borderColor.alpha > 0f) {
                            val stroke = if (lastBorderStrokePx == bw && cachedBorderStroke != null) {
                                cachedBorderStroke!!
                            } else {
                                Stroke(width = bw).also {
                                    lastBorderStrokePx = bw
                                    cachedBorderStroke = it
                                }
                            }
                            val inset = bw * 0.5f
                            drawRoundRect(
                                color = borderColor,
                                topLeft = Offset(inset, inset),
                                size = Size((this.size.width - bw).coerceAtLeast(0f), (this.size.height - bw).coerceAtLeast(0f)),
                                cornerRadius = CornerRadius((cornerPx - inset).coerceAtLeast(0f)),
                                style = stroke,
                            )
                        }
                    }
                },
        )
    } else {
        val currentProgress = rememberUpdatedState(progress)
        val progressProvider = remember(currentProgress) { { currentProgress.value } }
        LinearProgressIndicator(
            progress = progressProvider,
            modifier = modifier,
            style = style,
        )
    }
}

/**
 * A [CircularProgressIndicator] with Miuix style.
 *
 * Styles are merged from [ProgressIndicatorDefaults.CircularDefaultStyle] ->
 * `MiuixTheme.styles.circularProgressIndicator` -> [style]. Use `background(...)` for the track
 * ring, `contentColor(...)` for the active arc, `size(...)` for diameter, and `borderWidth(...)`
 * for stroke thickness.
 *
 * @param progress A lambda returning the current progress value between 0.0f and 1.0f.
 * @param modifier The modifier to be applied to the indicator.
 * @param style The [MiuixStyle] overrides applied on top of default and theme indicator styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
) {
    val themeStyle = MiuixTheme.styles.circularProgressIndicator
    val mergedStyle = remember(themeStyle, style) {
        ProgressIndicatorDefaults.CircularDefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val layoutModifier = rememberMiuixStyleLayoutModifier(resolver)

    Spacer(
        modifier = modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress().coerceIn(0f, 1f), 0f..1f)
            }
            .then(layoutModifier)
            .drawWithCache {
                var lastTrackColor = Color.Transparent
                var lastActiveColor = Color.Transparent
                var lastStrokeDp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth
                var lastStrokePx = Float.NaN
                var bgStroke = Stroke(width = 0f)
                var fgStroke = Stroke(width = 0f, cap = StrokeCap.Round)
                val center = Offset(this.size.width / 2f, this.size.height / 2f)

                onDrawBehind {
                    val trackColor = resolver.resolve(lastTrackColor) {
                        MiuixStyleProperties.Background.value.asColor()
                    }.also { lastTrackColor = it }
                    val activeColor = resolver.resolve(lastActiveColor) {
                        MiuixStyleProperties.ContentColor.value
                    }.also { lastActiveColor = it }
                    val strokeDp = resolver.resolve(lastStrokeDp) {
                        MiuixStyleProperties.BorderWidth.value
                    }.also { lastStrokeDp = it }

                    val strokeWidthPx = strokeDp.toPx().coerceAtLeast(0f)
                    if (lastStrokePx != strokeWidthPx) {
                        lastStrokePx = strokeWidthPx
                        bgStroke = Stroke(width = strokeWidthPx)
                        fgStroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                    }
                    val radius = (this.size.minDimension - strokeWidthPx) / 2f
                    val arcTopLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(2f * radius, 2f * radius)
                    drawCircle(
                        color = trackColor,
                        radius = radius,
                        center = center,
                        style = bgStroke,
                    )
                    val progressValue = progress().coerceIn(0f, 1f)
                    val minSweepAngle = 0.1f
                    val sweepAngle = minSweepAngle + (360f - minSweepAngle) * progressValue
                    drawArc(
                        color = activeColor,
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
 * @param style The [MiuixStyle] overrides applied on top of default and theme indicator styles.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    style: MiuixStyle = MiuixStyle,
) {
    if (progress == null) {
        val themeStyle = MiuixTheme.styles.circularProgressIndicator
        val mergedStyle = remember(themeStyle, style) {
            ProgressIndicatorDefaults.CircularDefaultStyle then themeStyle then style
        }
        val styleState = remember { MutableStyleState(null) }
        val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
        val layoutModifier = rememberMiuixStyleLayoutModifier(resolver)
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
                .then(layoutModifier)
                .drawWithCache {
                    var lastTrackColor = Color.Transparent
                    var lastActiveColor = Color.Transparent
                    var lastStrokeDp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth
                    var lastStrokePx = Float.NaN
                    var bgStroke = Stroke(width = 0f)
                    var fgStroke = Stroke(width = 0f, cap = StrokeCap.Round)
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)

                    onDrawBehind {
                        val trackColor = resolver.resolve(lastTrackColor) {
                            MiuixStyleProperties.Background.value.asColor()
                        }.also { lastTrackColor = it }
                        val activeColor = resolver.resolve(lastActiveColor) {
                            MiuixStyleProperties.ContentColor.value
                        }.also { lastActiveColor = it }
                        val strokeDp = resolver.resolve(lastStrokeDp) {
                            MiuixStyleProperties.BorderWidth.value
                        }.also { lastStrokeDp = it }

                        val strokeWidthPx = strokeDp.toPx().coerceAtLeast(0f)
                        if (lastStrokePx != strokeWidthPx) {
                            lastStrokePx = strokeWidthPx
                            bgStroke = Stroke(width = strokeWidthPx)
                            fgStroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                        }
                        val radius = (this.size.minDimension - strokeWidthPx) / 2f
                        val arcTopLeft = Offset(center.x - radius, center.y - radius)
                        val arcSize = Size(2f * radius, 2f * radius)
                        drawCircle(
                            color = trackColor,
                            radius = radius,
                            center = center,
                            style = bgStroke,
                        )
                        drawArc(
                            color = activeColor,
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
            style = style,
        )
    }
}

/**
 * A [InfiniteProgressIndicator] with Miuix style.
 * The indicator is a circular indicator with an orbiting dot.
 *
 * Styles are merged from [ProgressIndicatorDefaults.InfiniteDefaultStyle] ->
 * `MiuixTheme.styles.infiniteProgressIndicator` -> [style]. Use `contentColor(...)` for the ring
 * and dot color, `size(...)` for diameter, and `borderWidth(...)` for stroke thickness.
 *
 * @param modifier The modifier to be applied to the indicator.
 * @param style The [MiuixStyle] overrides applied on top of default and theme indicator styles.
 * @param orbitingDotSize The size of the orbiting dot.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
    orbitingDotSize: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorOrbitingDotSize,
) {
    val themeStyle = MiuixTheme.styles.infiniteProgressIndicator
    val mergedStyle = remember(themeStyle, style) {
        ProgressIndicatorDefaults.InfiniteDefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val layoutModifier = rememberMiuixStyleLayoutModifier(resolver)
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
            .then(layoutModifier)
            .drawWithCache {
                val orbitingDotSizePx = orbitingDotSize.toPx()
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                var lastColor = Color.Gray
                var lastStrokeDp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorStrokeWidth
                var lastStrokePx = Float.NaN
                var bgStroke = Stroke(width = 0f, cap = StrokeCap.Round)

                onDrawBehind {
                    val indicatorColor = resolver.resolve(lastColor) {
                        MiuixStyleProperties.ContentColor.value
                    }.also { lastColor = it }
                    val strokeDp = resolver.resolve(lastStrokeDp) {
                        MiuixStyleProperties.BorderWidth.value
                    }.also { lastStrokeDp = it }

                    val strokeWidthPx = strokeDp.toPx().coerceAtLeast(0f)
                    if (lastStrokePx != strokeWidthPx) {
                        lastStrokePx = strokeWidthPx
                        bgStroke = Stroke(strokeWidthPx, cap = StrokeCap.Round)
                    }
                    val radius = (this.size.minDimension - strokeWidthPx) / 2f
                    val orbitRadius = radius - 2f * orbitingDotSizePx
                    drawCircle(
                        color = indicatorColor,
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
                        color = indicatorColor,
                        radius = orbitingDotSizePx,
                        center = dotCenter,
                    )
                }
            },
    )
}

/**
 * Draws a single animated segment for the indeterminate linear progress indicator.
 */
private fun DrawScope.drawIndeterminateSegment(
    animatedValue: Float,
    segmentIndex: Int,
    color: Color,
    cornerRadius: CornerRadius,
) {
    val position = animatedValue - segmentIndex * (0.45f + 0.55f)
    val adjustedPos = (position % 1f + 1f) % 1f

    if (adjustedPos < 1f - 0.45f) {
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * adjustedPos, 0f),
            size = Size(size.width * 0.45f, size.height),
            cornerRadius = cornerRadius,
        )
    } else {
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * adjustedPos, 0f),
            size = Size(size.width * (1f - adjustedPos), size.height),
            cornerRadius = cornerRadius,
        )
        val remainingWidth = adjustedPos + 0.45f - 1f
        if (remainingWidth > 0) {
            drawRoundRect(
                color = color,
                size = Size(size.width * remainingWidth, size.height),
                cornerRadius = cornerRadius,
            )
        }
    }
}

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

    /** Default [MiuixStyle] for [LinearProgressIndicator]. */
    val LinearDefaultStyle: MiuixStyle = MiuixStyle {
        height(DefaultLinearProgressIndicatorHeight)
        background(colors.secondaryContainer)
        contentColor(colors.primary)
        cornerRadius(50.dp)
    }

    /** Default [MiuixStyle] for [CircularProgressIndicator]. */
    val CircularDefaultStyle: MiuixStyle = MiuixStyle {
        size(DefaultCircularProgressIndicatorSize)
        background(colors.secondaryContainer)
        contentColor(colors.primary)
        borderWidth(DefaultCircularProgressIndicatorStrokeWidth)
    }

    /** Default [MiuixStyle] for [InfiniteProgressIndicator]. */
    val InfiniteDefaultStyle: MiuixStyle = MiuixStyle {
        size(DefaultInfiniteProgressIndicatorSize)
        contentColor(Color.Gray)
        borderWidth(DefaultInfiniteProgressIndicatorStrokeWidth)
    }

    /**
     * The default [ProgressIndicatorColors] used by [LinearProgressIndicator] and [CircularProgressIndicator].
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use ProgressIndicatorDefaults.LinearDefaultStyle / CircularDefaultStyle with style = ... instead.",
        level = DeprecationLevel.WARNING,
    )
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

@Deprecated(
    message = "Use MiuixStyle with LinearProgressIndicator(style = ...) or CircularProgressIndicator(style = ...) instead.",
    level = DeprecationLevel.WARNING,
)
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
