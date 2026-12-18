// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleNodeModifier
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollHorizontal

/**
 * A single segment in a [BreadcrumbBar]. Each item carries a [path] segment used to reconstruct the
 * full path, and an optional [text] for display. When [text] is null, [path] is shown.
 *
 * @param path The path segment, used by [joinToPath] to reconstruct the full path.
 * @param text The display text. If null, [path] is used for display.
 */
@Stable
data class BreadcrumbItem(
    val path: String,
    val text: String? = null,
)

/**
 * A horizontal breadcrumb navigation bar with Miuix style. Displays a trail of path segments as
 * capsule-shaped items separated by arrow icons. When the content overflows the available width, it
 * scrolls horizontally instead of collapsing — matching the file-manager convention on mobile
 * devices.
 *
 * Styles are merged from [BreadcrumbBarDefaults.DefaultStyle] -> `MiuixTheme.styles.breadcrumbBar`
 * -> [style]. The root scope styles container padding/surface, [BreadcrumbBarDefaults.ItemPart]
 * styles each segment (with `selected` for the highlighted segment and `disabled`), and
 * [BreadcrumbBarDefaults.SeparatorPart] styles the chevron separator.
 *
 * @param items The list of [BreadcrumbItem]s to display.
 * @param onItemClick Callback invoked with the index of the clicked item.
 * @param modifier The modifier to be applied to the [BreadcrumbBar].
 * @param highlightIndex The index of the highlighted item. Defaults to the last item.
 *   Pass a negative value (e.g. `-1`) to disable highlighting and auto-scroll entirely.
 * @param enabled Whether the items are clickable. When disabled, items use the disabled color
 *   scheme but horizontal scrolling remains active.
 * @param style [MiuixStyle] overrides applied on top of default and theme breadcrumb bar styles.
 * @param itemMaxWidth The maximum width of each segment item. Text beyond this is truncated.
 * @param listState The [LazyListState] to be used for horizontal scrolling. If null, an internal
 *   state is created. Pass an externally hoisted state to preserve scroll position across recompositions.
 * @param interactionSource The [MutableInteractionSource] to be used for the items.
 * @param indication The [Indication] to be used for click interactions.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun BreadcrumbBar(
    items: List<BreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    highlightIndex: Int = items.lastIndex,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    itemMaxWidth: Dp = BreadcrumbBarDefaults.ItemMaxWidth,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val currentOnItemClick by rememberUpdatedState(onItemClick)
    val resolvedListState = listState ?: rememberLazyListState()
    val hasHighlight = highlightIndex in items.indices
    var lastSettledHighlightIndex by remember(resolvedListState) { mutableIntStateOf(-1) }

    LaunchedEffect(highlightIndex, items.size, resolvedListState) {
        if (!hasHighlight) return@LaunchedEffect
        val animate = lastSettledHighlightIndex >= 0 && lastSettledHighlightIndex != highlightIndex
        resolvedListState.centerItem(highlightIndex, animate)
        lastSettledHighlightIndex = highlightIndex
    }

    val hasScrollRange by remember(resolvedListState) {
        computedStateOf {
            resolvedListState.canScrollBackward || resolvedListState.canScrollForward
        }
    }
    val reverseScrolling by remember(resolvedListState) {
        computedStateOf { resolvedListState.layoutInfo.reverseLayout }
    }
    val reverseDirection = ScrollableDefaults.reverseDirection(
        layoutDirection = LocalLayoutDirection.current,
        orientation = Orientation.Horizontal,
        reverseScrolling = reverseScrolling,
    )
    val nestedScrollConnection = remember(resolvedListState, reverseDirection) {
        BreadcrumbBarNestedScrollConnection(resolvedListState, reverseDirection)
    }

    val themeStyle = MiuixTheme.styles.breadcrumbBar
    val mergedStyle = remember(themeStyle, style) {
        BreadcrumbBarDefaults.DefaultStyle then themeStyle then style
    }
    val rootStyleState = remember { MutableStyleState(null) }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, rootStyleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)

    Box(
        modifier = modifier
            .then(rootModifiers.outer)
            .then(rootModifiers.overlay)
            .then(rootModifiers.contentPadding)
            .nestedScroll(nestedScrollConnection)
            .overScrollHorizontal(
                isEnabled = { hasScrollRange },
            ),
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = BreadcrumbBarDefaults.ItemHeight),
            state = resolvedListState,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
            overscrollEffect = null,
            userScrollEnabled = hasScrollRange,
        ) {
            itemsIndexed(items) { index, item ->
                BreadcrumbItemContent(
                    item = item,
                    index = index,
                    itemCount = items.size,
                    highlighted = hasHighlight && index == highlightIndex,
                    enabled = enabled,
                    mergedStyle = mergedStyle,
                    itemMaxWidth = itemMaxWidth,
                    interactionSource = interactionSource,
                    indication = indication,
                    onClick = { currentOnItemClick(index) },
                )
            }
        }
    }
}

private suspend fun LazyListState.centerItem(index: Int, animate: Boolean) {
    if (layoutInfo.visibleItemsInfo.none { it.index == index }) {
        scrollToItem(index)
    }
    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
    val itemCenter = item.offset + item.size / 2f
    val delta = itemCenter - viewportCenter
    if (animate) {
        animateScrollBy(delta)
    } else {
        scrollBy(delta)
    }
}

private class BreadcrumbBarNestedScrollConnection(
    private val listState: LazyListState,
    private val reverseDirection: Boolean,
) : NestedScrollConnection {
    private fun canConsume(delta: Float): Boolean {
        val logicalDelta = if (reverseDirection) -delta else delta
        return when {
            logicalDelta > 0f -> listState.canScrollForward
            logicalDelta < 0f -> listState.canScrollBackward
            else -> false
        }
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset = if (canConsume(available.x)) Offset(available.x, 0f) else Offset.Zero

    override suspend fun onPostFling(
        consumed: Velocity,
        available: Velocity,
    ): Velocity = if (canConsume(available.x)) Velocity(available.x, 0f) else Velocity.Zero
}

@Composable
private fun BreadcrumbItemContent(
    item: BreadcrumbItem,
    index: Int,
    itemCount: Int,
    highlighted: Boolean,
    enabled: Boolean,
    mergedStyle: MiuixStyle,
    itemMaxWidth: Dp,
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    onClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BreadcrumbSegment(
            text = item.text ?: item.path,
            highlighted = highlighted,
            enabled = enabled,
            mergedStyle = mergedStyle,
            itemMaxWidth = itemMaxWidth,
            interactionSource = interactionSource,
            indication = indication,
            onClick = onClick,
        )
        if (index < itemCount - 1) {
            BreadcrumbSeparator(
                enabled = enabled,
                mergedStyle = mergedStyle,
            )
        }
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun BreadcrumbSegment(
    text: String,
    highlighted: Boolean,
    enabled: Boolean,
    mergedStyle: MiuixStyle,
    itemMaxWidth: Dp,
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    onClick: () -> Unit,
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val itemStyleState = rememberUpdatedStyleState(interactionSource) { s ->
        s.isEnabled = enabled
        s.isSelected = highlighted && enabled
    }
    val itemResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = BreadcrumbBarDefaults.ItemPart,
        styleState = itemStyleState,
    )
    val itemModifiers = rememberMiuixStyleModifiers(itemResolver)

    ProvideMiuixStyleContent(itemResolver) {
        Box(
            modifier = Modifier
                .widthIn(max = itemMaxWidth)
                .then(itemModifiers.outer)
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClickLabel = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .then(itemModifiers.overlay)
                .then(itemModifiers.contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = if (highlighted) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun BreadcrumbSeparator(
    enabled: Boolean,
    mergedStyle: MiuixStyle,
) {
    val layoutDirection = LocalLayoutDirection.current
    val flipModifier = if (layoutDirection == LayoutDirection.Rtl) RtlFlipModifier else Modifier
    val sepStyleState = rememberUpdatedStyleState(null) { s ->
        s.isEnabled = enabled
    }
    val sepResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = BreadcrumbBarDefaults.SeparatorPart,
        styleState = sepStyleState,
    )
    val sepModifier = rememberMiuixStyleNodeModifier(sepResolver)

    ProvideMiuixStyleContent(sepResolver) {
        Icon(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .size(width = 10.dp, height = 16.dp)
                .wrapContentSize(unbounded = true)
                .size(width = 12.dp, height = 32.dp)
                .then(flipModifier)
                .then(sepModifier),
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Next),
            contentDescription = null,
        )
    }
}

private val RtlFlipModifier = Modifier.graphicsLayer { scaleX = -1f }

object BreadcrumbBarDefaults {

    /** Sub-part key targeting each segment pill inside [BreadcrumbBar]. */
    val ItemPart = MiuixStylePartKey("BreadcrumbBar.Item")

    /** Sub-part key targeting the chevron separator between segments inside [BreadcrumbBar]. */
    val SeparatorPart = MiuixStylePartKey("BreadcrumbBar.Separator")

    /**
     * The default margin inside the [BreadcrumbBar].
     */
    val InsideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

    /**
     * The height of each capsule-shaped item.
     */
    val ItemHeight = 32.dp

    /**
     * The horizontal padding of each capsule-shaped item. Equals the corner radius so that the left
     * and right ends form complete semicircles.
     */
    val ItemHorizontalPadding = 10.dp

    /**
     * The default maximum width of each capsule-shaped item. Prevents a single segment with a long
     * name from stretching the bar excessively; text beyond this width is truncated with ellipsis.
     */
    val ItemMaxWidth = 160.dp

    /**
     * Built-in default [MiuixStyle] for [BreadcrumbBar].
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        contentPadding(InsideMargin)
        part(ItemPart) {
            height(ItemHeight)
            cornerRadius(50.dp)
            squircleExtension(1f)
            clip(true)
            contentPadding(horizontal = ItemHorizontalPadding)
            background(colors.onBackground.copy(alpha = 0.1f))
            contentColor(colors.onBackground.copy(alpha = 0.55f))
            selected {
                background(
                    if (isDynamicColor) {
                        colors.primaryContainer
                    } else {
                        colors.primary.copy(alpha = 0.2f)
                    },
                )
                contentColor(
                    if (isDynamicColor) {
                        colors.onPrimaryContainer
                    } else {
                        colors.primary
                    },
                )
            }
            disabled {
                background(colors.disabledSecondaryVariant)
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
        part(SeparatorPart) {
            contentColor(colors.onSurfaceVariantActions)
            disabled {
                contentColor(colors.disabledOnSecondaryVariant)
            }
        }
    }

    /**
     * The default [BreadcrumbBarColors] for all breadcrumb bars.
     *
     * The highlighted segment uses the theme's accent container colors in Monet modes.
     */
    @Deprecated(
        message = "Use BreadcrumbBarDefaults.ItemPart / SeparatorPart inside BreadcrumbBar(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun breadcrumbBarColors(
        color: Color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.55f),
        highlightColor: Color = if (MiuixTheme.isDynamicColor) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.primary,
        disabledColor: Color = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
        separatorColor: Color = MiuixTheme.colorScheme.onSurfaceVariantActions,
        backgroundColor: Color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.1f),
        highlightBackgroundColor: Color = if (MiuixTheme.isDynamicColor) {
            MiuixTheme.colorScheme.primaryContainer
        } else {
            MiuixTheme.colorScheme.primary.copy(alpha = 0.2f)
        },
        disabledBackgroundColor: Color = MiuixTheme.colorScheme.disabledSecondaryVariant,
    ): BreadcrumbBarColors = remember(
        color,
        highlightColor,
        disabledColor,
        separatorColor,
        backgroundColor,
        highlightBackgroundColor,
        disabledBackgroundColor,
    ) {
        BreadcrumbBarColors(
            color = color,
            highlightColor = highlightColor,
            disabledColor = disabledColor,
            separatorColor = separatorColor,
            backgroundColor = backgroundColor,
            highlightBackgroundColor = highlightBackgroundColor,
            disabledBackgroundColor = disabledBackgroundColor,
        )
    }
}

@Deprecated(
    message = "Use MiuixStyle with BreadcrumbBarDefaults.ItemPart and SeparatorPart instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class BreadcrumbBarColors(
    val color: Color,
    val highlightColor: Color,
    val disabledColor: Color,
    val separatorColor: Color,
    val backgroundColor: Color,
    val highlightBackgroundColor: Color,
    val disabledBackgroundColor: Color,
)

/**
 * Joins the [path] segments of all [BreadcrumbItem]s in this list into a single path string using
 * the given [separator].
 *
 * @param separator The separator placed between path segments. Defaults to `"/"`.
 * @return The full path string.
 */
fun List<BreadcrumbItem>.joinToPath(separator: String = "/"): String = joinToString(separator = separator) { it.path }
