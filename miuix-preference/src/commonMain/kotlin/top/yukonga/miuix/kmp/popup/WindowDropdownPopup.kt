// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.popup

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.window.WindowListPopup

private val WindowDropdownDialogStyle: MiuixStyle = MiuixStyle {
    contentPadding(horizontal = 0.dp, vertical = 24.dp)
}

private val WindowDropdownDialogButtonStyle: MiuixStyle = MiuixStyle {
    minHeight(50.dp)
}

/**
 * Window-layer dropdown popup for a single [DropdownEntry].
 *
 * Item clicks call [top.yukonga.miuix.kmp.basic.DropdownItem.onClick], and [collapseOnSelection]
 * controls whether the popup is dismissed after a click.
 */
@Composable
fun WindowDropdownPopup(
    entry: DropdownEntry,
    show: Boolean,
    onDismiss: () -> Unit,
    maxHeight: Dp?,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
) {
    val entries = remember(entry) { listOf(entry) }
    WindowDropdownPopup(
        entries = entries,
        show = show,
        onDismiss = onDismiss,
        maxHeight = maxHeight,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        style = style,
        dropdownStyle = dropdownStyle,
    )
}

/**
 * Window-layer dropdown popup for one or more [DropdownEntry] groups.
 *
 * Groups are separated by dividers. Entries without selection state can be used as action menus.
 */
@Composable
fun WindowDropdownPopup(
    entries: List<DropdownEntry>,
    show: Boolean,
    onDismiss: () -> Unit,
    maxHeight: Dp?,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val currentEntries by rememberUpdatedState(entries)
    val currentCollapseOnSelection by rememberUpdatedState(collapseOnSelection)
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    WindowListPopup(
        show = show,
        alignment = PopupPositionProvider.Align.End,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
        maxHeight = maxHeight,
        style = style,
    ) {
        val dismiss = LocalDismissState.current
        val currentDismiss by rememberUpdatedState(dismiss)
        val onItemClicked: (Int, Int) -> Unit = remember {
            { entryIdx, itemIdx ->
                currentHapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                currentEntries.getOrNull(entryIdx)?.let { entry ->
                    entry.items.getOrNull(itemIdx)?.onClick?.invoke()
                }
                if (currentCollapseOnSelection) {
                    currentDismiss?.invoke()
                }
            }
        }
        ListPopupColumn {
            DropdownEntriesPopupContent(
                entries = entries,
                dropdownStyle = dropdownStyle,
                onItemClick = onItemClicked,
            )
        }
    }
}

/**
 * Window-layer dialog for a [DropdownEntry].
 *
 * Item clicks call [top.yukonga.miuix.kmp.basic.DropdownItem.onClick], and [collapseOnSelection]
 * controls whether the dialog is dismissed after a click.
 */
@Composable
fun WindowDropdownDialog(
    entry: DropdownEntry,
    title: String,
    dialogButtonString: String,
    show: Boolean,
    onDismiss: () -> Unit,
    popupModifier: Modifier = Modifier,
    collapseOnSelection: Boolean = true,
    onDismissFinished: (() -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
) {
    val entries = remember(entry) { listOf(entry) }
    WindowDropdownDialog(
        entries = entries,
        title = title,
        dialogButtonString = dialogButtonString,
        show = show,
        onDismiss = onDismiss,
        popupModifier = popupModifier,
        collapseOnSelection = collapseOnSelection,
        onDismissFinished = onDismissFinished,
        style = style,
        dropdownStyle = dropdownStyle,
    )
}

/**
 * Window-layer dialog for one or more [DropdownEntry] groups.
 *
 * Groups are separated by dividers. Item clicks call [top.yukonga.miuix.kmp.basic.DropdownItem.onClick], and [collapseOnSelection]
 * controls whether the dialog is dismissed after a click.
 */
@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun WindowDropdownDialog(
    entries: List<DropdownEntry>,
    title: String,
    dialogButtonString: String,
    show: Boolean,
    onDismiss: () -> Unit,
    popupModifier: Modifier = Modifier,
    collapseOnSelection: Boolean = entries.size <= 1,
    onDismissFinished: (() -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    dropdownStyle: MiuixStyle = MiuixStyle,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val currentEntries by rememberUpdatedState(entries)
    val currentCollapseOnSelection by rememberUpdatedState(collapseOnSelection)
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    val dialogStyle = remember(style) { WindowDropdownDialogStyle then style }
    WindowDialog(
        show = show,
        modifier = popupModifier,
        title = title,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
        style = dialogStyle,
        content = {
            val dismiss = LocalDismissState.current
            val currentDismiss by rememberUpdatedState(dismiss)
            val onItemClicked: (Int, Int) -> Unit = remember {
                { entryIdx, itemIdx ->
                    currentHapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    currentEntries.getOrNull(entryIdx)?.let { entry ->
                        entry.items.getOrNull(itemIdx)?.onClick?.invoke()
                    }
                    if (currentCollapseOnSelection) {
                        currentDismiss?.invoke()
                    }
                }
            }
            Layout(
                content = {
                    val lazyListState = rememberLazyListState()
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.verticalScrollBar(
                            state = lazyListState,
                            isFadeEnabled = false,
                            interactive = false,
                        ),
                    ) {
                        dropdownEntriesDialogItems(
                            entries = entries,
                            dropdownStyle = dropdownStyle,
                            onItemClick = onItemClicked,
                        )
                    }
                    TextButton(
                        modifier = Modifier
                            .padding(start = 24.dp, top = 12.dp, end = 24.dp)
                            .fillMaxWidth(),
                        text = dialogButtonString,
                        style = WindowDropdownDialogButtonStyle,
                        onClick = { dismiss?.invoke() },
                    )
                },
            ) { measurables, constraints ->
                if (measurables.size != 2) {
                    layout(0, 0) { }
                } else {
                    val button = measurables[1].measure(constraints.copy(minHeight = 0))
                    val maxListHeight = (constraints.maxHeight - button.height).coerceAtLeast(0)
                    val lazyList = measurables[0].measure(
                        constraints.copy(
                            minHeight = 0,
                            maxHeight = maxListHeight,
                        ),
                    )
                    layout(constraints.maxWidth, lazyList.height + button.height) {
                        lazyList.place(0, 0)
                        button.place(0, lazyList.height)
                    }
                }
            }
        },
    )
}
