// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Indication
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollHorizontal

/**
 * A [TabRow] with Miuix style.
 *
 * @param tabs The text to be displayed in the [TabRow].
 * @param selectedTabIndex The selected tab index of the [TabRow].
 * @param onTabSelected The callback when a tab is selected.
 * @param modifier The modifier to be applied to the [TabRow].
 * @param colors The colors of the [TabRow].
 * @param minWidth The minimum width of the tab in [TabRow].
 * @param maxWidth The maximum width of the tab in [TabRow].
 * @param height The height of the [TabRow].
 * @param cornerRadius The round corner radius of the tab in [TabRow].
 * @param itemSpacing The spacing between tabs in [TabRow].
 * @param contentAlignment The content alignment of the tab in [TabRow].
 * @param listState The [LazyListState] to be used for the [TabRow].
 * @param interactionSource The [MutableInteractionSource] to be used for the [TabRow].
 * @param indication The [Indication] to be used for the [TabRow].
 */
@Composable
fun TabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: TabRowColors = TabRowDefaults.tabRowColors(),
    minWidth: Dp = TabRowDefaults.TabRowMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowMaxWidth,
    height: Dp = TabRowDefaults.TabRowHeight,
    cornerRadius: Dp = TabRowDefaults.TabRowCornerRadius,
    itemSpacing: Dp = 9.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)
    val config = rememberTabRowConfig(
        tabs = tabs,
        minWidth = minWidth,
        maxWidth = maxWidth,
        cornerRadius = cornerRadius,
        spacing = itemSpacing,
        listState = listState,
    )
    LaunchedEffect(config, selectedTabIndex) { config.scrollToSelected(selectedTabIndex) }

    val scrollOffset by remember(config) { computedStateOf { config.scrollOffset() } }
    val hasScrollRange by remember(config.listState) {
        computedStateOf { config.listState.canScrollBackward || config.listState.canScrollForward }
    }
    val reverseScrolling by remember(config.listState) {
        computedStateOf { config.listState.layoutInfo.reverseLayout }
    }
    val reverseDirection = ScrollableDefaults.reverseDirection(
        layoutDirection = LocalLayoutDirection.current,
        orientation = Orientation.Horizontal,
        reverseScrolling = reverseScrolling,
    )
    val nestedScrollConnection = remember(config.listState, reverseDirection) {
        TabRowNestedScrollConnection(config.listState, reverseDirection)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .height(height)
            .background(color = colors.backgroundColor(false))
            .then(config.availableWidthModifier)
            .nestedScroll(nestedScrollConnection)
            .overScrollHorizontal(
                isEnabled = { config.listState.canScrollBackward || config.listState.canScrollForward },
            ),
    ) {
        Box(
            Modifier
                .offset { IntOffset((config.tabPosition(selectedTabIndex.toFloat()) - scrollOffset).fastRoundToInt(), 0) }
                .then(config.tabWidthModifier)
                .fillMaxHeight()
                .squircleBackground(color = colors.backgroundColor(true), cornerRadius = config.cornerRadius),
        )
        LazyRow(
            state = config.listState,
            modifier = Modifier
                .fillMaxSize()
                // Announce "tab X of Y": this explicit count overrides LazyRow's auto-derived
                // collectionInfo (the leftmost semantics in the chain wins the property).
                .semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = tabs.size) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            overscrollEffect = null,
            userScrollEnabled = hasScrollRange,
        ) {
            itemsIndexed(tabs) { index, tabText ->
                TabItem(
                    text = tabText,
                    index = index,
                    isSelected = selectedTabIndex == index,
                    onClick = { currentOnTabSelected.invoke(index) },
                    cornerRadius = config.cornerRadius,
                    tabWidthModifier = config.tabWidthModifier,
                    color = colors.contentColor(selectedTabIndex == index),
                    contentAlignment = contentAlignment,
                    interactionSource = interactionSource,
                    indication = indication,
                )
            }
        }
    }
}

/**
 * A [TabRowWithContour] with Miuix style.
 *
 * @param tabs The text to be displayed in the [TabRow].
 * @param selectedTabIndex The selected tab index of the [TabRow].
 * @param onTabSelected The callback when a tab is selected.
 * @param modifier The modifier to be applied to the [TabRow].
 * @param colors The colors of the [TabRow].
 * @param minWidth The minimum width of the tab in [TabRow].
 * @param maxWidth The maximum width of the tab in [TabRow].
 * @param height The height of the [TabRow].
 * @param cornerRadius The round corner radius of the tab in [TabRow].
 * @param itemSpacing The spacing between tabs in [TabRow].
 * @param contentAlignment The content alignment of the tab in [TabRow].
 * @param listState The [LazyListState] to be used for the [TabRow].
 * @param interactionSource The [MutableInteractionSource] to be used for the [TabRow].
 * @param indication The [Indication] to be used for the [TabRow].
 */
@Composable
fun TabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: TabRowColors = TabRowDefaults.tabRowColors(),
    minWidth: Dp = TabRowDefaults.TabRowWithContourMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowWithContourMaxWidth,
    height: Dp = TabRowDefaults.TabRowWithContourHeight,
    cornerRadius: Dp = TabRowDefaults.TabRowWithContourCornerRadius,
    itemSpacing: Dp = 5.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)
    val contourPadding = 5.dp
    val outerCornerRadius = cornerRadius + contourPadding
    val config = rememberTabRowConfig(
        tabs = tabs,
        minWidth = minWidth,
        maxWidth = maxWidth,
        cornerRadius = cornerRadius,
        spacing = itemSpacing,
        listState = listState,
    )
    // The indicator moves in tab positions rather than pixels.
    val indicatorPosition = remember { Animatable(selectedTabIndex.toFloat()) }
    LaunchedEffect(config, selectedTabIndex) {
        val target = selectedTabIndex.toFloat()
        if (config.lastSettledSelectedTabIndex < 0 || config.lastSettledSelectedTabIndex == selectedTabIndex) {
            indicatorPosition.snapTo(target)
        } else {
            indicatorPosition.animateTo(target, tween(200, easing = LinearEasing))
        }
    }
    LaunchedEffect(config, selectedTabIndex) { config.scrollToSelected(selectedTabIndex) }

    val scrollOffset by remember(config) { computedStateOf { config.scrollOffset() } }
    val hasScrollRange by remember(config.listState) {
        computedStateOf { config.listState.canScrollBackward || config.listState.canScrollForward }
    }
    val reverseScrolling by remember(config.listState) {
        computedStateOf { config.listState.layoutInfo.reverseLayout }
    }
    val reverseDirection = ScrollableDefaults.reverseDirection(
        layoutDirection = LocalLayoutDirection.current,
        orientation = Orientation.Horizontal,
        reverseScrolling = reverseScrolling,
    )
    val nestedScrollConnection = remember(config.listState, reverseDirection) {
        TabRowNestedScrollConnection(config.listState, reverseDirection)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .height(height)
            .squircleBackground(color = colors.backgroundColor(false), cornerRadius = outerCornerRadius)
            .padding(contourPadding)
            .squircleClip(config.cornerRadius)
            .then(config.availableWidthModifier)
            .nestedScroll(nestedScrollConnection)
            .overScrollHorizontal(
                isEnabled = { config.listState.canScrollBackward || config.listState.canScrollForward },
            ),
    ) {
        Box(
            Modifier
                .offset { IntOffset((config.tabPosition(indicatorPosition.value) - scrollOffset).fastRoundToInt(), 0) }
                .then(config.tabWidthModifier)
                .fillMaxHeight()
                .squircleBackground(color = colors.backgroundColor(true), cornerRadius = config.cornerRadius),
        )
        LazyRow(
            state = config.listState,
            modifier = Modifier
                .fillMaxSize()
                // Announce "tab X of Y": this explicit count overrides LazyRow's auto-derived
                // collectionInfo (the leftmost semantics in the chain wins the property).
                .semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = tabs.size) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            overscrollEffect = null,
            userScrollEnabled = hasScrollRange,
        ) {
            itemsIndexed(tabs) { index, tabText ->
                TabItemWithContour(
                    text = tabText,
                    index = index,
                    isSelected = selectedTabIndex == index,
                    onClick = { currentOnTabSelected.invoke(index) },
                    cornerRadius = config.cornerRadius,
                    tabWidthModifier = config.tabWidthModifier,
                    color = colors.contentColor(selectedTabIndex == index),
                    contentAlignment = contentAlignment,
                    interactionSource = interactionSource,
                    indication = indication,
                )
            }
        }
    }
}

private class TabRowNestedScrollConnection(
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
private fun TabItem(
    text: String,
    index: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    cornerRadius: Dp,
    tabWidthModifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    contentAlignment: Alignment = Alignment.Center,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val outlineColor = MiuixTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .then(tabWidthModifier)
            .then(
                if (!isSelected) {
                    Modifier.squircleBorder(
                        width = 1.dp,
                        color = outlineColor,
                        cornerRadius = cornerRadius,
                    )
                } else {
                    Modifier
                },
            )
            // Clip only when an indication is supplied, to skip squircleClip's offscreen layer by default.
            .then(if (indication != null) Modifier.squircleClip(cornerRadius) else Modifier)
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = indication,
            )
            .semantics {
                collectionItemInfo = CollectionItemInfo(
                    rowIndex = 0,
                    rowSpan = 1,
                    columnIndex = index,
                    columnSpan = 1,
                )
            }
            .padding(horizontal = 12.dp),
        contentAlignment = contentAlignment,
    ) {
        Text(
            text = text,
            color = color,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TabItemWithContour(
    text: String,
    index: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    cornerRadius: Dp,
    tabWidthModifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    contentAlignment: Alignment = Alignment.Center,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .then(tabWidthModifier)
            // Clip only when an indication is supplied, to skip squircleClip's offscreen layer by default.
            .then(if (indication != null) Modifier.squircleClip(cornerRadius) else Modifier)
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = indication,
            )
            .semantics {
                collectionItemInfo = CollectionItemInfo(
                    rowIndex = 0,
                    rowSpan = 1,
                    columnIndex = index,
                    columnSpan = 1,
                )
            },
        contentAlignment = contentAlignment,
    ) {
        Text(
            text = text,
            color = color,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Shared state of the TabRow implementations; the tab width is resolved during layout. */
@Stable
private class TabRowConfig(
    val cornerRadius: Dp,
    val listState: LazyListState,
    private val tabCount: Int,
    private val minWidthPx: Float,
    private val maxWidthPx: Float,
    private val spacingPx: Float,
) {
    /** The LazyRow's width, written during layout. */
    private var availableWidth by mutableIntStateOf(0)

    var lastSettledSelectedTabIndex = -1
        private set

    private var animatingScroll = false

    /** Records the width and re-centers the settled tab; a new selection is left to [scrollToSelected]. */
    val availableWidthModifier: Modifier = Modifier.layout { measurable, constraints ->
        val width = constraints.maxWidth
        // Don't observe our own write.
        Snapshot.withoutReadObservation {
            if (width != availableWidth) {
                availableWidth = width
                if (!animatingScroll && lastSettledSelectedTabIndex >= 0) {
                    listState.requestScrollToItem(lastSettledSelectedTabIndex, centerOffset())
                }
            }
        }
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    val tabWidthModifier: Modifier = Modifier.layout { measurable, constraints ->
        val width = tabWidth().coerceAtLeast(0)
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    fun tabWidth(): Int = calculateTabWidth(tabCount, minWidthPx, maxWidthPx, spacingPx, availableWidth.toFloat()).fastRoundToInt()

    /** [position] may be fractional. */
    fun tabPosition(position: Float): Float = position * (tabWidth() + spacingPx)

    fun scrollOffset(): Float = tabPosition(listState.firstVisibleItemIndex.toFloat()) + listState.firstVisibleItemScrollOffset

    private fun centerOffset(): Int = -((availableWidth - tabWidth()) / 2)

    suspend fun scrollToSelected(index: Int) {
        if (availableWidth == 0) {
            // Not measured yet: the first layout centers the selected tab.
            lastSettledSelectedTabIndex = index
            return
        }
        if (lastSettledSelectedTabIndex < 0 || lastSettledSelectedTabIndex == index) {
            listState.scrollToItem(index, centerOffset())
        } else {
            animatingScroll = true
            try {
                listState.animateScrollToItem(index, centerOffset())
            } finally {
                animatingScroll = false
            }
            // The width may have changed during the animation.
            listState.scrollToItem(index, centerOffset())
        }
        lastSettledSelectedTabIndex = index
    }
}

/**
 * Prepare common TabRow configuration.
 */
@Composable
private fun rememberTabRowConfig(
    tabs: List<String>,
    minWidth: Dp,
    maxWidth: Dp,
    cornerRadius: Dp,
    spacing: Dp,
    listState: LazyListState? = null,
): TabRowConfig {
    val resolvedListState = listState ?: rememberLazyListState()
    val density = LocalDensity.current
    return remember(resolvedListState, cornerRadius, tabs.size, minWidth, maxWidth, spacing, density) {
        with(density) {
            TabRowConfig(
                cornerRadius = cornerRadius,
                listState = resolvedListState,
                tabCount = tabs.size,
                minWidthPx = minWidth.toPx(),
                maxWidthPx = maxWidth.toPx(),
                spacingPx = spacing.toPx(),
            )
        }
    }
}

private fun calculateTabWidth(
    tabCount: Int,
    minWidth: Float,
    maxWidth: Float,
    spacing: Float,
    availableWidth: Float,
): Float {
    if (tabCount == 0) return minWidth

    val totalSpacing = if (tabCount > 1) (tabCount - 1) * spacing else 0f
    val contentWidth = availableWidth - totalSpacing

    return if (contentWidth <= 0f) {
        minWidth
    } else {
        val idealWidth = contentWidth / tabCount
        when {
            idealWidth < minWidth -> minWidth

            idealWidth > maxWidth -> {
                val totalMaxWidth = maxWidth * tabCount + totalSpacing
                if (totalMaxWidth < availableWidth) {
                    idealWidth
                } else {
                    maxWidth
                }
            }

            else -> idealWidth
        }
    }
}

object TabRowDefaults {

    /**
     * The default height of the [TabRow].
     */
    val TabRowHeight = 42.dp

    /**
     * The default height of the [TabRowWithContour].
     */
    val TabRowWithContourHeight = 45.dp

    /**
     * The default corner radius of the [TabRow].
     */
    val TabRowCornerRadius = 12.dp

    /**
     * The default corner radius of the [TabRowWithContour].
     */
    val TabRowWithContourCornerRadius = 8.dp

    /**
     * The default minimum width of the [TabRow].
     */
    val TabRowMinWidth = 76.dp

    /**
     * The default minimum width of the [TabRowWithContour].
     */
    val TabRowWithContourMinWidth = 62.dp

    /**
     * The default maximum width of the tab in [TabRow].
     */
    val TabRowMaxWidth = 98.dp

    /**
     * The default minimum width of the tab in [TabRowWithContour].
     */
    val TabRowWithContourMaxWidth = 84.dp

    /**
     * The default colors for the [TabRow] and [TabRowWithContour].
     */
    @Composable
    fun tabRowColors(
        backgroundColor: Color = MiuixTheme.colorScheme.surface,
        contentColor: Color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        selectedBackgroundColor: Color = MiuixTheme.colorScheme.surfaceContainer,
        selectedContentColor: Color = MiuixTheme.colorScheme.onBackground,
    ): TabRowColors = remember(backgroundColor, contentColor, selectedBackgroundColor, selectedContentColor) {
        TabRowColors(
            backgroundColor = backgroundColor,
            contentColor = contentColor,
            selectedBackgroundColor = selectedBackgroundColor,
            selectedContentColor = selectedContentColor,
        )
    }
}

@Immutable
data class TabRowColors(
    private val backgroundColor: Color,
    private val contentColor: Color,
    private val selectedBackgroundColor: Color,
    private val selectedContentColor: Color,
) {
    @Stable
    internal fun backgroundColor(selected: Boolean): Color = if (selected) selectedBackgroundColor else backgroundColor

    @Stable
    internal fun contentColor(selected: Boolean): Color = if (selected) selectedContentColor else contentColor
}
