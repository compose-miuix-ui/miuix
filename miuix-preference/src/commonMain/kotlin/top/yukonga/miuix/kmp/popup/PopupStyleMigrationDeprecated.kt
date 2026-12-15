// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:param-order-check", "DEPRECATION")

package top.yukonga.miuix.kmp.popup

// Temporary one-release compatibility overloads for legacy dropdownColors popup/dialog signatures.
// Remove this file wholesale when dropping the deprecated overloads.

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.DropdownColors
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.toMiuixStyle

private const val DROPDOWN_POPUP_DEPRECATION_MESSAGE =
    "Use the style-based OverlayDropdownPopup / WindowDropdownPopup / OverlayDropdownDialog / WindowDropdownDialog overload instead. " +
        "This compatibility overload will be removed in a future release."

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPopup(
    entry: DropdownEntry,
    show: Boolean,
    onDismiss: () -> Unit,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    OverlayDropdownPopup(
        entry = entry,
        show = show,
        onDismiss = onDismiss,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownPopup(
    entries: List<DropdownEntry>,
    show: Boolean,
    onDismiss: () -> Unit,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    OverlayDropdownPopup(
        entries = entries,
        show = show,
        onDismiss = onDismiss,
        maxHeight = maxHeight,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownDialog(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    show: Boolean,
    onDismiss: () -> Unit,
    dropdownColors: DropdownColors,
    popupModifier: Modifier = Modifier,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    OverlayDropdownDialog(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        show = show,
        onDismiss = onDismiss,
        popupModifier = popupModifier,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun OverlayDropdownDialog(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    show: Boolean,
    onDismiss: () -> Unit,
    dropdownColors: DropdownColors,
    popupModifier: Modifier = Modifier,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    OverlayDropdownDialog(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        show = show,
        onDismiss = onDismiss,
        popupModifier = popupModifier,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPopup(
    entry: DropdownEntry,
    show: Boolean,
    onDismiss: () -> Unit,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    WindowDropdownPopup(
        entry = entry,
        show = show,
        onDismiss = onDismiss,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownPopup(
    entries: List<DropdownEntry>,
    show: Boolean,
    onDismiss: () -> Unit,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    WindowDropdownPopup(
        entries = entries,
        show = show,
        onDismiss = onDismiss,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownDialog(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    show: Boolean,
    onDismiss: () -> Unit,
    dropdownColors: DropdownColors,
    popupModifier: Modifier = Modifier,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    WindowDropdownDialog(
        entry = entry,
        title = title,
        dialogButtonString = dialogButtonString,
        show = show,
        onDismiss = onDismiss,
        popupModifier = popupModifier,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}

@Deprecated(message = DROPDOWN_POPUP_DEPRECATION_MESSAGE, level = DeprecationLevel.WARNING)
@Composable
fun WindowDropdownDialog(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    show: Boolean,
    onDismiss: () -> Unit,
    dropdownColors: DropdownColors,
    popupModifier: Modifier = Modifier,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
) {
    val legacyDropdownStyle = remember(dropdownColors) { dropdownColors.toMiuixStyle() }
    WindowDropdownDialog(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        show = show,
        onDismiss = onDismiss,
        popupModifier = popupModifier,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        dropdownStyle = legacyDropdownStyle,
    )
}
