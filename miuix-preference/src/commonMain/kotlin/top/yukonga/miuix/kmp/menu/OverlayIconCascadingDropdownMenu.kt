// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.iconDropdownMenu
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * An [IconButton] wrapper that opens a cascading popup for one [DropdownEntry], using the popup's
 * default solid fill and shadow.
 */
@Composable
fun OverlayIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    OverlayIconCascadingDropdownMenu(
        entry = entry,
        surface = null,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = style,
        dropdownStyle = dropdownStyle,
        content = content,
    )
}

/**
 * An [IconButton] wrapper that opens an [OverlayCascadingListPopup] for one [DropdownEntry], with a
 * caller-provided panel surface. Pass `glassSurface(...)` from `miuix-glass` to give this popup the
 * glass material.
 */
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
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val entries = remember(entry) { listOf(entry) }
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = style,
        dropdownStyle = dropdownStyle,
        content = content,
    )
}

/**
 * An [IconButton] wrapper that opens a cascading popup for [DropdownEntry] groups, using the
 * popup's default solid fill and shadow.
 */
@Composable
fun OverlayIconCascadingDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    OverlayIconCascadingDropdownMenu(
        entries = entries,
        surface = null,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        style = style,
        dropdownStyle = dropdownStyle,
        content = content,
    )
}

/**
 * An [IconButton] wrapper that opens an [OverlayCascadingListPopup] for one or more
 * [DropdownEntry] groups, with a caller-provided panel surface.
 */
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
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val isDropdownExpanded = remember { mutableStateOf(false) }
    val isHoldDown = remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    val currentOnExpandedChange = rememberUpdatedState(onExpandedChange)
    val setExpanded: (Boolean) -> Unit = remember {
        { expanded ->
            if (isDropdownExpanded.value != expanded) {
                isDropdownExpanded.value = expanded
                currentOnExpandedChange.value?.invoke(expanded)
            }
        }
    }

    val nonEmptyEntries = remember(entries) { entries.filter { it.items.isNotEmpty() } }
    val actualEnabled = enabled && nonEmptyEntries.isNotEmpty()
    val handleClick = remember(actualEnabled) {
        {
            if (actualEnabled) {
                setExpanded(!isDropdownExpanded.value)
                if (isDropdownExpanded.value) {
                    isHoldDown.value = true
                    currentHapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                }
            }
        }
    }
    val onDismissPopup = remember { { setExpanded(false) } }
    val onDismissFinishedPopup = remember { { isHoldDown.value = false } }
    val themeStyle = MiuixTheme.styles.iconDropdownMenu
    val mergedButtonStyle = remember(themeStyle, style) { themeStyle then style }

    Box(modifier = modifier) {
        IconButton(
            onClick = handleClick,
            enabled = actualEnabled,
            holdDownState = isHoldDown.value,
            style = mergedButtonStyle,
            content = content,
        )
        if (nonEmptyEntries.isNotEmpty()) {
            OverlayCascadingListPopup(
                show = isDropdownExpanded.value,
                entries = nonEmptyEntries,
                onDismissRequest = onDismissPopup,
                surface = surface,
                onDismissFinished = onDismissFinishedPopup,
                maxHeight = maxHeight,
                renderInRootScaffold = renderInRootScaffold,
                collapseOnSelection = collapseOnSelection,
                dropdownStyle = dropdownStyle,
            )
        }
    }
}
