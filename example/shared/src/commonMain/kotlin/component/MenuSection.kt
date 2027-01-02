// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.menu.OverlayDropdownMenu
import top.yukonga.miuix.kmp.menu.OverlayIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowIconDropdownMenu
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

fun LazyListScope.textMenuSection() {
    item(key = "textMenus") {
        var overlaySelection by remember { mutableStateOf("Name") }
        var windowSelection by remember { mutableStateOf("Name") }
        val overlayEntry = remember(overlaySelection) {
            menuSelectionEntry(overlaySelection) { overlaySelection = it }
        }
        val windowEntry = remember(windowSelection) {
            menuSelectionEntry(windowSelection) { windowSelection = it }
        }

        SmallTitle(text = "Text menus")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            OverlayDropdownMenu(
                entry = overlayEntry,
                title = "OverlayDropdownMenu",
                summary = "Selected: $overlaySelection",
            )
            WindowDropdownMenu(
                entry = windowEntry,
                title = "WindowDropdownMenu",
                summary = "Selected: $windowSelection",
            )
        }
    }
}

fun LazyListScope.iconMenuSection() {
    item(key = "iconMenus") {
        var overlaySelection by remember { mutableStateOf("Name") }
        var windowSelection by remember { mutableStateOf("Name") }
        val overlayEntry = remember(overlaySelection) {
            menuSelectionEntry(overlaySelection) { overlaySelection = it }
        }
        val windowEntry = remember(windowSelection) {
            menuSelectionEntry(windowSelection) { windowSelection = it }
        }

        SmallTitle(text = "Icon Menus")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            BasicComponent(
                title = "Overlay Icon Menu",
                summary = "Icon-triggered menu in an overlay",
                endActions = {
                    OverlayIconDropdownMenu(entry = overlayEntry) {
                        MenuMoreIcon(contentDescription = "Open overlay icon menu")
                    }
                },
            )
            BasicComponent(
                title = "Window Icon Menu",
                summary = "Icon-triggered menu in a separate window",
                endActions = {
                    WindowIconDropdownMenu(entry = windowEntry) {
                        MenuMoreIcon(contentDescription = "Open window icon menu")
                    }
                },
            )
        }
    }
}

@Composable
fun CascadingMenuTopBarAction(
    onSelect: (String) -> Unit,
    onShowGlassMenu: () -> Unit,
    selection: String,
    glassAnchor: GlassPopupAnchor,
    useGlassPopup: Boolean,
    useWindowPopup: Boolean,
    dismissAllOnBackOrOutside: Boolean,
) {
    if (useGlassPopup) {
        GlassIconButton(
            onClick = onShowGlassMenu,
            modifier = Modifier.glassPopupAnchor(
                anchor = glassAnchor,
                cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                floating = true,
            ),
        ) {
            Icon(
                imageVector = MiuixIcons.Symbol.More.toImageVector(),
                contentDescription = "Open glass cascading menu",
                modifier = Modifier.size(28.dp).glassPopupAnchorContent(glassAnchor),
            )
        }
        return
    }
    val entry = remember(selection, onSelect) {
        cascadingMenuEntry(selection, onSelect)
    }
    val menuIcon: @Composable () -> Unit = {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
            contentDescription = if (useWindowPopup) "Open window cascading menu" else "Open overlay cascading menu",
            modifier = Modifier.size(24.dp),
        )
    }
    if (useWindowPopup) {
        WindowIconCascadingDropdownMenu(
            entry = entry,
            dismissAllOnBackOrOutside = dismissAllOnBackOrOutside,
            content = menuIcon,
        )
    } else {
        OverlayIconCascadingDropdownMenu(
            entry = entry,
            dismissAllOnBackOrOutside = dismissAllOnBackOrOutside,
            content = menuIcon,
        )
    }
}

@Composable
fun BoxScope.CascadingGlassMenu(
    onSelect: (String) -> Unit,
    onDismissRequest: () -> Unit,
    selection: String,
    anchor: GlassPopupAnchor,
    backdrop: LayerBackdrop?,
    show: Boolean,
    dismissAllOnBackOrOutside: Boolean,
) {
    val entry = remember(selection, onSelect) { cascadingMenuEntry(selection, onSelect) }
    GlassIconDropdownMenu(
        show = show,
        onDismissRequest = onDismissRequest,
        anchor = anchor,
        anchorContent = {
            Icon(MiuixIcons.Symbol.More.toImageVector(), contentDescription = null, modifier = Modifier.size(28.dp))
        },
        entry = entry,
        backdrop = backdrop,
        dismissAllOnBackOrOutside = dismissAllOnBackOrOutside,
    )
}

fun LazyListScope.cascadingMenuTestSection(
    onUseGlassPopupChange: (Boolean) -> Unit,
    onUseWindowPopupChange: (Boolean) -> Unit,
    onDismissAllChange: (Boolean) -> Unit,
    useGlassPopup: Boolean,
    useWindowPopup: Boolean,
    dismissAllOnBackOrOutside: Boolean,
) {
    item(key = "cascadingMenuTest") {
        SmallTitle(text = "Cascading menu test")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            BasicComponent(
                title = "Glass menu",
                summary = "Transform the button into a glass menu",
                endActions = {
                    Switch(checked = useGlassPopup, onCheckedChange = onUseGlassPopupChange)
                },
            )
            if (!useGlassPopup) {
                BasicComponent(
                    title = "Window popup",
                    summary = if (useWindowPopup) "Window" else "Overlay",
                    endActions = {
                        Switch(
                            checked = useWindowPopup,
                            onCheckedChange = onUseWindowPopupChange,
                        )
                    },
                )
            }
            BasicComponent(
                title = "Dismiss entire menu",
                summary = "Close both levels on back or an outside tap",
                endActions = {
                    Switch(
                        checked = dismissAllOnBackOrOutside,
                        onCheckedChange = onDismissAllChange,
                    )
                },
            )
        }
        SmallTitle(text = "Open the top-right menu, then Sort by. Tap outside or go back.")
    }
}

private fun menuSelectionEntry(
    selected: String,
    onSelect: (String) -> Unit,
): DropdownEntry = DropdownEntry(
    items = listOf(
        DropdownItem(
            text = "Name",
            selected = selected == "Name",
            onClick = { onSelect("Name") },
        ),
        DropdownItem(
            text = "Newest",
            selected = selected == "Newest",
            onClick = { onSelect("Newest") },
        ),
        DropdownItem(
            text = "Size (disabled)",
            enabled = false,
        ),
    ),
)

private fun cascadingMenuEntry(
    selected: String,
    onSelect: (String) -> Unit,
): DropdownEntry = DropdownEntry(
    items = listOf(
        DropdownItem(
            text = "Favorites",
            selected = selected == "Favorites",
            onClick = { onSelect("Favorites") },
        ),
        DropdownItem(
            text = "Archive (disabled)",
            enabled = false,
        ),
        DropdownItem(
            text = "Sort by",
            summary = "Open sorting options",
            children = menuSelectionEntry(selected, onSelect).items,
        ),
    ),
)

@Composable
private fun MenuMoreIcon(contentDescription: String) {
    Icon(
        painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
        contentDescription = contentDescription,
        modifier = Modifier.size(24.dp),
        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
    )
}
