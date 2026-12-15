// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Header row at the top of a cascading secondary popup. Visually mirrors its primary trigger
 * (chevron at the trailing edge); during expansion its outer height and top/bottom padding
 * interpolate from anchor measurements to intrinsic values. Tapping collapses the secondary.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
internal fun MorphHeaderRow(
    triggerItem: DropdownItem,
    arrowRotation: () -> Float,
    expandFraction: () -> Float,
    anchorHeightPx: Int,
    anchorPaddingTopPx: Int,
    dropdownStyle: MiuixStyle = MiuixStyle,
    onClick: () -> Unit,
) {
    // Use regular (not selected) palette: the back-pointing chevron alone signals the row's
    // role; selected colors would make it look incorrectly active.
    val themeStyle = MiuixTheme.styles.dropdownItem
    val mergedStyle = remember(themeStyle, dropdownStyle) {
        DropdownDefaults.DefaultStyle then themeStyle then dropdownStyle
    }
    val styleState = remember { MutableStyleState(null) }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val summaryResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = DropdownDefaults.SummaryPart,
        styleState = styleState,
    )
    val backgroundModifier = remember(rootResolver) {
        var lastBg = Color.Transparent
        Modifier.drawBehind {
            val bg = rootResolver.resolve(lastBg) { MiuixStyleProperties.Background.value.asColor() }
                .also { lastBg = it }
                .takeOrElse { Color.Transparent }
            if (bg != Color.Transparent) {
                drawRect(bg)
            }
        }
    }
    val currentOnClick by rememberUpdatedState(onClick)

    Layout(
        content = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DropdownDefaults.InsideHorizontalPadding),
            ) {
                Row(
                    modifier = Modifier.widthIn(max = DropdownDefaults.MaxItemTextWidth),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    triggerItem.icon?.let {
                        it(
                            Modifier
                                .sizeIn(
                                    minWidth = DropdownDefaults.IconMinSize,
                                    minHeight = DropdownDefaults.IconMinSize,
                                )
                                .padding(end = DropdownDefaults.IconEndPadding),
                        )
                    }
                    Column {
                        CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
                            ProvideMiuixStyleContent(rootResolver) {
                                Text(
                                    text = triggerItem.text,
                                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        triggerItem.summary?.let {
                            CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary) {
                                ProvideMiuixStyleContent(summaryResolver) {
                                    Text(
                                        text = it,
                                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                                    )
                                }
                            }
                        }
                    }
                }
                CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary) {
                    ProvideMiuixStyleContent(summaryResolver) {
                        Icon(
                            modifier = Modifier
                                .padding(start = DropdownDefaults.CheckIconStartPadding)
                                .size(
                                    width = DropdownDefaults.ChevronSize.width,
                                    height = DropdownDefaults.ChevronSize.height,
                                )
                                .graphicsLayer { rotationZ = arrowRotation() },
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Next),
                            contentDescription = null,
                        )
                    }
                }
            }
        },
        // selectable + background on the outer Layout so the click target spans the full
        // interpolated row height (paddings included), not just the inner Row's content.
        modifier = Modifier
            .fillMaxWidth()
            .bindMiuixStyleResolver(rootResolver)
            .bindMiuixStyleResolver(summaryResolver)
            .then(backgroundModifier)
            .selectable(
                selected = true,
                enabled = true,
                role = Role.Button,
                onClick = { currentOnClick() },
            ),
    ) { measurables, constraints ->
        val intrinsicTop = DropdownDefaults.FirstLastVerticalPadding.roundToPx()
        val intrinsicBottom = DropdownDefaults.MiddleVerticalPadding.roundToPx()
        val frac = expandFraction()
        val padTop = lerp(anchorPaddingTopPx.toFloat(), intrinsicTop.toFloat(), frac).toInt()

        val placeable = measurables.first().measure(constraints.copy(minHeight = 0))
        val intrinsicTotal = placeable.height + intrinsicTop + intrinsicBottom
        val target = if (anchorHeightPx <= 0) {
            intrinsicTotal
        } else {
            lerp(anchorHeightPx.toFloat(), intrinsicTotal.toFloat(), frac)
                .toInt()
                .coerceAtLeast(0)
        }
        val width = placeable.width.coerceAtMost(constraints.maxWidth)

        layout(width, target) {
            placeable.place(0, padTop)
        }
    }
}
