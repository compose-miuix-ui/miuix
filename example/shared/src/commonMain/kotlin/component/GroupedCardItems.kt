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
import androidx.compose.foundation.layout.PaddingValues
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

@Composable
fun CardSegment(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surfaceContainer,
    contentColor: Color = MiuixTheme.colorScheme.onSurfaceContainer,
    cornerRadius: Dp = 16.dp,
    topCornerRadius: Dp = if (isFirst) cornerRadius else 0.dp,
    bottomCornerRadius: Dp = if (isLast) cornerRadius else 0.dp,
    outerHorizontalPadding: Dp = 12.dp,
    outerTopPadding: Dp = 0.dp,
    outerBottomPadding: Dp = 0.dp,
    insidePadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlapBottom = !isLast && bottomCornerRadius == 0.dp && color.alpha == 1f
    val seamBleed = if (overlapBottom) {
        Modifier.drawBehind {
            if (size.height == 0f) return@drawBehind
            // Extend opaque bottom edge by 2px so 0.5x downscaled RenderNode rasterization cannot AA-bleed black.
            val bleedTop = (size.height - 2f).coerceAtLeast(0f)
            drawRect(
                color = color,
                topLeft = Offset(0f, bleedTop),
                size = Size(size.width, size.height - bleedTop + 2f),
            )
        }
    } else {
        Modifier
    }
    val background = if (topCornerRadius == 0.dp && bottomCornerRadius == 0.dp) {
        Modifier.background(color)
    } else {
        Modifier.squircleSurface(color, topCornerRadius, topCornerRadius, bottomCornerRadius, bottomCornerRadius)
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(
                    start = outerHorizontalPadding,
                    end = outerHorizontalPadding,
                    top = outerTopPadding,
                    bottom = outerBottomPadding,
                )
                .then(seamBleed)
                .then(background)
                .padding(insidePadding),
            content = content,
        )
    }
}

class CardItem(
    val key: String,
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
        isFirst = true,
        isLast = true,
        modifier = Modifier.semantics { isTraversalGroup = true },
        outerBottomPadding = outerBottomPadding,
    )
}

internal fun LazyListScope.groupedCardItems(
    keyPrefix: String,
    items: List<CardItem>,
    outerTopPadding: Dp = 0.dp,
    outerBottomPadding: Dp = 6.dp,
    outerHorizontalPadding: Dp = 12.dp,
    insidePadding: PaddingValues = PaddingValues(0.dp),
    contentType: Any? = "card_segment",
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
        val isFirst = start == 0
        val isLast = end == items.lastIndex
        val topPadding = if (isFirst) outerTopPadding else 0.dp
        val bottomPadding = if (isLast) outerBottomPadding else 0.dp
        val firstItem = items[start]
        val key = "$keyPrefix:${firstItem.key}"
        if (start == end && firstItem.visible == null) {
            item(key = key, contentType = contentType) {
                CardSegment(
                    isFirst = isFirst,
                    isLast = isLast,
                    modifier = if (animatePlacement) Modifier.animateItem() else Modifier,
                    outerHorizontalPadding = outerHorizontalPadding,
                    outerTopPadding = topPadding,
                    outerBottomPadding = bottomPadding,
                    insidePadding = insidePadding,
                    content = firstItem.content,
                )
            }
        } else {
            val rows = items.subList(start, end + 1)
            item(key = key, contentType = contentType) {
                CardItemSegment(
                    items = rows,
                    isFirst = isFirst,
                    isLast = isLast,
                    outerHorizontalPadding = outerHorizontalPadding,
                    outerTopPadding = topPadding,
                    outerBottomPadding = bottomPadding,
                    insidePadding = insidePadding,
                )
            }
        }
        start = end + 1
    }
}

@Composable
private fun CardItemSegment(
    items: List<CardItem>,
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    outerHorizontalPadding: Dp = 12.dp,
    outerTopPadding: Dp = 0.dp,
    outerBottomPadding: Dp = 0.dp,
    insidePadding: PaddingValues = PaddingValues(0.dp),
) {
    if (items.isEmpty()) return
    val surface: @Composable () -> Unit = {
        CardSegment(
            isFirst = isFirst,
            isLast = isLast,
            modifier = modifier,
            outerHorizontalPadding = outerHorizontalPadding,
            outerTopPadding = outerTopPadding,
            outerBottomPadding = outerBottomPadding,
        ) {
            for (item in items) {
                key(item.key) {
                    CardItemContent(item, insidePadding)
                }
            }
        }
    }
    if (items.all { it.visible != null } && (isFirst || isLast)) {
        CapturedAnimatedVisibility(
            visible = items.any { it.visible == true },
            enter = CardItemEnter,
            exit = CardItemExit,
            content = surface,
        )
    } else {
        surface()
    }
}

@Composable
private fun ColumnScope.CardItemContent(
    item: CardItem,
    insidePadding: PaddingValues,
) {
    val visible = item.visible
    val content: @Composable () -> Unit = {
        if (visible == null && insidePadding == PaddingValues(0.dp)) {
            item.content(this)
        } else {
            Column(Modifier.padding(insidePadding), content = item.content)
        }
    }
    if (visible == null) {
        content()
    } else {
        CapturedAnimatedVisibility(
            visible = visible,
            enter = CardItemEnter,
            exit = CardItemExit,
            content = content,
        )
    }
}
