// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import ui.isInDarkTheme

private val BottomSheetDropdownOptions = listOf("Option 1", "Option 2")
private val SheetSmallTitleStyle = MiuixStyle {
    contentPadding(horizontal = 16.dp, vertical = 8.dp)
}

private val DarkBottomSheetCardStyle = MiuixStyle {
    background(colors.secondaryContainer)
}

fun LazyListScope.bottomSheetSection(glassBackdrop: LayerBackdrop?) {
    item(key = "bottomSheet") {
        var showSuperBottomSheet by remember { mutableStateOf(false) }
        var showGlassBottomSheet by remember { mutableStateOf(false) }
        var showGlassHalfBottomSheet by remember { mutableStateOf(false) }
        var showWindowBottomSheet by remember { mutableStateOf(false) }
        var superBottomSheetHoldDown by remember { mutableStateOf(false) }
        var windowBottomSheetHoldDown by remember { mutableStateOf(false) }
        var bottomSheetDropdownSelectedOption by remember { mutableIntStateOf(0) }
        var bottomSheetSuperSwitchState by remember { mutableStateOf(true) }

        SmallTitle(text = "Overlay")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            ArrowPreference(
                title = "BottomSheet",
                summary = "Standard overlay sheet",
                onClick = {
                    showSuperBottomSheet = true
                    superBottomSheetHoldDown = true
                },
                holdDownState = superBottomSheetHoldDown,
            )
            if (glassBackdrop != null) {
                ArrowPreference(
                    title = "GlassBottomSheet",
                    summary = "Sheet with a glass backdrop",
                    onClick = { showGlassBottomSheet = true },
                    holdDownState = showGlassBottomSheet,
                )
                ArrowPreference(
                    title = "Half GlassBottomSheet",
                    summary = "Half-height sheet with a glass backdrop",
                    onClick = { showGlassHalfBottomSheet = true },
                    holdDownState = showGlassHalfBottomSheet,
                )
            }
        }

        SmallTitle(text = "Window")
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            ArrowPreference(
                title = "BottomSheet",
                summary = "Standard sheet in a separate window",
                onClick = {
                    showWindowBottomSheet = true
                    windowBottomSheetHoldDown = true
                },
                holdDownState = windowBottomSheetHoldDown,
            )
        }

        if (glassBackdrop != null) {
            GlassBottomSheetDemo(
                show = showGlassBottomSheet,
                backdrop = glassBackdrop,
                onDismissRequest = { showGlassBottomSheet = false },
            )
            GlassHalfBottomSheetDemo(
                show = showGlassHalfBottomSheet,
                backdrop = glassBackdrop,
                onDismissRequest = { showGlassHalfBottomSheet = false },
            )
        }

        SuperBottomSheetDemo(
            show = showSuperBottomSheet,
            onDismissRequest = {
                showSuperBottomSheet = false
                superBottomSheetHoldDown = false
            },
            dropdownSelectedIndex = bottomSheetDropdownSelectedOption,
            onDropdownSelectedIndexChange = { bottomSheetDropdownSelectedOption = it },
            switchChecked = bottomSheetSuperSwitchState,
            onSwitchCheckedChange = { bottomSheetSuperSwitchState = it },
        )
        WindowBottomSheetDemo(
            show = showWindowBottomSheet,
            onDismissRequest = {
                showWindowBottomSheet = false
                windowBottomSheetHoldDown = false
            },
            dropdownSelectedIndex = bottomSheetDropdownSelectedOption,
            onDropdownSelectedIndexChange = { bottomSheetDropdownSelectedOption = it },
            switchChecked = bottomSheetSuperSwitchState,
            onSwitchCheckedChange = { bottomSheetSuperSwitchState = it },
        )
    }
}

@Composable
private fun SuperBottomSheetDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
    dropdownSelectedIndex: Int,
    onDropdownSelectedIndexChange: (Int) -> Unit,
    switchChecked: Boolean,
    onSwitchCheckedChange: (Boolean) -> Unit,
) {
    var allowDismiss by remember { mutableStateOf(true) }
    var enableNestedScroll by remember { mutableStateOf(true) }

    OverlayBottomSheet(
        title = "BottomSheet",
        show = show,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        dimColor = MiuixTheme.colorScheme.windowDimming.copy(alpha = 0.2f),
        onDismissRequest = onDismissRequest,
        startAction = {
            BottomSheetActionButton(MiuixIcons.Symbol.Close1, "Cancel", onClick = onDismissRequest)
        },
        endAction = {
            BottomSheetActionButton(MiuixIcons.Symbol.Ok, "Confirm", onClick = onDismissRequest)
        },
    ) {
        BottomSheetContent(
            allowDismiss = allowDismiss,
            onAllowDismissChange = { allowDismiss = it },
            enableNestedScroll = enableNestedScroll,
            onEnableNestedScrollChange = { enableNestedScroll = it },
            switchChecked = switchChecked,
            onSwitchCheckedChange = onSwitchCheckedChange,
        ) {
            OverlayDropdownPreference(
                title = "DropdownPref",
                items = BottomSheetDropdownOptions,
                selectedIndex = dropdownSelectedIndex,
                onSelectedIndexChange = onDropdownSelectedIndexChange,
            )
        }
    }
}

@Composable
private fun WindowBottomSheetDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
    dropdownSelectedIndex: Int,
    onDropdownSelectedIndexChange: (Int) -> Unit,
    switchChecked: Boolean,
    onSwitchCheckedChange: (Boolean) -> Unit,
) {
    var allowDismiss by remember { mutableStateOf(true) }
    var enableNestedScroll by remember { mutableStateOf(true) }

    WindowBottomSheet(
        title = "BottomSheet",
        show = show,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        onDismissRequest = onDismissRequest,
        startAction = {
            val dismissState = LocalDismissState.current
            BottomSheetActionButton(MiuixIcons.Symbol.Close1, "Cancel", onClick = { dismissState?.invoke() })
        },
        endAction = {
            val dismissState = LocalDismissState.current
            BottomSheetActionButton(MiuixIcons.Symbol.Ok, "Confirm", onClick = { dismissState?.invoke() })
        },
    ) {
        BottomSheetContent(
            allowDismiss = allowDismiss,
            onAllowDismissChange = { allowDismiss = it },
            enableNestedScroll = enableNestedScroll,
            onEnableNestedScrollChange = { enableNestedScroll = it },
            switchChecked = switchChecked,
            onSwitchCheckedChange = onSwitchCheckedChange,
        ) {
            WindowDropdownPreference(
                title = "DropdownPref",
                items = BottomSheetDropdownOptions,
                selectedIndex = dropdownSelectedIndex,
                onSelectedIndexChange = onDropdownSelectedIndexChange,
            )
        }
    }
}

/**
 * Shared content of both BottomSheet demos. The only part that differs between the Overlay and
 * Window variants is the dropdown preference, supplied through the [dropdown] slot.
 */
@Composable
private fun BottomSheetContent(
    allowDismiss: Boolean,
    onAllowDismissChange: (Boolean) -> Unit,
    enableNestedScroll: Boolean,
    onEnableNestedScrollChange: (Boolean) -> Unit,
    switchChecked: Boolean,
    onSwitchCheckedChange: (Boolean) -> Unit,
    dropdown: @Composable () -> Unit,
) {
    val cardStyle = if (isInDarkTheme() && !MiuixTheme.isDynamicColor) {
        DarkBottomSheetCardStyle
    } else {
        MiuixStyle
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth()
            .scrollEndHaptic(),
    ) {
        item {
            SmallTitle(text = "Settings", style = SheetSmallTitleStyle)
            Card(
                modifier = Modifier.padding(bottom = 12.dp),
                style = cardStyle,
            ) {
                SwitchPreference(
                    title = "Allow Dismiss",
                    summary = "Drag or Back to dismiss",
                    checked = allowDismiss,
                    onCheckedChange = onAllowDismissChange,
                )
                SwitchPreference(
                    title = "Enable Nested Scroll",
                    summary = "Scroll content vs Drag sheet",
                    checked = enableNestedScroll,
                    onCheckedChange = onEnableNestedScrollChange,
                )
            }
        }
        item {
            SmallTitle(text = "Content", style = SheetSmallTitleStyle)
            val textFieldState = rememberTextFieldState()
            TextField(
                state = textFieldState,
                label = "TextField",
                modifier = Modifier.padding(bottom = 12.dp),
            )
            Card(
                modifier = Modifier.padding(bottom = 12.dp),
                style = cardStyle,
            ) {
                dropdown()
                SwitchPreference(
                    title = "SwitchPref",
                    checked = switchChecked,
                    onCheckedChange = onSwitchCheckedChange,
                )
            }
            Spacer(
                Modifier.padding(
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                        WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
                ),
            )
        }
    }
}

@Composable
private fun BottomSheetActionButton(
    symbol: VariableSymbol,
    contentDescription: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
    ) {
        Icon(
            painter = rememberSymbolPainter(symbol),
            contentDescription = contentDescription,
            tint = MiuixTheme.colorScheme.onBackground,
        )
    }
}
