// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference

@Composable
fun GlassDropdownPreferenceDemo() {
    val backdrop = rememberLayerBackdrop()
    val languages = remember { listOf("English", "French", "Japanese") }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var customSelectedIndex by remember { mutableIntStateOf(0) }
    var firstGroupSelectedIndex by remember { mutableIntStateOf(0) }
    var secondGroupSelectedIndex by remember { mutableIntStateOf(0) }
    var selectedItems by remember { mutableStateOf(setOf("A1", "B2")) }

    val customEntry = DropdownEntry(
        items = listOf(
            DropdownItem(
                text = "Custom Option 1",
                selected = customSelectedIndex == 0,
                onClick = { customSelectedIndex = 0 },
            ),
            DropdownItem(text = "Custom Option 2", enabled = false),
            DropdownItem(
                text = "Custom Option 3",
                summary = "Supporting text",
                selected = customSelectedIndex == 2,
                onClick = { customSelectedIndex = 2 },
            ),
        ),
    )
    val groupedEntries = listOf(
        DropdownEntry(
            items = listOf("Small", "Medium").mapIndexed { index, text ->
                DropdownItem(
                    text = text,
                    selected = firstGroupSelectedIndex == index,
                    onClick = { firstGroupSelectedIndex = index },
                )
            },
        ),
        DropdownEntry(
            items = listOf("Red", "Green", "Blue").mapIndexed { index, text ->
                DropdownItem(
                    text = text,
                    selected = secondGroupSelectedIndex == index,
                    onClick = { secondGroupSelectedIndex = index },
                )
            },
        ),
    )
    val multiSelectEntries = listOf(
        DropdownEntry(
            items = listOf("A1", "A2").map { text ->
                DropdownItem(
                    text = text,
                    selected = text in selectedItems,
                    onClick = {
                        selectedItems = if (text in selectedItems) {
                            selectedItems - text
                        } else {
                            selectedItems + text
                        }
                    },
                )
            },
        ),
        DropdownEntry(
            items = listOf("B1", "B2", "B3").map { text ->
                DropdownItem(
                    text = text,
                    selected = text in selectedItems,
                    onClick = {
                        selectedItems = if (text in selectedItems) {
                            selectedItems - text
                        } else {
                            selectedItems + text
                        }
                    },
                )
            },
        ),
    )

    Scaffold(
        containerColor = Color.Transparent,
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(demoBackground()),
            )
            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
            ) {
                GlassDropdownPreference(
                    title = "Language",
                    summary = "App language: ${languages[selectedIndex]}",
                    items = languages,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = { selectedIndex = it },
                    backdrop = backdrop,
                )
                GlassDropdownPreference(
                    title = "Custom Entry",
                    entry = customEntry,
                    backdrop = backdrop,
                )
                GlassDropdownPreference(
                    title = "Grouped Dropdown",
                    entries = groupedEntries,
                    backdrop = backdrop,
                    collapseOnSelection = false,
                )
                GlassDropdownPreference(
                    title = "Multi Select",
                    entries = multiSelectEntries,
                    backdrop = backdrop,
                    collapseOnSelection = false,
                )
            }
        }
    }
}
