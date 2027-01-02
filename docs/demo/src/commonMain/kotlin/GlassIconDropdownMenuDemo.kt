// Copyright 2027, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.symbol.toImageVector

@Composable
fun GlassIconDropdownMenuDemo() {
    val backdrop = rememberLayerBackdrop()
    val anchor = rememberGlassPopupAnchor()
    var show by remember { mutableStateOf(false) }
    var dismissAll by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf("Name") }
    val entry = remember(selected) {
        DropdownEntry(
            listOf(
                DropdownItem(text = "Favorites"),
                DropdownItem(text = "Archive", enabled = false),
                DropdownItem(
                    text = "Sort by",
                    summary = selected,
                    children = listOf("Name", "Newest").map { label ->
                        DropdownItem(text = label, selected = selected == label, onClick = { selected = label })
                    },
                ),
            ),
        )
    }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(demoBackground()))
        Card(Modifier.align(Alignment.BottomCenter).padding(12.dp)) {
            BasicComponent(
                title = "Dismiss entire menu",
                endActions = { Switch(checked = dismissAll, onCheckedChange = { dismissAll = it }) },
            )
        }
        GlassIconButton(
            onClick = { show = true },
            modifier = Modifier.align(Alignment.TopEnd).padding(24.dp)
                .glassPopupAnchor(anchor, cornerRadius = 24.dp, floating = true),
            backdrop = backdrop,
            size = 48.dp,
        ) {
            Icon(
                MiuixIcons.Symbol.More.toImageVector(),
                contentDescription = "Open cascading menu",
                modifier = Modifier.size(28.dp).glassPopupAnchorContent(anchor),
            )
        }
        GlassIconDropdownMenu(
            show = show,
            onDismissRequest = { show = false },
            anchor = anchor,
            anchorContent = { Icon(MiuixIcons.Symbol.More.toImageVector(), contentDescription = null, modifier = Modifier.size(28.dp)) },
            entry = entry,
            backdrop = backdrop,
            dismissAllOnBackOrOutside = dismissAll,
        )
    }
}
