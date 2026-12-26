// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.style.MiuixStyle

/**
 * Renders [DropdownEntry] groups as glass dropdown rows, separated by dividers between groups.
 */
@Composable
internal fun GlassDropdownEntriesContent(
    entries: List<DropdownEntry>,
    onItemClick: (entryIndex: Int, itemIndex: Int) -> Unit,
) {
    entries.forEachIndexed { entryIndex, entry ->
        entry.items.forEachIndexed { itemIndex, item ->
            key(entryIndex, itemIndex) {
                GlassPopupItem(
                    item = item,
                    onClick = { onItemClick(entryIndex, itemIndex) },
                    enabled = entry.enabled && item.enabled,
                )
            }
        }
        if (entryIndex < entries.lastIndex) {
            GlassMenuDivider()
        }
    }
}

/**
 * Returns the click handler used by dropdown popups: confirms with haptics, invokes the item's
 * click callback, then dismisses when [collapseOnSelection] is true.
 */
@Composable
internal fun rememberGlassDropdownItemClickHandler(
    entries: List<DropdownEntry>,
    collapseOnSelection: Boolean,
    onDismissRequest: () -> Unit,
): (entryIndex: Int, itemIndex: Int) -> Unit {
    val currentEntries by rememberUpdatedState(entries)
    val currentCollapseOnSelection by rememberUpdatedState(collapseOnSelection)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val hapticFeedback = LocalHapticFeedback.current
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    return remember {
        { entryIndex, itemIndex ->
            currentHapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
            currentEntries.getOrNull(entryIndex)?.items?.getOrNull(itemIndex)?.onClick?.invoke()
            if (currentCollapseOnSelection) {
                currentOnDismissRequest()
            }
        }
    }
}

@Composable
internal fun GlassMenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(
            horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
            vertical = GlassPopupDefaults.DividerPaddingVertical,
        ),
        style = GlassMenuDividerStyle,
    )
}

private val GlassMenuDividerStyle = MiuixStyle {
    height(GlassPopupDefaults.DividerThickness)
}
