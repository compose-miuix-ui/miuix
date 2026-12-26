// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs

/**
 * A [NumberPicker] component with Miuix style.
 *
 * A vertical scroll picker that displays a range of numbers with the selected value centered.
 * Items fade out and scale down as they move away from the center.
 *
 * @param value The current selected value. If outside [range], it will be coerced into the range.
 * @param onValueChange The callback invoked when the selected value changes.
 * @param modifier The modifier to be applied to the [NumberPicker].
 * @param enabled Whether the [NumberPicker] is enabled for user interaction.
 * @param range The range of selectable values.
 * @param label A function that converts a value to its display string.
 * @param visibleItemCount The number of visible items. Must be odd and at least 3.
 * @param wrapAround Whether the picker wraps around from the last item to the first (infinite scrolling).
 * @param style [MiuixStyle] overrides applied on top of [NumberPickerDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.numberPicker`. Root `contentColor` styles unselected items, `selected`
 *   styles the centered item, and `disabled` styles disabled states.
 * @param textStyle The [TextStyle] for the picker items.
 * @param itemHeight The vertical spacing between item centers.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun NumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    range: IntRange = 0..10,
    label: (Int) -> String = { it.toString() },
    visibleItemCount: Int = 5,
    wrapAround: Boolean = false,
    style: MiuixStyle = MiuixStyle,
    textStyle: TextStyle = MiuixTheme.textStyles.title1,
    itemHeight: Dp = NumberPickerDefaults.ItemHeight,
) {
    require(visibleItemCount % 2 == 1 && visibleItemCount >= 3) {
        "visibleItemCount must be odd and at least 3, but was $visibleItemCount"
    }
    require(range.first <= range.last) {
        "range must not be empty"
    }

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val itemCount = range.last - range.first + 1
    val coercedValue = value.coerceIn(range)
    val currentIndex = coercedValue - range.first
    val halfVisibleCount = visibleItemCount / 2
    val hapticFeedback = LocalHapticFeedback.current
    val density = LocalDensity.current
    val totalHeight = itemHeight * (visibleItemCount - 1) + NumberPickerDefaults.ItemHeight
    val totalHeightPx = with(density) { totalHeight.roundToPx() }
    var measuredHeightPx by remember { mutableIntStateOf(-1) }
    val itemHeightPx = with(density) { itemHeight.toPx() } *
        if (measuredHeightPx >= 0 && totalHeightPx > 0) measuredHeightPx.toFloat() / totalHeightPx else 1f

    // Drag offset (updated synchronously, no coroutine needed)
    var dragOffset by remember { mutableFloatStateOf(0f) }
    // Fling/snap animated offset
    val flingAnimatable = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isUserScrolling by remember { mutableStateOf(false) }
    // Total offset combines drag + fling
    val totalOffset by remember {
        computedStateOf { dragOffset + flingAnimatable.value }
    }

    // Sync offset when value changes externally
    LaunchedEffect(coercedValue) {
        if (!isDragging && dragOffset == 0f) {
            flingAnimatable.snapTo(0f)
        }
    }

    // Haptic feedback when crossing item boundaries during scroll
    val effectiveIndex by remember(currentIndex, itemCount, wrapAround) {
        computedStateOf {
            val rawIndex = currentIndex + totalOffset.fastRoundToInt()
            if (wrapAround) {
                ((rawIndex % itemCount) + itemCount) % itemCount
            } else {
                rawIndex.coerceIn(0, itemCount - 1)
            }
        }
    }

    var lastHapticIndex by remember { mutableIntStateOf(currentIndex) }
    LaunchedEffect(Unit) {
        snapshotFlow { effectiveIndex }
            .distinctUntilChanged()
            .collect { index ->
                if (index != lastHapticIndex) {
                    if (isUserScrolling) {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    lastHapticIndex = index
                }
            }
    }

    val draggableState = rememberDraggableState { delta ->
        if (itemHeightPx > 0) {
            val newOffset = dragOffset - delta / itemHeightPx
            dragOffset = if (wrapAround) {
                newOffset
            } else {
                newOffset.coerceIn(
                    -(currentIndex.toFloat()),
                    (itemCount - 1 - currentIndex).toFloat(),
                )
            }
        }
    }

    val themeStyle = MiuixTheme.styles.numberPicker
    val mergedStyle = remember(themeStyle, style) {
        NumberPickerDefaults.DefaultStyle then themeStyle then style
    }
    val unselectedStyleState = rememberUpdatedStyleState(null) { s ->
        s.isEnabled = enabled
        s.isSelected = false
    }
    val selectedStyleState = rememberUpdatedStyleState(null) { s ->
        s.isEnabled = enabled
        s.isSelected = true
    }
    val unselectedResolver = rememberMiuixStyleResolver(mergedStyle, unselectedStyleState)
    val selectedResolver = rememberMiuixStyleResolver(mergedStyle, selectedStyleState)
    val rootModifiers = rememberMiuixStyleModifiers(unselectedResolver)

    val displayValue = label(coercedValue)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .then(rootModifiers.outer)
            .bindMiuixStyleResolver(selectedResolver)
            .clipToBounds()
            .semantics {
                contentDescription = "$displayValue, ${range.first} - ${range.last}"
            }
            .onSizeChanged { measuredHeightPx = it.height }
            .then(
                if (enabled) {
                    Modifier.draggable(
                        orientation = Orientation.Vertical,
                        state = draggableState,
                        onDragStarted = {
                            // Stop any ongoing fling animation
                            flingAnimatable.stop()
                            // Absorb fling remainder into drag
                            dragOffset += flingAnimatable.value
                            flingAnimatable.snapTo(0f)
                            isDragging = true
                            isUserScrolling = true
                        },
                        onDragStopped = { velocity ->
                            isDragging = false
                            if (itemHeightPx > 0) {
                                // Transfer drag offset to fling animatable
                                val currentDragOffset = dragOffset
                                dragOffset = 0f
                                flingAnimatable.snapTo(currentDragOffset)

                                val velocityInItems = -velocity / itemHeightPx
                                val decay = exponentialDecay<Float>(frictionMultiplier = 2f)
                                // Set bounds for non-wrap mode
                                if (!wrapAround) {
                                    val min = -(currentIndex.toFloat())
                                    val max = (itemCount - 1 - currentIndex).toFloat()
                                    flingAnimatable.updateBounds(min, max)
                                }
                                // Fling with real decay for natural inertia
                                flingAnimatable.animateDecay(velocityInItems, decay)
                                // Reset bounds
                                flingAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                                // Snap to nearest item
                                val snappedTarget = flingAnimatable.value.fastRoundToInt().toFloat()
                                flingAnimatable.animateTo(
                                    targetValue = snappedTarget,
                                    animationSpec = spring(dampingRatio = 1f, stiffness = 400f),
                                )
                                val offsetInt = flingAnimatable.value.fastRoundToInt()
                                val newIndex = if (wrapAround) {
                                    ((currentIndex + offsetInt) % itemCount + itemCount) % itemCount
                                } else {
                                    (currentIndex + offsetInt).coerceIn(0, itemCount - 1)
                                }
                                val newValue = range.first + newIndex
                                if (newValue != coercedValue) {
                                    currentOnValueChange(newValue)
                                }
                                isUserScrolling = false
                                flingAnimatable.snapTo(0f)
                            }
                        },
                    )
                } else {
                    Modifier
                },
            )
            .then(rootModifiers.overlay),
        contentAlignment = Alignment.Center,
    ) {
        if (itemHeightPx > 0) {
            val roundedOffsetState = remember {
                computedStateOf { totalOffset.fastRoundToInt() }
            }
            val roundedOffset by roundedOffsetState
            val resolvedTextStyle = remember(textStyle) {
                if (textStyle.fontWeight == null) textStyle.copy(fontWeight = FontWeight.SemiBold) else textStyle
            }
            val halfSpan = halfVisibleCount + 0.5f

            for (i in -halfVisibleCount - 1..halfVisibleCount + 1) {
                key(i) {
                    val rawItemIndex = currentIndex + i + roundedOffset
                    val itemIndex = if (wrapAround) {
                        ((rawItemIndex % itemCount) + itemCount) % itemCount
                    } else {
                        rawItemIndex
                    }
                    if (wrapAround || itemIndex in 0..<itemCount) {
                        val textColor = remember(i, halfSpan, selectedResolver, unselectedResolver) {
                            var lastSelected = Color.Unspecified
                            var lastUnselected = Color.Unspecified
                            ColorProducer {
                                val selectedColor = selectedResolver.resolve(lastSelected) {
                                    MiuixStyleProperties.ContentColor.value
                                }.also { lastSelected = it }.takeOrElse { Color.Unspecified }
                                val unselectedColor = unselectedResolver.resolve(lastUnselected) {
                                    MiuixStyleProperties.ContentColor.value
                                }.also { lastUnselected = it }.takeOrElse { selectedColor }
                                val distanceFromCenter = i.toFloat() - (totalOffset - roundedOffsetState.value)
                                val normalizedDistance = (abs(distanceFromCenter) / halfSpan).coerceIn(0f, 1f)
                                Color(
                                    red = lerp(selectedColor.red, unselectedColor.red, normalizedDistance),
                                    green = lerp(selectedColor.green, unselectedColor.green, normalizedDistance),
                                    blue = lerp(selectedColor.blue, unselectedColor.blue, normalizedDistance),
                                    alpha = lerp(selectedColor.alpha, unselectedColor.alpha, normalizedDistance),
                                )
                            }
                        }

                        val itemGraphicsModifier = remember(i, halfSpan, itemHeightPx) {
                            Modifier.graphicsLayer {
                                val distanceFromCenter = i.toFloat() - (totalOffset - roundedOffsetState.value)
                                val normalizedDistance = (abs(distanceFromCenter) / halfSpan).coerceIn(0f, 1f)
                                this.alpha = (1f - normalizedDistance) * (1f - normalizedDistance * 0.5f)
                                val scale = 1f - 0.2f * normalizedDistance
                                scaleX = scale
                                scaleY = scale
                                translationY = distanceFromCenter * itemHeightPx
                            }
                        }

                        Text(
                            text = label(range.first + itemIndex),
                            color = textColor,
                            modifier = itemGraphicsModifier,
                            style = resolvedTextStyle,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Contains default values used by [NumberPicker].
 */
object NumberPickerDefaults {

    val ItemHeight = 42.dp

    /** Built-in default [MiuixStyle] for [NumberPicker]. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        contentColor(colors.onSurfaceSecondary)
        selected {
            contentColor(colors.onSurface)
        }
        disabled {
            contentColor(colors.disabledOnSecondaryVariant)
            selected {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
    }

    /**
     * Creates the default [NumberPickerColors] for a [NumberPicker].
     *
     * @param selectedTextColor The color for the selected (center) item text.
     * @param unselectedTextColor The color for unselected item text.
     * @param disabledSelectedTextColor The color for the selected item text when disabled.
     * @param disabledUnselectedTextColor The color for unselected item text when disabled.
     */
    @Deprecated(
        message = "Use MiuixStyle with NumberPicker(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun colors(
        selectedTextColor: Color = MiuixTheme.colorScheme.onSurface,
        unselectedTextColor: Color = MiuixTheme.colorScheme.onSurfaceSecondary,
        disabledSelectedTextColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
        disabledUnselectedTextColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
    ): NumberPickerColors = remember(
        selectedTextColor,
        unselectedTextColor,
        disabledSelectedTextColor,
        disabledUnselectedTextColor,
    ) {
        NumberPickerColors(
            selectedTextColor = selectedTextColor,
            unselectedTextColor = unselectedTextColor,
            disabledSelectedTextColor = disabledSelectedTextColor,
            disabledUnselectedTextColor = disabledUnselectedTextColor,
        )
    }
}

/**
 * The colors for a [NumberPicker].
 *
 * @see NumberPickerDefaults.colors
 */
@Deprecated(
    message = "Use MiuixStyle with NumberPicker instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class NumberPickerColors(
    internal val selectedTextColor: Color,
    internal val unselectedTextColor: Color,
    internal val disabledSelectedTextColor: Color,
    internal val disabledUnselectedTextColor: Color,
) {

    @Stable
    internal fun selectedTextColor(enabled: Boolean): Color = if (enabled) selectedTextColor else disabledSelectedTextColor

    @Stable
    internal fun unselectedTextColor(enabled: Boolean): Color = if (enabled) unselectedTextColor else disabledUnselectedTextColor
}
