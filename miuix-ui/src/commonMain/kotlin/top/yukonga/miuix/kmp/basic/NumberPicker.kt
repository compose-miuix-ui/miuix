// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
 * @param colors The [NumberPickerColors] for this [NumberPicker].
 * @param textStyle The [TextStyle] for the picker items.
 * @param itemHeight The vertical spacing between item centers.
 */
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
    colors: NumberPickerColors = NumberPickerDefaults.colors(),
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
    val currentRange by rememberUpdatedState(range)
    val currentItemCount by rememberUpdatedState(itemCount)
    val currentWrapAround by rememberUpdatedState(wrapAround)
    val currentCoercedValue by rememberUpdatedState(coercedValue)
    val currentIndexState by rememberUpdatedState(currentIndex)
    val halfVisibleCount = visibleItemCount / 2
    val hapticFeedback = LocalHapticFeedback.current
    val density = LocalDensity.current
    val totalHeight = itemHeight * (visibleItemCount - 1) + NumberPickerDefaults.ItemHeight
    val totalHeightPx = with(density) { totalHeight.roundToPx() }
    var measuredHeightPx by remember { mutableIntStateOf(-1) }
    val itemHeightPx = with(density) { itemHeight.toPx() } *
        if (measuredHeightPx >= 0 && totalHeightPx > 0) measuredHeightPx.toFloat() / totalHeightPx else 1f
    val currentItemHeightPx by rememberUpdatedState(itemHeightPx)

    // Continuous scroll position in item-index coordinates: scrollAnimatable.value + dragDelta
    val scrollAnimatable = remember { Animatable(currentIndex.toFloat()) }
    var dragDelta by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isUserScrolling by remember { mutableStateOf(false) }
    var flingGeneration by remember { mutableIntStateOf(0) }
    var lastEmittedValue by remember { mutableIntStateOf(coercedValue) }
    var lastSyncedRange by remember { mutableStateOf(range) }
    val pendingEmittedValues = remember { ArrayDeque<Int>() }
    val scrollPosition by remember {
        computedStateOf {
            if (isUserScrolling) {
                scrollAnimatable.value + dragDelta
            } else {
                currentIndexState.toFloat()
            }
        }
    }

    fun emitValueIfChanged(newValue: Int) {
        if (newValue != lastEmittedValue) {
            lastEmittedValue = newValue
            pendingEmittedValues.addLast(newValue)
            currentOnValueChange(newValue)
        }
    }

    // Haptic feedback when crossing item boundaries during scroll
    val effectiveIndex by remember {
        computedStateOf {
            normalizePickerIndex(
                rawIndex = scrollPosition.fastRoundToInt(),
                itemCount = currentItemCount,
                wrapAround = currentWrapAround,
            )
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

    // Sync scroll position when value or range changes externally, and normalize/reconcile once idle
    LaunchedEffect(isUserScrolling, coercedValue, range) {
        val rangeChanged = range != lastSyncedRange
        lastSyncedRange = range
        if (!isUserScrolling) {
            pendingEmittedValues.clear()
            dragDelta = 0f
            lastEmittedValue = coercedValue
            lastHapticIndex = currentIndex
            if (scrollAnimatable.value != currentIndex.toFloat()) {
                scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                scrollAnimatable.snapTo(currentIndex.toFloat())
            }
        } else {
            val matchedIndex = pendingEmittedValues.indexOf(coercedValue)
            if (matchedIndex >= 0) {
                repeat(matchedIndex + 1) { pendingEmittedValues.removeFirst() }
            }
            if (!isDragging && (rangeChanged || (matchedIndex < 0 && coercedValue != lastEmittedValue))) {
                flingGeneration++
                isUserScrolling = false
                pendingEmittedValues.clear()
                dragDelta = 0f
                lastEmittedValue = coercedValue
                lastHapticIndex = currentIndex
                scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                scrollAnimatable.snapTo(currentIndex.toFloat())
            }
        }
    }

    LaunchedEffect(enabled) {
        if (!enabled && (isDragging || isUserScrolling)) {
            flingGeneration++
            isDragging = false
            isUserScrolling = false
            pendingEmittedValues.clear()
            dragDelta = 0f
            lastEmittedValue = currentCoercedValue
            lastHapticIndex = currentIndexState
            scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
            scrollAnimatable.snapTo(currentIndexState.toFloat())
        }
    }

    val draggableState = rememberDraggableState { delta ->
        if (itemHeightPx > 0) {
            val currentPosition = if (isUserScrolling) {
                scrollAnimatable.value + dragDelta
            } else {
                lastEmittedValue = coercedValue
                currentIndex.toFloat()
            }
            isDragging = true
            isUserScrolling = true
            val newPosition = currentPosition - delta / itemHeightPx
            val clampedPosition = if (wrapAround) {
                newPosition
            } else {
                newPosition.coerceIn(0f, (itemCount - 1).toFloat())
            }
            dragDelta = clampedPosition - scrollAnimatable.value
            val newIndex = normalizePickerIndex(
                rawIndex = clampedPosition.fastRoundToInt(),
                itemCount = itemCount,
                wrapAround = wrapAround,
            )
            emitValueIfChanged(range.first + newIndex)
        }
    }

    val displayValue = label(coercedValue)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .clipToBounds()
            .semantics {
                contentDescription = "$displayValue, ${range.first} - ${range.last}"
            }
            .onSizeChanged { measuredHeightPx = it.height }
            .draggable(
                orientation = Orientation.Vertical,
                state = draggableState,
                enabled = enabled,
                onDragStarted = {
                    val wasUserScrolling = isUserScrolling
                    flingGeneration++
                    isDragging = true
                    isUserScrolling = true
                    scrollAnimatable.stop()
                    scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                    if (!wasUserScrolling) {
                        dragDelta = 0f
                        lastEmittedValue = currentCoercedValue
                        scrollAnimatable.snapTo(currentIndexState.toFloat())
                    }
                    val caughtPosition = scrollAnimatable.value + dragDelta
                    val caughtIndex = normalizePickerIndex(
                        rawIndex = caughtPosition.fastRoundToInt(),
                        itemCount = currentItemCount,
                        wrapAround = currentWrapAround,
                    )
                    emitValueIfChanged(currentRange.first + caughtIndex)
                },
                onDragStopped = { velocity ->
                    val generation = ++flingGeneration
                    isDragging = false
                    val currentHeightPx = currentItemHeightPx
                    if (currentHeightPx > 0) {
                        val startPosition = scrollAnimatable.value + dragDelta
                        dragDelta = 0f
                        scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                        scrollAnimatable.snapTo(startPosition)

                        val rangeSnapshot = currentRange
                        val countSnapshot = currentItemCount
                        val wrapSnapshot = currentWrapAround
                        val velocityInItems = -velocity / currentHeightPx
                        val decay = exponentialDecay<Float>(frictionMultiplier = 2f)

                        val rawDecayTarget = decay.calculateTargetValue(startPosition, velocityInItems)
                        val clampedDecayTarget = if (wrapSnapshot) {
                            rawDecayTarget
                        } else {
                            rawDecayTarget.coerceIn(0f, (countSnapshot - 1).toFloat())
                        }
                        val targetPosition = clampedDecayTarget.fastRoundToInt().toFloat()
                        val targetIndex = normalizePickerIndex(
                            rawIndex = targetPosition.fastRoundToInt(),
                            itemCount = countSnapshot,
                            wrapAround = wrapSnapshot,
                        )
                        emitValueIfChanged(rangeSnapshot.first + targetIndex)

                        try {
                            if (!wrapSnapshot) {
                                scrollAnimatable.updateBounds(0f, (countSnapshot - 1).toFloat())
                            }
                            scrollAnimatable.animateDecay(velocityInItems, decay)
                            scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                            scrollAnimatable.animateTo(
                                targetValue = targetPosition,
                                animationSpec = spring(dampingRatio = 1f, stiffness = 400f),
                            )
                        } finally {
                            if (flingGeneration == generation) {
                                scrollAnimatable.updateBounds(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
                                isUserScrolling = false
                            }
                        }
                    } else if (flingGeneration == generation) {
                        isUserScrolling = false
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (itemHeightPx > 0) {
            val roundedPositionState = remember {
                computedStateOf { scrollPosition.fastRoundToInt() }
            }
            val roundedPosition by roundedPositionState
            val selectedColor = colors.selectedTextColor(enabled)
            val unselectedColor = colors.unselectedTextColor(enabled)
            val resolvedTextStyle = remember(textStyle) {
                if (textStyle.fontWeight == null) textStyle.copy(fontWeight = FontWeight.SemiBold) else textStyle
            }
            val halfSpan = halfVisibleCount + 0.5f

            for (i in -halfVisibleCount - 1..halfVisibleCount + 1) {
                key(i) {
                    val rawItemIndex = roundedPosition + i
                    val itemIndex = if (wrapAround) {
                        ((rawItemIndex % itemCount) + itemCount) % itemCount
                    } else {
                        rawItemIndex
                    }
                    if (wrapAround || itemIndex in 0..<itemCount) {
                        val textColor = remember(i, halfSpan, selectedColor, unselectedColor) {
                            ColorProducer {
                                val distanceFromCenter = i.toFloat() - (scrollPosition - roundedPositionState.value)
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
                                val distanceFromCenter = i.toFloat() - (scrollPosition - roundedPositionState.value)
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

private fun normalizePickerIndex(rawIndex: Int, itemCount: Int, wrapAround: Boolean): Int = if (wrapAround) {
    ((rawIndex % itemCount) + itemCount) % itemCount
} else {
    rawIndex.coerceIn(0, itemCount - 1)
}

/**
 * Contains default values used by [NumberPicker].
 */
object NumberPickerDefaults {

    val ItemHeight = 42.dp

    /**
     * Creates the default [NumberPickerColors] for a [NumberPicker].
     *
     * @param selectedTextColor The color for the selected (center) item text.
     * @param unselectedTextColor The color for unselected item text.
     * @param disabledSelectedTextColor The color for the selected item text when disabled.
     * @param disabledUnselectedTextColor The color for unselected item text when disabled.
     */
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
@Immutable
data class NumberPickerColors(
    private val selectedTextColor: Color,
    private val unselectedTextColor: Color,
    private val disabledSelectedTextColor: Color,
    private val disabledUnselectedTextColor: Color,
) {

    @Stable
    internal fun selectedTextColor(enabled: Boolean): Color = if (enabled) selectedTextColor else disabledSelectedTextColor

    @Stable
    internal fun unselectedTextColor(enabled: Boolean): Color = if (enabled) unselectedTextColor else disabledUnselectedTextColor
}
