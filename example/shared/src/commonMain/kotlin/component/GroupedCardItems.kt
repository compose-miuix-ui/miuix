// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

private fun Modifier.cardSegmentSeam(color: Color, overlapBottom: Boolean): Modifier {
    if (!overlapBottom || color.alpha != 1f) return this
    return drawBehind {
        if (size.height == 0f) return@drawBehind
        // Extend opaque bottom edge by 2px so 0.5x downscaled RenderNode rasterization cannot AA-bleed black.
        val bleedTop = (size.height - 2f).coerceAtLeast(0f)
        drawRect(
            color = color,
            topLeft = Offset(0f, bleedTop),
            size = Size(size.width, size.height - bleedTop + 2f),
        )
    }
}

@Composable
private fun Modifier.cardSegmentSurface(
    isFirst: Boolean,
    isLast: Boolean,
    color: Color,
    outerTopPadding: Dp = 0.dp,
    outerBottomPadding: Dp = 0.dp,
): Modifier {
    val surface = fillMaxWidth()
        .padding(
            start = 12.dp,
            end = 12.dp,
            top = outerTopPadding,
            bottom = outerBottomPadding,
        )
        .cardSegmentSeam(color, overlapBottom = !isLast)
    if (!isFirst && !isLast) return surface.background(color)
    val topRadius = if (isFirst) 16.dp else 0.dp
    val bottomRadius = if (isLast) 16.dp else 0.dp
    return surface.squircleSurface(color, topRadius, topRadius, bottomRadius, bottomRadius)
}

internal class CardItem(
    val key: String,
    // A null visibility marks a permanent row that can hold a rounded edge.
    val visible: Boolean? = null,
    val content: @Composable ColumnScope.() -> Unit,
)

private val CardItemEnter = fadeIn() + expandVertically()
private val CardItemExit = fadeOut() + shrinkVertically()

@Composable
internal fun GroupedCardItems(
    items: List<CardItem>,
    outerBottomPadding: Dp = 12.dp,
) {
    CardItemSegment(
        items = items,
        modifier = Modifier.semantics { isTraversalGroup = true },
        outerBottomPadding = outerBottomPadding,
    )
}

internal fun LazyListScope.groupedCardItems(
    keyPrefix: String,
    items: List<CardItem>,
    outerTopPadding: Dp = 0.dp,
    outerBottomPadding: Dp = 6.dp,
    animateItems: Boolean = true,
) {
    val firstAnchor = items.indexOfFirst { it.visible == null }
    val lastAnchor = items.indexOfLast { it.visible == null }
    val animatePlacement = animateItems && items.all { it.visible == null }
    var start = 0
    while (start < items.size) {
        // Keep each rounded edge on a surface shared with a persistent row.
        val end = when {
            firstAnchor == lastAnchor -> items.lastIndex
            start == 0 -> firstAnchor
            start == lastAnchor -> items.lastIndex
            else -> start
        }
        val first = start
        item(key = "$keyPrefix:${items[first].key}", contentType = "card_segment") {
            CardItemSegment(
                items = items,
                first = first,
                last = end,
                modifier = if (animatePlacement) Modifier.animateItem() else Modifier,
                outerTopPadding = outerTopPadding,
                outerBottomPadding = outerBottomPadding,
            )
        }
        start = end + 1
    }
}

/** Registers fixed rows lazily. Apply the supplied modifier to each row's root layout. */
internal fun LazyListScope.groupedCardItems(
    count: Int,
    key: (Int) -> Any,
    contentType: Any? = "card_segment",
    outerBottomPadding: Dp = 6.dp,
    color: Color? = null,
    content: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    items(count = count, key = key, contentType = { contentType }) { index ->
        val isLast = index == count - 1
        val modifier = Modifier.cardSegmentSurface(
            isFirst = index == 0,
            isLast = isLast,
            color = color ?: MiuixTheme.colorScheme.surfaceContainer,
            outerBottomPadding = if (isLast) outerBottomPadding else 0.dp,
        )
        content(index, modifier)
    }
}

@Composable
private fun CardItemSegment(
    items: List<CardItem>,
    modifier: Modifier = Modifier,
    first: Int = 0,
    last: Int = items.lastIndex,
    outerTopPadding: Dp = 0.dp,
    outerBottomPadding: Dp = 0.dp,
) {
    if (first > last) return
    val isFirst = first == 0
    val isLast = last == items.lastIndex
    val firstItem = items[first]
    val content: @Composable ColumnScope.() -> Unit = if (first == last && firstItem.visible == null) {
        firstItem.content
    } else {
        {
            for (index in first..last) {
                val item = items[index]
                key(item.key) {
                    val visible = item.visible
                    if (visible == null) {
                        item.content(this)
                    } else {
                        CapturedAnimatedVisibility(
                            visible = visible,
                            enter = CardItemEnter,
                            exit = CardItemExit,
                        ) {
                            Column(content = item.content)
                        }
                    }
                }
            }
        }
    }
    val segment: @Composable () -> Unit = {
        val colors = MiuixTheme.colorScheme
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceContainer) {
            Column(
                modifier = modifier.cardSegmentSurface(
                    isFirst = isFirst,
                    isLast = isLast,
                    color = colors.surfaceContainer,
                    outerTopPadding = if (isFirst) outerTopPadding else 0.dp,
                    outerBottomPadding = if (isLast) outerBottomPadding else 0.dp,
                ),
                content = content,
            )
        }
    }
    val canCollapse = (isFirst || isLast) && (first..last).all { items[it].visible != null }
    if (canCollapse) {
        CapturedAnimatedVisibility(
            visible = (first..last).any { items[it].visible == true },
            enter = CardItemEnter,
            exit = CardItemExit,
            content = segment,
        )
    } else {
        segment()
    }
}
