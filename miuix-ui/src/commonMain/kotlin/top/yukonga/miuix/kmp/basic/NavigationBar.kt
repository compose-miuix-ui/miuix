// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.rememberUpdatedStyleState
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
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.getRoundedCorner

/**
 * A [NavigationBar] that displays 2 to 5 items.
 *
 * Styles are merged from [NavigationBarDefaults.DefaultStyle] -> `MiuixTheme.styles.navigationBar`
 * -> [style].
 *
 * @param modifier The modifier to be applied to the [NavigationBar].
 * @param showDivider Whether to show the divider line between the [NavigationBar] and the content.
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding to the [NavigationBar].
 *   The bottom gap is the larger of the system bottom inset and a minimum derived from the screen
 *   corner radius (none when the radius is unknown).
 * @param mode The mode for displaying items in the [NavigationBar]. It can show icons, text, or both.
 * @param style [MiuixStyle] overrides applied on top of default and theme navigation bar styles.
 * @param content The content of the [NavigationBar], usually [NavigationBarItem]s.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun NavigationBar(
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    mode: NavigationBarDisplayMode = NavigationBarDisplayMode.IconAndText,
    style: MiuixStyle = MiuixStyle,
    content: @Composable RowScope.() -> Unit,
) {
    val bottomInset = if (defaultWindowInsetsPadding) rememberNavigationBarBottomInset() else null
    val minimumBottomPadding = if (defaultWindowInsetsPadding) navigationBarMinimumBottomPadding(getRoundedCorner()) else 0.dp
    val themeStyle = MiuixTheme.styles.navigationBar
    val mergedStyle = remember(themeStyle, style) {
        NavigationBarDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(modifiers.outer)
            .then(modifiers.overlay),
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
                .then(modifiers.contentPadding)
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
 * Styles are merged from [NavigationBarDefaults.ItemDefaultStyle] ->
 * `MiuixTheme.styles.navigationBarItem` -> [style]. State-driven icon and label color updates
 * (`selected`, `pressed`, `disabled`) resolve during the draw phase without recomposing.
 *
 * @param selected Whether the item is selected.
 * @param onClick The callback when the item is clicked.
 * @param icon The icon of the item.
 * @param label The label of the item.
 * @param modifier The modifier to be applied to the [NavigationBarItem].
 * @param enabled Whether the item is enabled.
 * @param style [MiuixStyle] overrides applied on top of default and theme item styles.
 * @param badge The optional badge shown on the item's icon, typically a [Badge].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun RowScope.NavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    badge: (@Composable () -> Unit)? = null,
) {
    val compaction = LocalNavigationBarItemCompaction.current
    val labelBottomPadding = LocalNavigationBarLabelBottomPadding.current
    val itemHeight = NavigationBarDefaults.ItemHeight - compaction
    val interactionSource = remember { MutableInteractionSource() }
    val themeStyle = MiuixTheme.styles.navigationBarItem
    val mergedStyle = remember(themeStyle, style) {
        NavigationBarDefaults.ItemDefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { s ->
        s.isSelected = selected
        s.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

    val fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
    val mode = LocalNavigationBarDisplayMode.current

    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
        ProvideMiuixStyleContent(resolver) {
            Column(
                modifier = modifier
                    .heightIn(min = itemHeight)
                    .weight(1f)
                    .then(modifiers.outer)
                    .selectable(
                        selected = selected,
                        onClick = onClick,
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        indication = null,
                    )
                    .then(modifiers.overlay)
                    .then(modifiers.contentPadding)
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
                            Icon(
                                modifier = iconModifier.size(NavigationBarDefaults.IconSize),
                                imageVector = icon,
                                // Decorative: the adjacent label already names the item; avoids TalkBack double-read.
                                contentDescription = null,
                            )
                        }
                        Text(
                            text = label,
                            modifier = Modifier.padding(bottom = labelBottomPadding),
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
                            Icon(
                                modifier = iconModifier.size(NavigationBarDefaults.IconSize),
                                imageVector = icon,
                                // Decorative: the label (always present in the tree) names the item; avoids double-read.
                                contentDescription = null,
                            )
                        }
                        Text(
                            modifier = Modifier
                                .padding(bottom = labelBottomPadding)
                                .graphicsLayer { alpha = textAlpha },
                            text = label,
                            textAlign = TextAlign.Center,
                            fontSize = NavigationBarDefaults.LabelFontSize,
                            fontWeight = fontWeight,
                        )
                    }

                    else -> {
                        NavigationItemIcon(badge = badge, modifier = Modifier) { iconModifier ->
                            Icon(
                                modifier = iconModifier.size(NavigationBarDefaults.IconSize),
                                imageVector = icon,
                                contentDescription = label,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * A floating navigation bar that supports 2 to 5 items.
 *
 * Styles are merged from [FloatingNavigationBarDefaults.DefaultStyle] (plus the optional divider
 * border when [showDivider] is `true`) -> `MiuixTheme.styles.floatingNavigationBar` -> [style].
 *
 * @param modifier A [Modifier] to be applied to the [FloatingNavigationBar] for additional customization.
 * @param horizontalAlignment The alignment of the [FloatingNavigationBar] within its parent, typically used to center it horizontally.
 * @param horizontalOutSidePadding The horizontal padding to be applied outside the [FloatingNavigationBar].
 * @param showDivider Whether to show the divider border around the [FloatingNavigationBar].
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding to the [FloatingNavigationBar].
 *   The bottom gap is the larger of the system bottom inset and a minimum derived from the screen
 *   corner radius (21.dp when the radius is unknown).
 * @param style [MiuixStyle] overrides applied on top of default and theme floating navigation bar styles.
 * @param content The content of the [FloatingNavigationBar], usually [FloatingNavigationBarItem]s.
 */
@OptIn(InternalNavigationBarApi::class, ExperimentalFoundationStyleApi::class)
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
fun FloatingNavigationBar(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = CenterHorizontally,
    horizontalOutSidePadding: Dp = FloatingNavigationBarDefaults.HorizontalOutSidePadding,
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.floatingNavigationBar
    val mergedStyle = remember(showDivider, themeStyle, style) {
        val base = if (showDivider) {
            FloatingNavigationBarDefaults.DefaultStyle then FloatingNavigationBarDividerStyle
        } else {
            FloatingNavigationBarDefaults.DefaultStyle
        }
        base then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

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
                .then(modifiers.outer)
                .then(modifier)
                .then(modifiers.overlay)
                .then(modifiers.contentPadding)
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
 * Styles are merged from [NavigationBarDefaults.ItemDefaultStyle] ->
 * `MiuixTheme.styles.navigationBarItem` -> [style].
 *
 * @param selected Whether the item is selected.
 * @param onClick The callback when the item is clicked.
 * @param icon The icon of the item.
 * @param label The label of the item.
 * @param modifier The modifier to be applied to the [FloatingNavigationBarItem].
 * @param enabled Whether the item is enabled.
 * @param style [MiuixStyle] overrides applied on top of default and theme item styles.
 * @param badge The optional badge shown on the item's icon, typically a [Badge].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun FloatingNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: MiuixStyle = MiuixStyle,
    badge: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val themeStyle = MiuixTheme.styles.navigationBarItem
    val mergedStyle = remember(themeStyle, style) {
        NavigationBarDefaults.ItemDefaultStyle then themeStyle then style
    }
    val styleState = rememberUpdatedStyleState(interactionSource) { s ->
        s.isSelected = selected
        s.isEnabled = enabled
    }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
        ProvideMiuixStyleContent(resolver) {
            Column(
                modifier = modifier
                    .then(modifiers.outer)
                    .selectable(
                        selected = selected,
                        onClick = onClick,
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        indication = null,
                    )
                    .then(modifiers.overlay)
                    .then(modifiers.contentPadding)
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
                    Icon(
                        modifier = iconModifier.size(FloatingNavigationBarDefaults.IconSize),
                        imageVector = icon,
                        contentDescription = label,
                    )
                }
            }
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

    /** Built-in default [MiuixStyle] for [NavigationBar]. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surface)
    }

    /** Built-in default [MiuixStyle] for [NavigationBarItem] and [FloatingNavigationBarItem]. */
    val ItemDefaultStyle: MiuixStyle = MiuixStyle {
        contentColor(colors.onSurfaceContainer.copy(alpha = UnselectedAlpha))
        pressed {
            contentColor(colors.onSurfaceContainer.copy(alpha = UnselectedPressedAlpha))
        }
        selected {
            contentColor(colors.onSurfaceContainer)
            pressed {
                contentColor(colors.onSurfaceContainer.copy(alpha = SelectedPressedAlpha))
            }
        }
    }

    /**
     * The default colors for [NavigationBarItem] and [FloatingNavigationBarItem].
     * State opacity multiplies each color's alpha, preserving transparent colors.
     *
     * @param unselectedContentColor The base color for unselected content.
     * @param selectedContentColor The base color for selected content.
     */
    @Deprecated(
        message = "Use MiuixStyle with NavigationBarItem(style = ...) / FloatingNavigationBarItem(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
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
@Deprecated(
    message = "Use MiuixStyle with NavigationBarItem / FloatingNavigationBarItem instead.",
    level = DeprecationLevel.WARNING,
)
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

    /** The default minimum height of the floating bar. */
    val MinHeight = 52.dp

    /** Built-in default [MiuixStyle] for [FloatingNavigationBar]. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surfaceContainer)
        cornerRadius(FloatingToolbarDefaults.CornerRadius)
        clip(true)
        minHeight(MinHeight)
        contentPadding(horizontal = HorizontalPadding)
        dropShadow(FloatingNavigationBarShadow)
    }
}

private val FloatingNavigationBarDividerStyle: MiuixStyle = MiuixStyle {
    border(0.75.dp, colors.dividerLine)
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
