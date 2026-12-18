// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.PopupLayoutPosition
import top.yukonga.miuix.kmp.basic.popupClipReveal
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.brushOrNull
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

private var deeperChildrenWarned = false

private val CascadingDividerStyle: MiuixStyle = MiuixStyle {
    height(1.5.dp)
}

private val CascadeShadow: Shadow = Shadow(
    radius = 24.dp,
    color = Color.Black.copy(alpha = 0.18f),
    spread = 0.dp,
    offset = DpOffset(0.dp, 6.dp),
)

/** Primary side of a cascading popup. While a secondary is expanded, scales to
 *  [PRIMARY_SHRUNK_SCALE] under a translucent mask. */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
internal fun CascadingPrimaryContent(
    entries: List<DropdownEntry>,
    expandedItem: DropdownItem?,
    onExpand: (CascadingItemPosition) -> Unit,
    onLeafSelected: (DropdownItem) -> Unit,
    onAnchorBounds: (CascadingItemPosition, IntRect) -> Unit,
    enterFraction: () -> Float,
    enterAlpha: () -> Float,
    popupLayoutPosition: () -> PopupLayoutPosition,
    transformOrigin: () -> TransformOrigin,
    popupStyle: MiuixStyle,
    dropdownStyle: MiuixStyle,
    primaryScale: () -> Float,
    maskAlpha: () -> Float,
    maskColor: Color,
    onCollapseSecondary: () -> Unit,
    surface: (@Composable (Shape) -> Modifier)? = null,
) {
    val isExpanded = expandedItem != null
    val shape = remember { RoundedCornerShape(CascadingPopupCornerRadius) }
    val themePopupStyle = MiuixTheme.styles.listPopup
    val mergedPopupStyle = remember(themePopupStyle, popupStyle) {
        ListPopupDefaults.DefaultStyle then themePopupStyle then popupStyle
    }
    val popupResolver = rememberMiuixStyleResolver(mergedPopupStyle, remember { MutableStyleState(null) })
    val popupSurfaceDecoration = remember(popupResolver) {
        var lastBg = Color.Transparent
        var lastCorner = CascadingPopupCornerRadius
        var lastBorderWidth = 0.dp
        var lastBorderColor = Color.Transparent
        var lastBorderBrush: Brush? = null
        val cornerProvider = {
            popupResolver.resolve(lastCorner) { MiuixStyleProperties.CornerTopStart.value }
                .also { lastCorner = it }
        }
        val bgAndBorder = Modifier
            .dropShadow(shape = shape, shadow = CascadeShadow)
            .drawBehind {
                val bg = popupResolver.resolve(lastBg) { MiuixStyleProperties.Background.value.asColor() }
                    .also { lastBg = it }
                    .takeOrElse { Color.Transparent }
                if (bg != Color.Transparent) {
                    drawRect(bg)
                }
            }
            .squircleBorder(
                width = {
                    popupResolver.resolve(lastBorderWidth) { MiuixStyleProperties.BorderWidth.value }
                        .also { lastBorderWidth = it }
                },
                color = {
                    popupResolver.resolve(lastBorderColor) { MiuixStyleProperties.BorderFill.value.asColor() }
                        .also { lastBorderColor = it }
                },
                cornerRadius = cornerProvider,
                brush = {
                    popupResolver.resolve(lastBorderBrush) { MiuixStyleProperties.BorderFill.value.brushOrNull() }
                        .also { lastBorderBrush = it }
                },
            )
        cornerProvider to bgAndBorder
    }
    Box(
        modifier = Modifier
            .graphicsLayer {
                val s = ENTER_SCALE_FROM + ENTER_SCALE_RANGE * enterFraction()
                scaleX = s
                scaleY = s
                alpha = enterAlpha()
                this.transformOrigin = transformOrigin()
            }
            .graphicsLayer {
                val s = primaryScale()
                scaleX = s
                scaleY = s
                this.transformOrigin = transformOrigin()
            }
            .bindMiuixStyleResolver(popupResolver)
            .popupClipReveal(
                enterFraction,
                popupLayoutPosition,
                if (surface != null) {
                    { CascadingPopupCornerRadius }
                } else {
                    popupSurfaceDecoration.first
                },
                isSquircleEnabled(),
            )
            .then(surface?.invoke(shape) ?: popupSurfaceDecoration.second),
    ) {
        Box {
            ListPopupColumn {
                val lastEntryIdx = entries.lastIndex
                entries.forEachIndexed { entryIndex, entry ->
                    val lastItemIdx = entry.items.lastIndex
                    val isFirstEntry = entryIndex == 0
                    val isLastEntry = entryIndex == lastEntryIdx
                    entry.items.forEachIndexed { itemIndex, item ->
                        val position = CascadingItemPosition(entryIndex, itemIndex)
                        key(entry, item) {
                            CascadingPrimaryRow(
                                item = item,
                                position = position,
                                optionSize = entry.items.size,
                                index = itemIndex,
                                entryEnabled = entry.enabled,
                                isFirst = isFirstEntry && itemIndex == 0,
                                isLast = isLastEntry && itemIndex == lastItemIdx,
                                dropdownStyle = dropdownStyle,
                                onClick = {
                                    val children = item.children?.takeIf { it.isNotEmpty() }
                                    if (children != null) {
                                        if (!deeperChildrenWarned &&
                                            children.any { !it.children.isNullOrEmpty() }
                                        ) {
                                            deeperChildrenWarned = true
                                            println(
                                                "[CascadingListPopup] Cascading depth is limited to 2;" +
                                                    " deeper children are ignored.",
                                            )
                                        }
                                        onExpand(position)
                                    } else {
                                        onLeafSelected(item)
                                    }
                                },
                                onAnchorBounds = onAnchorBounds,
                            )
                        }
                    }
                    if (entryIndex != lastEntryIdx) {
                        key("divider", entry) {
                            HorizontalDivider(
                                modifier = Modifier
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                                style = CascadingDividerStyle,
                            )
                        }
                    }
                }
            }
        }
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = maskAlpha() }
                    .background(maskColor)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onCollapseSecondary() })
                    },
            )
        }
    }
}

@Composable
private fun CascadingPrimaryRow(
    item: DropdownItem,
    position: CascadingItemPosition,
    optionSize: Int,
    index: Int,
    entryEnabled: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    dropdownStyle: MiuixStyle,
    onClick: () -> Unit,
    onAnchorBounds: (CascadingItemPosition, IntRect) -> Unit,
) {
    val rowEnabled = entryEnabled && item.enabled
    val hasSubmenu = !item.children.isNullOrEmpty()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hasSubmenu) {
                    Modifier.onGloballyPositioned { coords ->
                        val pos = coords.positionInWindow()
                        onAnchorBounds(
                            position,
                            IntRect(
                                left = pos.x.toInt(),
                                top = pos.y.toInt(),
                                right = pos.x.toInt() + coords.size.width,
                                bottom = pos.y.toInt() + coords.size.height,
                            ),
                        )
                    }
                } else {
                    Modifier
                },
            ),
        propagateMinConstraints = true,
    ) {
        DropdownImpl(
            item = item,
            optionSize = optionSize,
            isSelected = item.selected,
            index = index,
            enabled = rowEnabled,
            hasSubmenu = hasSubmenu,
            isFirst = isFirst,
            isLast = isLast,
            style = dropdownStyle,
            onSelectedIndexChange = { onClick() },
        )
    }
}

/** Secondary side of a cascading popup. Laid out at union size (primary ∪ secondary) with a
 *  single dynamic clip path that interpolates from the anchor row to the secondary rect. */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
internal fun CascadingSecondaryContent(
    triggerItem: DropdownItem,
    unionSize: IntSize,
    secondaryLocalInUnion: IntRect,
    anchorLocalInUnion: IntRect,
    anchorPaddingTopPx: Int,
    isAnchorPopupFirst: Boolean,
    isAnchorPopupLast: Boolean,
    secondaryContentMaxHeight: Int,
    enterFraction: () -> Float,
    enterAlpha: () -> Float,
    popupLayoutPosition: () -> PopupLayoutPosition,
    transformOrigin: () -> TransformOrigin,
    expandFraction: () -> Float,
    arrowRotation: () -> Float,
    onCollapseSecondary: () -> Unit,
    onLeafSelected: (DropdownItem) -> Unit,
    popupStyle: MiuixStyle,
    dropdownStyle: MiuixStyle,
) {
    val anchorTopLeft = anchorLocalInUnion.topLeft
    val secondaryTopLeft = secondaryLocalInUnion.topLeft
    val secondaryWidth = secondaryLocalInUnion.width
    val themePopupStyle = MiuixTheme.styles.listPopup
    val mergedPopupStyle = remember(themePopupStyle, popupStyle) {
        ListPopupDefaults.DefaultStyle then themePopupStyle then popupStyle
    }
    val popupResolver = rememberMiuixStyleResolver(mergedPopupStyle, remember { MutableStyleState(null) })
    val cornerProvider = remember(popupResolver) {
        var lastCorner = CascadingPopupCornerRadius
        {
            popupResolver.resolve(lastCorner) { MiuixStyleProperties.CornerTopStart.value }
                .also { lastCorner = it }
        }
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                val s = ENTER_SCALE_FROM + ENTER_SCALE_RANGE * enterFraction()
                scaleX = s
                scaleY = s
                alpha = enterAlpha()
                this.transformOrigin = transformOrigin()
            }
            .bindMiuixStyleResolver(popupResolver)
            .popupClipReveal(enterFraction, popupLayoutPosition, cornerProvider, isSquircleEnabled())
            .drawWithCache {
                val innerPath = Path()
                var lastBg = Color.Transparent
                onDrawWithContent {
                    val cornerPx = cornerProvider().toPx()
                    val surfaceColor = popupResolver.resolve(lastBg) {
                        MiuixStyleProperties.Background.value.asColor()
                    }.also { lastBg = it }.takeOrElse { Color.Transparent }
                    val frac = expandFraction()
                    val rAnim = cornerPx * frac
                    // First/last-row anchors share primary's rounded top/bottom — keep those corners
                    // full. Mid-list anchors shrink uniformly into a flat internal row.
                    val rTop = if (isAnchorPopupFirst) cornerPx else rAnim
                    val rBottom = if (isAnchorPopupLast) cornerPx else rAnim
                    val topRadius = CornerRadius(rTop, rTop)
                    val bottomRadius = CornerRadius(rBottom, rBottom)
                    innerPath.rewind()
                    innerPath.addRoundRect(
                        RoundRect(
                            left = lerp(
                                anchorLocalInUnion.left.toFloat(),
                                secondaryLocalInUnion.left.toFloat(),
                                frac,
                            ),
                            top = lerp(
                                anchorLocalInUnion.top.toFloat(),
                                secondaryLocalInUnion.top.toFloat(),
                                frac,
                            ),
                            right = lerp(
                                anchorLocalInUnion.right.toFloat(),
                                secondaryLocalInUnion.right.toFloat(),
                                frac,
                            ),
                            bottom = lerp(
                                anchorLocalInUnion.bottom.toFloat(),
                                secondaryLocalInUnion.bottom.toFloat(),
                                frac,
                            ),
                            topLeftCornerRadius = topRadius,
                            topRightCornerRadius = topRadius,
                            bottomRightCornerRadius = bottomRadius,
                            bottomLeftCornerRadius = bottomRadius,
                        ),
                    )
                    clipPath(innerPath) {
                        drawRect(
                            color = surfaceColor,
                            topLeft = androidx.compose.ui.geometry.Offset.Zero,
                            size = this.size,
                        )
                        this@onDrawWithContent.drawContent()
                    }
                }
            }
            // Occupy full union size so the inner content can slide between anchor and
            // secondary even when the anchor sits outside the secondary bounds.
            .layout { measurable, _ ->
                val placeable = measurable.measure(
                    Constraints.fixed(unionSize.width, unionSize.height),
                )
                layout(unionSize.width, unionSize.height) { placeable.place(0, 0) }
            },
    ) {
        // propagateMinConstraints stretches ListPopupColumn to secondaryWidth; without it the
        // column collapses to its intrinsic min and leaves an unclickable strip.
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val frac = expandFraction()
                    translationX = lerp(
                        anchorTopLeft.x.toFloat(),
                        secondaryTopLeft.x.toFloat(),
                        frac,
                    )
                    translationY = lerp(
                        anchorTopLeft.y.toFloat(),
                        secondaryTopLeft.y.toFloat(),
                        frac,
                    )
                }
                .layout { measurable, _ ->
                    val placeable = measurable.measure(
                        Constraints(
                            minWidth = secondaryWidth,
                            maxWidth = secondaryWidth,
                            minHeight = 0,
                            maxHeight = secondaryContentMaxHeight,
                        ),
                    )
                    // Place within union so the surface's drawWithCache sees a full-area drawContent.
                    layout(unionSize.width, unionSize.height) {
                        placeable.place(0, 0)
                    }
                },
            propagateMinConstraints = true,
        ) {
            CascadingSecondaryColumn(
                triggerItem = triggerItem,
                dropdownStyle = dropdownStyle,
                expandFraction = expandFraction,
                arrowRotation = arrowRotation,
                anchorHeightPx = anchorLocalInUnion.height,
                anchorPaddingTopPx = anchorPaddingTopPx,
                onHeaderClick = onCollapseSecondary,
                onLeafSelected = onLeafSelected,
            )
        }
    }
}

/** Shared header + divider + children body for the secondary popup. Used by both the real
 *  animated layout and the measurement probe so their sizes can't diverge. */
@Composable
internal fun CascadingSecondaryColumn(
    triggerItem: DropdownItem,
    dropdownStyle: MiuixStyle,
    expandFraction: () -> Float,
    arrowRotation: () -> Float,
    anchorHeightPx: Int,
    anchorPaddingTopPx: Int,
    onHeaderClick: () -> Unit,
    onLeafSelected: (DropdownItem) -> Unit,
) {
    val children = triggerItem.children.orEmpty()
    ListPopupColumn {
        MorphHeaderRow(
            triggerItem = triggerItem,
            arrowRotation = arrowRotation,
            expandFraction = expandFraction,
            anchorHeightPx = anchorHeightPx,
            anchorPaddingTopPx = anchorPaddingTopPx,
            dropdownStyle = dropdownStyle,
            onClick = onHeaderClick,
        )
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 4.dp),
            style = CascadingDividerStyle,
        )
        val lastChildIdx = children.lastIndex
        children.forEachIndexed { index, child ->
            key(child) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    propagateMinConstraints = true,
                ) {
                    DropdownImpl(
                        item = child,
                        optionSize = children.size,
                        isSelected = child.selected,
                        index = index,
                        enabled = child.enabled,
                        hasSubmenu = false,
                        // Header owns popup-global "first"; only the trailing child owns "last".
                        isFirst = false,
                        isLast = index == lastChildIdx,
                        style = dropdownStyle,
                        onSelectedIndexChange = { onLeafSelected(child) },
                    )
                }
            }
        }
    }
}
