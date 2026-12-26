// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.anim.SinOutEasing
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.brushOrNull
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.intersectIntRect
import top.yukonga.miuix.kmp.window.windowInsetsBounds
import kotlin.math.abs
import kotlin.math.min

private fun PopupPositionProvider.Align.resolve(layoutDirection: LayoutDirection): PopupPositionProvider.Align {
    if (layoutDirection == LayoutDirection.Ltr) return this
    return when (this) {
        PopupPositionProvider.Align.Start -> PopupPositionProvider.Align.End
        PopupPositionProvider.Align.End -> PopupPositionProvider.Align.Start
        PopupPositionProvider.Align.TopStart -> PopupPositionProvider.Align.TopEnd
        PopupPositionProvider.Align.TopEnd -> PopupPositionProvider.Align.TopStart
        PopupPositionProvider.Align.BottomStart -> PopupPositionProvider.Align.BottomEnd
        PopupPositionProvider.Align.BottomEnd -> PopupPositionProvider.Align.BottomStart
    }
}

private const val MAX_ITEMS_FOR_WIDTH = 8
private const val MAX_ITEMS_FOR_HEIGHT = 8

/**
 * A column that automatically aligns the width to the widest item.
 *
 * @param content The items
 */
@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun ListPopupColumn(
    content: @Composable () -> Unit,
) {
    val scrollState = rememberScrollState()

    val measurePolicy = remember {
        object : MeasurePolicy {
            override fun MeasureScope.measure(
                measurables: List<Measurable>,
                constraints: Constraints,
            ): MeasureResult {
                val minPx = 200.dp.roundToPx()
                val maxPx = 288.dp.roundToPx()
                val widthCount = min(MAX_ITEMS_FOR_WIDTH, measurables.size)
                var maxIntrinsic = 0
                for (i in 0 until widthCount) {
                    val w = measurables[i].maxIntrinsicWidth(constraints.maxHeight)
                    if (w > maxIntrinsic) maxIntrinsic = w
                }
                val parentMin = constraints.minWidth
                val parentMax = constraints.maxWidth
                val upper = maxOf(maxPx, parentMin).coerceAtMost(parentMax)
                val lower = maxOf(minPx, parentMin).coerceAtMost(upper)
                val listWidth = maxIntrinsic.coerceIn(lower, upper)

                val childConstraints = constraints.copy(minWidth = listWidth, maxWidth = listWidth, minHeight = 0)

                val placeables = ArrayList<Placeable>(measurables.size)
                var listHeight = 0
                for (i in measurables.indices) {
                    val p = measurables[i].measure(childConstraints)
                    placeables.add(p)
                    listHeight += p.height
                }

                return layout(listWidth, listHeight) {
                    var currentY = 0
                    for (i in placeables.indices) {
                        val p = placeables[i]
                        p.placeRelative(0, currentY)
                        currentY += p.height
                    }
                }
            }

            override fun IntrinsicMeasureScope.minIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int,
            ): Int {
                val minPx = 200.dp.roundToPx()
                val maxPx = 288.dp.roundToPx()
                val widthCount = min(MAX_ITEMS_FOR_WIDTH, measurables.size)
                var maxIntrinsic = 0
                for (i in 0 until widthCount) {
                    val w = measurables[i].maxIntrinsicWidth(Int.MAX_VALUE)
                    if (w > maxIntrinsic) maxIntrinsic = w
                }
                val listWidth = if (width != Constraints.Infinity && width > 0) {
                    maxIntrinsic.coerceIn(minPx.coerceAtMost(width), maxPx.coerceAtMost(width))
                } else {
                    maxIntrinsic.coerceIn(minPx, maxPx)
                }

                val heightCount = min(MAX_ITEMS_FOR_HEIGHT, measurables.size)
                var height = 0
                for (i in 0 until heightCount) {
                    height += measurables[i].minIntrinsicHeight(listWidth)
                }
                return height
            }
        }
    }

    Layout(
        content = content,
        modifier = Modifier
            .focusGroup()
            .height(IntrinsicSize.Min)
            .verticalScrollBar(
                state = scrollState,
                trackPadding = PaddingValues(vertical = 12.dp),
                isFadeEnabled = false,
                interactive = false,
            )
            .verticalScroll(state = scrollState),
        measurePolicy = measurePolicy,
    )
}

@Stable
interface PopupPositionProvider {
    /**
     * Calculate the position (offset) of Popup
     *
     * @param anchorBounds Bounds of the anchored (parent) component
     * @param windowBounds Bounds of the safe area of window (excluding [WindowInsets.Companion.systemBars]
     *   and [WindowInsets.Companion.displayCutout], intersected with the popup host)
     * @param layoutDirection [LayoutDirection]
     * @param popupContentSize Actual size of the popup content
     * @param popupMargin (Extra) Margins for the popup content. See [PopupPositionProvider.getMargins]
     * @param alignment Alignment of the popup (relative to the window). See [PopupPositionProvider.Align]
     */
    fun calculatePosition(
        anchorBounds: IntRect,
        windowBounds: IntRect,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
        popupMargin: IntRect,
        alignment: Align,
    ): IntOffset

    /**
     * (Extra) Margins for the popup content.
     */
    fun getMargins(): PaddingValues

    /**
     * Position relative to the window, not relative to the anchor!
     */
    enum class Align {
        Start,
        End,
        TopStart,
        TopEnd,
        BottomStart,
        BottomEnd,
    }
}

object ListPopupDefaults {
    /** Default animation spec driving the scale/clip-reveal fraction progress of the popup. */
    val FractionAnimationSpec = spring(dampingRatio = 0.82f, stiffness = 362.5f, visibilityThreshold = 0.001f)

    /** Default animation spec driving the popup content alpha while entering. */
    val AlphaEnterAnimationSpec = tween<Float>(durationMillis = 200)

    /** Default animation spec driving the popup content alpha while exiting. */
    val AlphaExitAnimationSpec = tween<Float>(durationMillis = 150)

    /** Default animation spec driving the background dim while entering. */
    val DimEnterAnimationSpec = tween<Float>(durationMillis = 300, easing = SinOutEasing)

    /** Default animation spec driving the background dim while exiting. */
    val DimExitAnimationSpec = tween<Float>(durationMillis = 150, easing = SinOutEasing)

    /** Default animation spec used to settle the popup back to its resting state after a gesture. */
    val ResetAnimationSpec = spring(dampingRatio = 0.82f, stiffness = 362.5f, visibilityThreshold = 0.001f)

    /**
     * Default minimum width of the popup. Also matches the lower clamp inside
     * [ListPopupColumn]'s width measurement.
     */
    val MinWidth = 200.dp

    /**
     * Default corner radius of the popup container.
     */
    val CornerRadius = 16.dp

    /**
     * Default minimum height the popup will occupy when measured. Used as the floor for the
     * effective `maxHeight` and `minHeight` constraints during placement.
     */
    val MinPopupHeight = 50.dp

    /** Built-in default [MiuixStyle] for list popup containers (`MiuixTheme.styles.listPopup`). */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surfaceContainer)
        cornerRadius(CornerRadius)
    }

    /**
     * Creates a [PopupPositionProvider] that anchors the popup directly below (or above when there
     * is no room) the anchor, used by dropdown-style list popups.
     *
     * @param verticalMargin The extra vertical margin between the popup and the anchor.
     * @param horizontalMargin The extra horizontal margin applied to the popup.
     */
    fun dropdownPositionProvider(
        verticalMargin: Dp = 8.dp,
        horizontalMargin: Dp = 0.dp,
    ): PopupPositionProvider = object : PopupPositionProvider {
        private val margins = PaddingValues(horizontal = horizontalMargin, vertical = verticalMargin)

        override fun calculatePosition(
            anchorBounds: IntRect,
            windowBounds: IntRect,
            layoutDirection: LayoutDirection,
            popupContentSize: IntSize,
            popupMargin: IntRect,
            alignment: PopupPositionProvider.Align,
        ): IntOffset {
            val offsetX = if (alignment.resolve(layoutDirection) == PopupPositionProvider.Align.End) {
                anchorBounds.right - popupContentSize.width - popupMargin.right
            } else {
                anchorBounds.left + popupMargin.left
            }
            val offsetY = if (windowBounds.bottom - popupMargin.bottom - anchorBounds.bottom >= popupContentSize.height) {
                // Show below
                anchorBounds.bottom + popupMargin.bottom
            } else if (anchorBounds.top - windowBounds.top - popupMargin.top >= popupContentSize.height) {
                // Show above
                anchorBounds.top - popupContentSize.height - popupMargin.top
            } else {
                // Middle
                anchorBounds.top + anchorBounds.height / 2 - popupContentSize.height / 2
            }
            return clampPopupPosition(offsetX, offsetY, windowBounds, popupContentSize, popupMargin)
        }

        override fun getMargins(): PaddingValues = margins
    }

    /** Default dropdown [PopupPositionProvider] created by [dropdownPositionProvider]. */
    val DropdownPositionProvider: PopupPositionProvider = dropdownPositionProvider()

    /** A [PopupPositionProvider] that anchors the popup to a corner of the anchor for context menus. */
    val ContextMenuPositionProvider = object : PopupPositionProvider {
        override fun calculatePosition(
            anchorBounds: IntRect,
            windowBounds: IntRect,
            layoutDirection: LayoutDirection,
            popupContentSize: IntSize,
            popupMargin: IntRect,
            alignment: PopupPositionProvider.Align,
        ): IntOffset {
            val offsetX: Int
            val offsetY: Int
            when (alignment.resolve(layoutDirection)) {
                PopupPositionProvider.Align.TopStart -> {
                    offsetX = anchorBounds.left + popupMargin.left
                    offsetY = anchorBounds.bottom + popupMargin.top
                }

                PopupPositionProvider.Align.TopEnd -> {
                    offsetX = anchorBounds.right - popupContentSize.width - popupMargin.right
                    offsetY = anchorBounds.bottom + popupMargin.top
                }

                PopupPositionProvider.Align.BottomStart -> {
                    offsetX = anchorBounds.left + popupMargin.left
                    offsetY = anchorBounds.top - popupContentSize.height - popupMargin.bottom
                }

                PopupPositionProvider.Align.BottomEnd -> {
                    offsetX = anchorBounds.right - popupContentSize.width - popupMargin.right
                    offsetY = anchorBounds.top - popupContentSize.height - popupMargin.bottom
                }

                else -> {
                    // Fallback
                    offsetX = if (alignment.resolve(layoutDirection) == PopupPositionProvider.Align.End) {
                        anchorBounds.right - popupContentSize.width - popupMargin.right
                    } else {
                        anchorBounds.left + popupMargin.left
                    }
                    offsetY = if (windowBounds.bottom - popupMargin.bottom - anchorBounds.bottom >= popupContentSize.height) {
                        // Show below
                        anchorBounds.bottom + popupMargin.bottom
                    } else if (anchorBounds.top - windowBounds.top - popupMargin.top >= popupContentSize.height) {
                        // Show above
                        anchorBounds.top - popupContentSize.height - popupMargin.top
                    } else {
                        // Middle
                        anchorBounds.top + anchorBounds.height / 2 - popupContentSize.height / 2
                    }
                }
            }
            return clampPopupPosition(offsetX, offsetY, windowBounds, popupContentSize, popupMargin)
        }

        private val ZeroMargins = PaddingValues(0.dp)

        override fun getMargins(): PaddingValues = ZeroMargins
    }
}

private fun clampPopupPosition(
    offsetX: Int,
    offsetY: Int,
    windowBounds: IntRect,
    popupContentSize: IntSize,
    popupMargin: IntRect,
): IntOffset {
    val fitsHorizontalMargins = popupContentSize.width <= windowBounds.width - popupMargin.left - popupMargin.right
    val minX = if (fitsHorizontalMargins) windowBounds.left + popupMargin.left else windowBounds.left
    val maxX = if (fitsHorizontalMargins) {
        windowBounds.right - popupContentSize.width - popupMargin.right
    } else {
        (windowBounds.right - popupContentSize.width).coerceAtLeast(windowBounds.left)
    }
    val fitsVerticalMargins = popupContentSize.height <= windowBounds.height - popupMargin.top - popupMargin.bottom
    val minY = if (fitsVerticalMargins) windowBounds.top + popupMargin.top else windowBounds.top
    val maxY = if (fitsVerticalMargins) {
        windowBounds.bottom - popupContentSize.height - popupMargin.bottom
    } else {
        (windowBounds.bottom - popupContentSize.height).coerceAtLeast(windowBounds.top)
    }
    return IntOffset(
        x = offsetX.coerceIn(minX, maxX.coerceAtLeast(minX)),
        y = offsetY.coerceIn(minY, maxY.coerceAtLeast(minY)),
    )
}

internal fun safeTransformOrigin(x: Float, y: Float): TransformOrigin {
    val safeX = if (x.isNaN() || x < 0f) 0f else x
    val safeY = if (y.isNaN() || y < 0f) 0f else y
    return TransformOrigin(safeX, safeY)
}

/**
 * Describes how the popup is placed relative to its anchor, used to drive the directional reveal
 * and transform origin.
 *
 * @property showBelow Whether the popup is shown below the anchor.
 * @property showAbove Whether the popup is shown above the anchor.
 * @property isRightAligned Whether the popup is aligned to the right edge of the anchor.
 * @property pivotFractionX Normalized horizontal anchor pivot within the popup (`0f` = left, `1f` = right).
 * @property pivotFractionY Normalized vertical anchor pivot within the popup (`0f` = top, `1f` = bottom).
 */
@Immutable
data class PopupLayoutPosition(
    val showBelow: Boolean,
    val showAbove: Boolean,
    val isRightAligned: Boolean,
    val pivotFractionX: Float = if (isRightAligned) 1f else 0f,
    val pivotFractionY: Float = when {
        !showBelow && !showAbove -> 0.5f
        showBelow -> 0f
        else -> 1f
    },
)

/**
 * The resolved layout information for a list popup, produced by [rememberListPopupLayoutInfo].
 *
 * @property windowBounds Bounds of the safe area of the window the popup is placed within.
 * @property popupMargin The (extra) margins applied around the popup content.
 * @property effectiveTransformOrigin The transform origin in window coordinates used to scale the popup from its anchor corner.
 * @property localTransformOrigin The transform origin local to the popup content used by its [graphicsLayer] scaling.
 * @property popupLayoutPosition The resolved [PopupLayoutPosition] describing how the popup is placed relative to its anchor.
 */
@Immutable
data class ListPopupLayoutInfo(
    val windowBounds: IntRect,
    val popupMargin: IntRect,
    val effectiveTransformOrigin: TransformOrigin,
    val localTransformOrigin: TransformOrigin,
    val popupLayoutPosition: PopupLayoutPosition,
)

/**
 * Computes and remembers the [ListPopupLayoutInfo] for a list popup from its anchor and content size.
 *
 * @param alignment The [PopupPositionProvider.Align] of the popup relative to the window.
 * @param popupPositionProvider The [PopupPositionProvider] that computes the popup offset and margins.
 * @param parentBounds The bounds of the anchor (parent) component in window coordinates.
 * @param popupContentSize The measured size of the popup content; [IntSize.Zero] before it is measured.
 */
@Composable
fun rememberListPopupLayoutInfo(
    alignment: PopupPositionProvider.Align,
    popupPositionProvider: PopupPositionProvider,
    parentBounds: IntRect,
    popupContentSize: IntSize,
): ListPopupLayoutInfo = rememberListPopupLayoutInfo(alignment, popupPositionProvider, parentBounds, popupContentSize, componentBounds = null)

@Composable
internal fun rememberListPopupLayoutInfo(
    alignment: PopupPositionProvider.Align,
    popupPositionProvider: PopupPositionProvider,
    parentBounds: IntRect,
    popupContentSize: IntSize,
    componentBounds: IntRect?,
): ListPopupLayoutInfo {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val layoutDirection = LocalLayoutDirection.current
    val systemBars = WindowInsets.systemBars
    val displayCutout = WindowInsets.displayCutout
    val safeInsets = remember(systemBars, displayCutout) {
        systemBars.union(displayCutout)
    }

    val margins = popupPositionProvider.getMargins()
    val popupMargin = remember(layoutDirection, density, margins) {
        with(density) {
            IntRect(
                left = margins.calculateLeftPadding(layoutDirection).roundToPx(),
                top = margins.calculateTopPadding().roundToPx(),
                right = margins.calculateRightPadding(layoutDirection).roundToPx(),
                bottom = margins.calculateBottomPadding().roundToPx(),
            )
        }
    }

    val containerSize = windowInfo.containerSize

    val systemBounds = windowInsetsBounds(safeInsets, containerSize, density, layoutDirection)
    val windowBounds = if (componentBounds != null) {
        intersectIntRect(systemBounds, componentBounds)
    } else {
        systemBounds
    }

    val predictedTransformOrigin = remember(alignment, popupMargin, parentBounds, layoutDirection, containerSize) {
        val xInWindow = when (alignment.resolve(layoutDirection)) {
            PopupPositionProvider.Align.End,
            PopupPositionProvider.Align.TopEnd,
            PopupPositionProvider.Align.BottomEnd,
            -> parentBounds.right - popupMargin.right

            else -> parentBounds.left + popupMargin.left
        }
        val yInWindow = when (alignment.resolve(layoutDirection)) {
            PopupPositionProvider.Align.BottomEnd, PopupPositionProvider.Align.BottomStart ->
                parentBounds.top - popupMargin.bottom

            else ->
                parentBounds.bottom + popupMargin.bottom
        }
        safeTransformOrigin(
            xInWindow / containerSize.width.toFloat(),
            yInWindow / containerSize.height.toFloat(),
        )
    }

    val calculatedOffset = remember(
        popupContentSize,
        windowBounds,
        parentBounds,
        alignment,
        layoutDirection,
        popupMargin,
        popupPositionProvider,
    ) {
        if (popupContentSize == IntSize.Zero) {
            IntOffset.Zero
        } else {
            popupPositionProvider.calculatePosition(
                parentBounds,
                windowBounds,
                layoutDirection,
                popupContentSize,
                popupMargin,
                alignment,
            )
        }
    }

    val popupLayoutPosition = remember(
        popupContentSize,
        windowBounds,
        parentBounds,
        alignment,
        calculatedOffset,
        layoutDirection,
    ) {
        if (popupContentSize == IntSize.Zero) {
            val isRightAligned = when (alignment.resolve(layoutDirection)) {
                PopupPositionProvider.Align.End,
                PopupPositionProvider.Align.TopEnd,
                PopupPositionProvider.Align.BottomEnd,
                -> true

                else -> false
            }
            PopupLayoutPosition(showBelow = true, showAbove = false, isRightAligned = isRightAligned)
        } else {
            resolvePopupLayoutPosition(parentBounds, popupContentSize, calculatedOffset)
        }
    }

    val localTransformOrigin = remember(popupLayoutPosition) {
        resolveLocalTransformOrigin(popupLayoutPosition)
    }

    val effectiveTransformOrigin = remember(
        popupContentSize,
        calculatedOffset,
        popupLayoutPosition,
        containerSize,
        predictedTransformOrigin,
    ) {
        if (popupContentSize == IntSize.Zero) {
            predictedTransformOrigin
        } else {
            val cornerX = calculatedOffset.x + popupContentSize.width * popupLayoutPosition.pivotFractionX
            val cornerY = calculatedOffset.y + popupContentSize.height * popupLayoutPosition.pivotFractionY

            safeTransformOrigin(
                cornerX / containerSize.width.toFloat(),
                cornerY / containerSize.height.toFloat(),
            )
        }
    }

    return ListPopupLayoutInfo(
        windowBounds = windowBounds,
        popupMargin = popupMargin,
        effectiveTransformOrigin = effectiveTransformOrigin,
        localTransformOrigin = localTransformOrigin,
        popupLayoutPosition = popupLayoutPosition,
    )
}

internal fun resolvePopupLayoutPosition(
    parentBounds: IntRect,
    popupContentSize: IntSize,
    calculatedOffset: IntOffset,
): PopupLayoutPosition {
    val popupTop = calculatedOffset.y
    val popupBottom = popupTop + popupContentSize.height
    val anchorCenterY = parentBounds.top + parentBounds.height / 2f
    val pivotFractionY = if (popupContentSize.height > 0) {
        ((anchorCenterY - popupTop) / popupContentSize.height).coerceIn(0f, 1f)
    } else {
        0f
    }
    val showBelow = popupTop >= parentBounds.bottom || (pivotFractionY == 0f && popupBottom > parentBounds.bottom)
    val showAbove = !showBelow && (popupBottom <= parentBounds.top || (pivotFractionY == 1f && popupTop < parentBounds.top))

    val popupLeft = calculatedOffset.x
    val popupRight = popupLeft + popupContentSize.width
    val distLeft = abs(popupLeft - parentBounds.left)
    val distRight = abs(popupRight - parentBounds.right)
    val isRightAligned = distRight < distLeft
    val pivotFractionX = when {
        popupContentSize.width <= 0 -> if (isRightAligned) 1f else 0f

        parentBounds.left > popupLeft && parentBounds.right < popupRight ->
            ((parentBounds.left + parentBounds.width / 2f - popupLeft) / popupContentSize.width).coerceIn(0f, 1f)

        isRightAligned -> 1f

        else -> 0f
    }

    return PopupLayoutPosition(
        showBelow = showBelow,
        showAbove = showAbove,
        isRightAligned = isRightAligned,
        pivotFractionX = pivotFractionX,
        pivotFractionY = pivotFractionY,
    )
}

internal fun resolveLocalTransformOrigin(
    popupLayoutPosition: PopupLayoutPosition,
): TransformOrigin = TransformOrigin(
    pivotFractionX = popupLayoutPosition.pivotFractionX.coerceIn(0f, 1f),
    pivotFractionY = popupLayoutPosition.pivotFractionY.coerceIn(0f, 1f),
)

internal class PopupPlacementHolder(
    initialPosition: PopupLayoutPosition,
    initialTransformOrigin: TransformOrigin,
) {
    var popupLayoutPosition by mutableStateOf(initialPosition)
    var localTransformOrigin by mutableStateOf(initialTransformOrigin)
}

/**
 * The scaling, fading and clip-revealing container that hosts a list popup's content.
 *
 * @param popupContentSize The last reported size of the content, compared against the latest
 *   measurement to avoid redundant [onPopupContentSizeChange] callbacks.
 * @param onPopupContentSizeChange Called when the measured content size changes.
 * @param fractionProgress Provides the current scale/clip-reveal fraction (0 → 1) of the popup.
 * @param alphaProgress Provides the current alpha (0 → 1) of the popup content.
 * @param popupLayoutPosition The [PopupLayoutPosition] describing the popup's spawn direction.
 * @param localTransformOrigin The transform origin local to the content used while scaling.
 * @param modifier The modifier to be applied to the popup container.
 * @param content The content of the popup.
 */
@Composable
fun ListPopupContent(
    popupContentSize: IntSize,
    onPopupContentSizeChange: (IntSize) -> Unit,
    fractionProgress: () -> Float,
    alphaProgress: () -> Float,
    popupLayoutPosition: PopupLayoutPosition,
    localTransformOrigin: TransformOrigin,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    ListPopupContentImpl(
        fractionProgress = fractionProgress,
        alphaProgress = alphaProgress,
        popupLayoutPosition = { popupLayoutPosition },
        localTransformOrigin = { localTransformOrigin },
        style = style,
        modifier = modifier.onGloballyPositioned { coordinates ->
            val size = coordinates.size
            if (popupContentSize != size) onPopupContentSizeChange(size)
        },
        content = content,
    )
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
internal fun ListPopupContentImpl(
    fractionProgress: () -> Float,
    alphaProgress: () -> Float,
    popupLayoutPosition: () -> PopupLayoutPosition,
    localTransformOrigin: () -> TransformOrigin,
    modifier: Modifier = Modifier,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.listPopup
    val mergedStyle = remember(themeStyle, style) {
        ListPopupDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val surfaceDecoration = remember(resolver) {
        var lastBg = Color.Transparent
        var lastCorner = ListPopupDefaults.CornerRadius
        var lastBorderWidth = 0.dp
        var lastBorderColor = Color.Transparent
        var lastBorderBrush: Brush? = null
        val cornerProvider = {
            resolver.resolve(lastCorner) { MiuixStyleProperties.CornerTopStart.value }
                .also { lastCorner = it }
        }
        Triple(
            cornerProvider,
            Modifier.drawBehind {
                val bg = resolver.resolve(lastBg) { MiuixStyleProperties.Background.value.asColor() }
                    .also { lastBg = it }
                    .takeOrElse { Color.Transparent }
                if (bg != Color.Transparent) {
                    drawRect(bg)
                }
            },
            Modifier.squircleBorder(
                width = {
                    resolver.resolve(lastBorderWidth) { MiuixStyleProperties.BorderWidth.value }
                        .also { lastBorderWidth = it }
                },
                color = {
                    resolver.resolve(lastBorderColor) { MiuixStyleProperties.BorderFill.value.asColor() }
                        .also { lastBorderColor = it }
                },
                cornerRadius = cornerProvider,
                brush = {
                    resolver.resolve(lastBorderBrush) { MiuixStyleProperties.BorderFill.value.brushOrNull() }
                        .also { lastBorderBrush = it }
                },
            ),
        )
    }

    Box(
        // The layer must precede the user modifier: draw modifiers before a graphicsLayer don't follow its transform (issue #373).
        modifier = Modifier
            .graphicsLayer {
                val fraction = fractionProgress()
                val scale = 0.15f + 0.85f * fraction
                scaleX = scale
                scaleY = scale
                alpha = alphaProgress()
                transformOrigin = localTransformOrigin()
            }
            .bindMiuixStyleResolver(resolver)
            .then(modifier)
            .popupClipReveal(fractionProgress, popupLayoutPosition, surfaceDecoration.first, isSquircleEnabled())
            .then(surfaceDecoration.second)
            .then(surfaceDecoration.third),
    ) {
        content()
    }
}

/**
 * Directional clip-reveal used during popup enter/exit. As [fractionProgress] moves 0 → 1, the
 * visible band expands from [PopupLayoutPosition.pivotFractionY] (`0f` = top, `1f` = bottom, or
 * any intermediate anchor fraction). The band is shaped as a squircle (via [addSquircleRect]) so
 * its corners stay aligned with [squircleSurface] / [squircleClip], falling back to a rounded
 * rectangle when [squircleEnabled] is `false`.
 */
fun Modifier.popupClipReveal(
    fractionProgress: () -> Float,
    popupLayoutPosition: PopupLayoutPosition,
    cornerRadius: Dp,
    squircleEnabled: Boolean,
): Modifier = this then PopupClipRevealElement(
    fractionProgress = fractionProgress,
    popupLayoutPositionProvider = { popupLayoutPosition },
    cornerRadiusProvider = { cornerRadius },
    squircleEnabled = squircleEnabled,
)

internal fun Modifier.popupClipReveal(
    fractionProgress: () -> Float,
    popupLayoutPosition: () -> PopupLayoutPosition,
    cornerRadius: Dp,
    squircleEnabled: Boolean,
): Modifier = this then PopupClipRevealElement(
    fractionProgress = fractionProgress,
    popupLayoutPositionProvider = popupLayoutPosition,
    cornerRadiusProvider = { cornerRadius },
    squircleEnabled = squircleEnabled,
)

internal fun Modifier.popupClipReveal(
    fractionProgress: () -> Float,
    popupLayoutPosition: () -> PopupLayoutPosition,
    cornerRadiusProvider: () -> Dp,
    squircleEnabled: Boolean,
): Modifier = this then PopupClipRevealElement(
    fractionProgress = fractionProgress,
    popupLayoutPositionProvider = popupLayoutPosition,
    cornerRadiusProvider = cornerRadiusProvider,
    squircleEnabled = squircleEnabled,
)

private class PopupClipRevealElement(
    private val fractionProgress: () -> Float,
    private val popupLayoutPositionProvider: () -> PopupLayoutPosition,
    private val cornerRadiusProvider: () -> Dp,
    private val squircleEnabled: Boolean,
) : ModifierNodeElement<PopupClipRevealNode>() {
    override fun create(): PopupClipRevealNode = PopupClipRevealNode(
        fractionProgress = fractionProgress,
        popupLayoutPositionProvider = popupLayoutPositionProvider,
        cornerRadiusProvider = cornerRadiusProvider,
        squircleEnabled = squircleEnabled,
    )

    override fun update(node: PopupClipRevealNode) {
        node.fractionProgress = fractionProgress
        node.popupLayoutPositionProvider = popupLayoutPositionProvider
        node.cornerRadiusProvider = cornerRadiusProvider
        node.squircleEnabled = squircleEnabled
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PopupClipRevealElement) return false
        return fractionProgress === other.fractionProgress &&
            popupLayoutPositionProvider === other.popupLayoutPositionProvider &&
            cornerRadiusProvider === other.cornerRadiusProvider &&
            squircleEnabled == other.squircleEnabled
    }

    override fun hashCode(): Int {
        var result = fractionProgress.hashCode()
        result = 31 * result + popupLayoutPositionProvider.hashCode()
        result = 31 * result + cornerRadiusProvider.hashCode()
        result = 31 * result + squircleEnabled.hashCode()
        return result
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "popupClipReveal"
        properties["squircleEnabled"] = squircleEnabled
    }
}

private class PopupClipRevealNode(
    var fractionProgress: () -> Float,
    var popupLayoutPositionProvider: () -> PopupLayoutPosition,
    var cornerRadiusProvider: () -> Dp,
    var squircleEnabled: Boolean,
) : Modifier.Node(),
    DrawModifierNode {
    private val path = Path()

    override fun ContentDrawScope.draw() {
        // Clamp — source spring overshoots; an oversized reveal path would cut downstream content.
        val progress = fractionProgress().coerceIn(0f, 1f)
        if (progress <= 0f) return

        val height = size.height
        val visibleHeight = height * progress
        if (visibleHeight <= 0f) return

        val pivotY = popupLayoutPositionProvider().pivotFractionY.coerceIn(0f, 1f)
        val clipStart = height * (1f - progress) * pivotY

        path.rewind()
        path.addSquircleRect(
            width = size.width,
            height = visibleHeight,
            cornerRadius = cornerRadiusProvider().toPx(),
            squircleEnabled = squircleEnabled,
        )
        if (clipStart == 0f) {
            clipPath(path) {
                this@draw.drawContent()
            }
        } else {
            translate(top = clipStart) {
                clipPath(path) {
                    translate(top = -clipStart) {
                        this@draw.drawContent()
                    }
                }
            }
        }
    }
}
