// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.menu

// Temporary one-release compatibility overloads for legacy dropdown menu color/size signatures.
// Remove this file wholesale when dropping the deprecated overloads.

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.DropdownColors
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.toMiuixStyle
import top.yukonga.miuix.kmp.preference.legacyPreferenceRowStyle
import top.yukonga.miuix.kmp.style.MiuixStyle

private const val DROPDOWN_MENU_DEPRECATION =
    "Use the style-based OverlayDropdownMenu / WindowDropdownMenu(style = ..., dropdownStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."
private const val ICON_DROPDOWN_MENU_DEPRECATION =
    "Use the style-based OverlayIconDropdownMenu / WindowIconDropdownMenu / OverlayIconCascadingDropdownMenu / WindowIconCascadingDropdownMenu(style = ..., dropdownStyle = ...) overload instead. " +
        "This compatibility overload will be removed in a future release."

private fun legacyIconButtonStyle(
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
): MiuixStyle = MiuixStyle {
    if (backgroundColor != null) {
        background(if (backgroundColor.isSpecified) backgroundColor else Color.Transparent)
    }
    if (cornerRadius != null) {
        cornerRadius(cornerRadius)
    }
    if (minHeight != null) {
        minHeight(minHeight)
    }
    if (minWidth != null) {
        minWidth(minWidth)
    }
}

// region OverlayDropdownMenu

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlayDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    OverlayDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    OverlayDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}
// endregion

// region WindowDropdownMenu

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowDropdownMenu(
        entry = entry,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors,
    summary: String? = null,
    summaryColor: BasicComponentColors? = null,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(titleColor, summaryColor, insideMargin) {
        legacyPreferenceRowStyle(titleColor = titleColor, summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: BasicComponentColors,
    dropdownColors: DropdownColors? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(summaryColor, insideMargin) {
        legacyPreferenceRowStyle(summaryColor = summaryColor, insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors?.toMiuixStyle() ?: MiuixStyle
    }
    WindowDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dropdownColors: DropdownColors,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues? = null,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        onExpandedChange = onExpandedChange,
    )
}

@Deprecated(message = DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val legacyStyle = remember(insideMargin) {
        legacyPreferenceRowStyle(insideMargin = insideMargin)
    }
    WindowDropdownMenu(
        entries = entries,
        title = title,
        modifier = modifier,
        summary = summary,
        startAction = startAction,
        bottomAction = bottomAction,
        maxHeight = maxHeight,
        enabled = enabled,
        collapseOnSelection = collapseOnSelection,
        style = legacyStyle,
        onExpandedChange = onExpandedChange,
    )
}
// endregion

// region OverlayIconDropdownMenu

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    OverlayIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}
// endregion

// region WindowIconDropdownMenu

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    WindowIconDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}
// endregion

// region OverlayIconCascadingDropdownMenu

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}
// endregion

// region WindowIconCascadingDropdownMenu

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entry = entry,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color? = null,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    val legacyDropdownStyle = remember(dropdownColors) {
        dropdownColors.toMiuixStyle()
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        dropdownStyle = legacyDropdownStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color,
    cornerRadius: Dp? = null,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(backgroundColor, cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(backgroundColor = backgroundColor, cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    cornerRadius: Dp,
    minHeight: Dp? = null,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(cornerRadius, minHeight, minWidth) {
        legacyIconButtonStyle(cornerRadius = cornerRadius, minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minHeight: Dp,
    minWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minHeight, minWidth) {
        legacyIconButtonStyle(minHeight = minHeight, minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}

@Deprecated(message = ICON_DROPDOWN_MENU_DEPRECATION, level = DeprecationLevel.WARNING)
@Composable
fun WindowIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    surface: (@Composable (Shape) -> Modifier)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val legacyStyle = remember(minWidth) {
        legacyIconButtonStyle(minWidth = minWidth)
    }
    WindowIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = legacyStyle,
        content = content,
    )
}
// endregion
