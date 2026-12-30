// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.internal.InternalNavigationBarApi
import top.yukonga.miuix.kmp.internal.NavigationBarCompactionStartInset
import top.yukonga.miuix.kmp.internal.navigationBarBottomPadding
import top.yukonga.miuix.kmp.internal.navigationBarMinimumBottomPadding
import top.yukonga.miuix.kmp.internal.rememberNavigationBarBottomInset
import top.yukonga.miuix.kmp.internal.squircleDropShadow
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.getRoundedCorner

/**
 * A [NavigationBar] that with 2 to 5 items.
 *
 * @param modifier The modifier to be applied to the [NavigationBar].
 * @param color The color of the [NavigationBar].
 * @param showDivider Whether to show the divider line between the [NavigationBar] and the content.
 * @param defaultWindowInsetsPadding whether to apply default window insets padding to the [NavigationBar].
 *   The bottom gap is the larger of the system bottom inset and a minimum derived from the screen
 *   corner radius (none when the radius is unknown).
 * @param mode The mode for displaying items in the [NavigationBar]. It can show icons, text or both.
 * @param content The content of the [NavigationBar], usually [NavigationBarItem]s.
 */
@Composable
fun NavigationBar(
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    mode: NavigationBarDisplayMode = NavigationBarDisplayMode.IconAndText,
    content: @Composable RowScope.() -> Unit,
) {
    val bottomInset = if (defaultWindowInsetsPadding) rememberNavigationBarBottomInset() else null
    val minimumBottomPadding = if (defaultWindowInsetsPadding) navigationBarMinimumBottomPadding(getRoundedCorner()) else 0.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color),
    ) {
        if (showDivider) {
            HorizontalDivider()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (defaultWindowInsetsPadding) {
                        Modifier.windowInsetsPadding(
                            WindowInsets.displayCutout.union(WindowInsets.navigationBars)
                                .only(WindowInsetsSides.Horizontal),
                        )
                    } else {
                        Modifier
                    },
                )
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            var compaction = 0.dp
            var labelBottomPadding = 0.dp
            if (bottomInset != null) {
                with(LocalDensity.current) {
                    val inset = bottomInset(this)
                    compaction = (inset - NavigationBarCompactionStartInset.roundToPx())
                        .coerceAtLeast(0)
                        .toDp()
                        .coerceAtMost(NavigationBarDefaults.BottomPadding)
                    // Keep the space below the label at least as large as the space above the icon.
                    val bottomGap = maxOf(inset, minimumBottomPadding.roundToPx()).toDp()
                    labelBottomPadding = (NavigationBarDefaults.IconTopPadding - bottomGap).coerceAtLeast(0.dp)
                }
            }
            CompositionLocalProvider(
                LocalNavigationBarDisplayMode provides mode,
                LocalNavigationBarItemCompaction provides compaction,
                LocalNavigationBarLabelBottomPadding provides labelBottomPadding,
            ) {
                content()
            }
        }
        if (bottomInset != null) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) { detectTapGestures { /* Do nothing to consume the click */ } }
                    .then(navigationBarBottomPadding(bottomInset, minimumBottomPadding)),
            )
        }
    }
}

/**
 * A [NavigationBarItem] that is suitable for [NavigationBar].
 *
 * @param selected Whether the item is selected.
 * @param onClick The callback when the item is clicked.
 * @param icon The icon of the item.
 * @param label The label of the item.
 * @param modifier The modifier to be applied to the [NavigationBarItem].
 * @param enabled Whether the item is enabled.
 * @param colors The icon and label colors, with state opacity applied to their alpha.
 * @param badge The optional badge shown on the item's icon, typically a [Badge].
 */
@OptIn(InternalNavigationBarApi::class)
@Composable
fun RowScope.NavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: NavigationBarItemColors = NavigationBarDefaults.navigationBarItemColors(),
    badge: (@Composable () -> Unit)? = null,
) {
    val compaction = LocalNavigationBarItemCompaction.current
    val labelBottomPadding = LocalNavigationBarLabelBottomPadding.current
    val itemHeight = NavigationBarDefaults.ItemHeight - compaction
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val tint = colors.contentColor(selected, isPressed)
    val fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
    val tintFilter = remember(tint) { ColorFilter.tint(tint) }
    val mode = LocalNavigationBarDisplayMode.current

    Column(
        modifier = modifier
            .heightIn(min = itemHeight)
            .weight(1f)
            .selectable(
                selected = selected,
                onClick = onClick,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
            )
            .then(if (badge != null) Modifier.badgeBounds() else Modifier),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = if (mode == NavigationBarDisplayMode.IconAndText || mode == NavigationBarDisplayMode.IconWithSelectedLabel) Arrangement.Top else Arrangement.Center,
    ) {
        when (mode) {
            NavigationBarDisplayMode.IconAndText -> {
                NavigationItemIcon(
                    badge = badge,
                    modifier = Modifier.padding(top = NavigationBarDefaults.IconTopPadding),
                ) { iconModifier ->
                    Image(
                        modifier = iconModifier.size(NavigationBarDefaults.IconSize),
                        imageVector = icon,
                        // Decorative: the adjacent label already names the item; avoids TalkBack double-read.
                        contentDescription = null,
                        colorFilter = tintFilter,
                    )
                }
                Text(
                    text = label,
                    modifier = Modifier.padding(bottom = labelBottomPadding),
                    color = tint,
                    textAlign = TextAlign.Center,
                    fontSize = NavigationBarDefaults.LabelFontSize,
                    fontWeight = fontWeight,
                )
            }

            NavigationBarDisplayMode.IconWithSelectedLabel -> {
                val defaultPadding = (itemHeight - NavigationBarDefaults.IconSize) / 2
                val iconTopPadding by animateDpAsState(
                    targetValue = if (selected) NavigationBarDefaults.IconTopPadding else defaultPadding,
                    animationSpec = tween(durationMillis = 300),
                    label = "iconTopPadding",
                )
                val textAlpha by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = tween(durationMillis = 300),
                    label = "textAlpha",
                )

                NavigationItemIcon(
                    badge = badge,
                    modifier = Modifier.layout { measurable, constraints ->
                        // Reserve the same space whether the icon is centered or the label is visible.
                        val reservedTopPx = NavigationBarDefaults.IconTopPadding.roundToPx()
                        val placeable = measurable.measure(constraints.offset(vertical = -reservedTopPx))
                        layout(placeable.width, placeable.height + reservedTopPx) {
                            placeable.placeRelative(0, iconTopPadding.roundToPx())
                        }
                    },
                ) { iconModifier ->
                    Image(
                        modifier = iconModifier.size(NavigationBarDefaults.IconSize),
                        imageVector = icon,
                        // Decorative: the label (always present in the tree) names the item; avoids double-read.
                        contentDescription = null,
                        colorFilter = tintFilter,
                    )
                }
                Text(
                    modifier = Modifier
                        .padding(bottom = labelBottomPadding)
                        .graphicsLayer { alpha = textAlpha },
                    text = label,
                    color = tint,
                    textAlign = TextAlign.Center,
                    fontSize = NavigationBarDefaults.LabelFontSize,
                    fontWeight = fontWeight,
                )
            }

            else -> {
                NavigationItemIcon(badge = badge, modifier = Modifier) { iconModifier ->
                    Image(
                        modifier = iconModifier.size(NavigationBarDefaults.IconSize),
                        imageVector = icon,
                        contentDescription = label,
                        colorFilter = tintFilter,
                    )
                }
            }
        }
    }
}

/**
 * A floating navigation bar that supports 2 to 5 items.
 *
 * @param modifier A [Modifier] to be applied to the [FloatingNavigationBar] for additional customization.
 * @param color The background color of the [FloatingNavigationBar].
 * @param cornerRadius The corner radius of the [FloatingNavigationBar], used for rounded corners.
 * @param horizontalAlignment The alignment of the [FloatingNavigationBar] within its parent, typically used to center it horizontally.
 * @param horizontalOutSidePadding The horizontal padding to be applied outside the [FloatingNavigationBar].
 * @param shadowElevation The shadow elevation of the [FloatingNavigationBar].
 * @param showDivider Whether to show the divider line around the [FloatingNavigationBar].
 * @param defaultWindowInsetsPadding whether to apply default window insets padding to the [FloatingNavigationBar].
 *   The bottom gap is the larger of the system bottom inset and a minimum derived from the screen
 *   corner radius (21.dp when the radius is unknown).
 * @param content The content of the [FloatingNavigationBar], usually [FloatingNavigationBarItem]s.
 */
@OptIn(InternalNavigationBarApi::class)
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
fun FloatingNavigationBar(
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surfaceContainer,
    cornerRadius: Dp = FloatingToolbarDefaults.CornerRadius,
    horizontalAlignment: Alignment.Horizontal = CenterHorizontally,
    horizontalOutSidePadding: Dp = FloatingNavigationBarDefaults.HorizontalOutSidePadding,
    shadowElevation: Dp = FloatingNavigationBarDefaults.ShadowElevation,
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (defaultWindowInsetsPadding) {
                    Modifier.windowInsetsPadding(
                        WindowInsets.displayCutout.union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Horizontal),
                    )
                } else {
                    Modifier
                },
            )
            .padding(
                start = if (horizontalAlignment == Alignment.Start) horizontalOutSidePadding else 0.dp,
                end = if (horizontalAlignment == Alignment.End) horizontalOutSidePadding else 0.dp,
            ),
    ) {
        Row(
            modifier = Modifier
                .selectableGroup()
                .then(navigationBarBottomPadding(defaultWindowInsetsPadding))
                .defaultMinSize(minHeight = 52.dp)
                .then(
                    if (showDivider) {
                        Modifier
                            .squircleBackground(
                                color = MiuixTheme.colorScheme.dividerLine,
                                cornerRadius = cornerRadius,
                            )
                            .padding(0.75.dp)
                    } else {
                        Modifier
                    },
                )
                .then(
                    if (shadowElevation > 0.dp) {
                        Modifier.squircleDropShadow(
                            cornerRadius = cornerRadius,
                            shadow = FloatingNavigationBarShadow,
                        )
                    } else {
                        Modifier
                    },
                )
                .squircleBackground(color = color, cornerRadius = cornerRadius)
                .then(modifier)
                .padding(horizontal = FloatingNavigationBarDefaults.HorizontalPadding)
                .align(horizontalAlignment)
                .pointerInput(Unit) {
                    detectTapGestures { /* Consume click */ }
                },
            horizontalArrangement = Arrangement.spacedBy(FloatingNavigationBarDefaults.ItemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
    }
}

/**
 * A [FloatingNavigationBarItem] that is suitable for [FloatingNavigationBar].
 *
 * @param selected Whether the item is selected.
 * @param onClick The callback when the item is clicked.
 * @param icon The icon of the item.
 * @param label The label of the item.
 * @param modifier The modifier to be applied to the [FloatingNavigationBarItem].
 * @param enabled Whether the item is enabled.
 * @param colors The icon and label colors, with state opacity applied to their alpha.
 * @param badge The optional badge shown on the item's icon, typically a [Badge].
 */
@OptIn(InternalNavigationBarApi::class)
@Composable
fun FloatingNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: NavigationBarItemColors = NavigationBarDefaults.navigationBarItemColors(),
    badge: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val tint = colors.contentColor(selected, isPressed)
    val tintFilter = remember(tint) { ColorFilter.tint(tint) }

    Column(
        modifier = modifier
            .selectable(
                selected = selected,
                onClick = onClick,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
            )
            .then(if (badge != null) Modifier.badgeBounds() else Modifier),
        horizontalAlignment = CenterHorizontally,
    ) {
        NavigationItemIcon(
            badge = badge,
            modifier = Modifier.padding(
                vertical = FloatingNavigationBarDefaults.IconPadding,
                horizontal = FloatingNavigationBarDefaults.IconPadding,
            ),
        ) { iconModifier ->
            Image(
                modifier = iconModifier.size(FloatingNavigationBarDefaults.IconSize),
                imageVector = icon,
                contentDescription = label,
                colorFilter = tintFilter,
            )
        }
    }
}

/**
 * Hosts the navigation item icon ([content]) in a [BadgedBox] so [badge] (when non-null) anchors to
 * the icon's top-end corner. [modifier] positions the icon (and its badge) within the item and is
 * applied to the anchor, so the badge tracks the icon rather than any positioning padding; [badge]
 * draws nothing when null. The item's ancestor applies [badgeBounds] so a present badge is clamped
 * within the item bounds. Hosting in a [BadgedBox] from a single call site keeps the icon slot from
 * being reused across branches (which would discard its state when the badge appears or disappears).
 */
@Composable
internal fun NavigationItemIcon(
    badge: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    BadgedBox(modifier = modifier, badge = { badge?.invoke() }) { content(Modifier) }
}

/** Contains default values used by [NavigationBar] and [NavigationBarItem]. */
object NavigationBarDefaults {
    /** The baseline item height before adjusting for the bottom inset. */
    val ItemHeight = 56.dp

    /** The default icon size. */
    val IconSize = 26.dp

    /** The default label font size. */
    val LabelFontSize = 12.sp

    /** The default top padding for the icon. */
    val IconTopPadding = 8.dp

    /** The maximum reduction in item height. */
    val BottomPadding = 8.dp

    /** The alpha value for the selected item when pressed. */
    val SelectedPressedAlpha = 0.5f

    /** The alpha value for an unselected item when pressed. */
    val UnselectedPressedAlpha = 0.6f

    /** The alpha value for an unselected item. */
    val UnselectedAlpha = 0.4f

    /**
     * The default colors for [NavigationBarItem] and [FloatingNavigationBarItem].
     * State opacity multiplies each color's alpha, preserving transparent colors.
     *
     * @param unselectedContentColor The base color for unselected content.
     * @param selectedContentColor The base color for selected content.
     */
    @Composable
    fun navigationBarItemColors(
        unselectedContentColor: Color = MiuixTheme.colorScheme.onSurfaceContainer,
        selectedContentColor: Color = MiuixTheme.colorScheme.onSurfaceContainer,
    ): NavigationBarItemColors = remember(unselectedContentColor, selectedContentColor) {
        NavigationBarItemColors(
            unselectedContentColor = unselectedContentColor,
            selectedContentColor = selectedContentColor,
        )
    }
}

/**
 * Base content colors shared by [NavigationBarItem] and [FloatingNavigationBarItem].
 *
 * @param unselectedContentColor The unselected icon and label color before state opacity.
 * @param selectedContentColor The selected icon and label color before state opacity.
 */
@Immutable
data class NavigationBarItemColors(
    private val unselectedContentColor: Color,
    private val selectedContentColor: Color,
) {
    @Stable
    internal fun contentColor(selected: Boolean, isPressed: Boolean): Color = when {
        isPressed -> if (selected) {
            selectedContentColor.copy(alpha = selectedContentColor.alpha * NavigationBarDefaults.SelectedPressedAlpha)
        } else {
            unselectedContentColor.copy(alpha = unselectedContentColor.alpha * NavigationBarDefaults.UnselectedPressedAlpha)
        }

        selected -> selectedContentColor

        else -> unselectedContentColor.copy(alpha = unselectedContentColor.alpha * NavigationBarDefaults.UnselectedAlpha)
    }
}

/** Contains default values used by [FloatingNavigationBar] and [FloatingNavigationBarItem]. */
object FloatingNavigationBarDefaults {
    /** The default horizontal outside padding. */
    val HorizontalOutSidePadding = 36.dp

    /** The default shadow elevation. */
    val ShadowElevation = 1.dp

    /** The default horizontal padding inside the bar. */
    val HorizontalPadding = 12.dp

    /** The default spacing between items. */
    val ItemSpacing = 12.dp

    /** The icon size for items in [FloatingNavigationBar]. */
    val IconSize = 28.dp

    /** The padding around the icon in [FloatingNavigationBar]. */
    val IconPadding = 10.dp

    /** The alpha value for an unselected item. */
    val UnselectedAlpha = 0.4f
}

/**
 * Defines the display mode for items in a NavigationBar.
 *
 * This controls whether to show both icon and text, icon only, or icon with text only when selected.
 */
enum class NavigationBarDisplayMode {
    /** Show both icon and text. */
    IconAndText,

    /** Show icon only. */
    IconOnly,

    /** Show icon always, show text only when selected. */
    IconWithSelectedLabel,
}

/**
 * A composition local to control the display mode for items in a NavigationBar.
 */
val LocalNavigationBarDisplayMode = compositionLocalOf { NavigationBarDisplayMode.IconAndText }

private val LocalNavigationBarItemCompaction = compositionLocalOf { 0.dp }

private val LocalNavigationBarLabelBottomPadding = compositionLocalOf { 0.dp }

/**
 * The data class for [NavigationBar].
 *
 * @param label The label of the item.
 * @param icon The icon of the item.
 */
@Immutable
data class NavigationItem(
    val label: String,
    val icon: ImageVector,
)

private val FloatingNavigationBarShadow = Shadow(
    radius = 10.dp,
    color = Color.Black,
    alpha = 0.2f,
)
