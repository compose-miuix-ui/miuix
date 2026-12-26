// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassActionBar
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.MoveFile
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.VerticalSplit
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GlassNavigationBarDemo() {
    val backdrop = rememberLayerBackdrop()
    val items = remember {
        listOf(
            GlassNavigationItem(MiuixIcons.Symbol.VerticalSplit.toImageVector(), "Home", "Home"),
            GlassNavigationItem(MiuixIcons.Symbol.Contacts.toImageVector(), "Contacts", "Contacts", badge = { Badge { Text("8") } }),
            GlassNavigationItem(MiuixIcons.Symbol.Settings.toImageVector(), "Settings", "Settings", badge = { Badge() }),
        )
    }
    val descriptions = remember {
        listOf("Your latest updates", "Your favorite people", "Your personal preferences")
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var searchCount by remember { mutableIntStateOf(0) }
    var showActions by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf("") }
    val actions = remember {
        listOf(
            GlassNavigationItem(MiuixIcons.Symbol.Share.toImageVector(), "Share"),
            GlassNavigationItem(MiuixIcons.Symbol.MoveFile.toImageVector(), "Move"),
            GlassNavigationItem(MiuixIcons.Symbol.Delete.toImageVector(), "Delete"),
            GlassNavigationItem(MiuixIcons.Symbol.More.toImageVector(), "More"),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(demoBackground()),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
            ) {
                Scaffold(
                    bottomBar = {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.BottomCenter) {
                            GlassNavigationBar(
                                items = items,
                                selectedIndex = selectedIndex,
                                onSelect = { selectedIndex = it },
                                backdrop = backdrop,
                                defaultWindowInsetsPadding = false,
                                visible = !showActions,
                                trailingAction = if (selectedIndex != 2) {
                                    {
                                        GlassIconButton(
                                            onClick = { searchCount++ },
                                            backdrop = backdrop,
                                        ) {
                                            Icon(
                                                imageVector = MiuixIcons.Symbol.Search.toImageVector(),
                                                contentDescription = "Search current page",
                                                tint = MiuixTheme.colorScheme.onBackground,
                                            )
                                        }
                                    }
                                } else {
                                    null
                                },
                            )
                            GlassActionBar(
                                items = actions,
                                onAction = { lastAction = actions[it].label.orEmpty() },
                                backdrop = backdrop,
                                visible = showActions,
                                defaultWindowInsetsPadding = false,
                                enterDelayMillis = 100L,
                            )
                        }
                    },
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(backdrop)
                            .background(MiuixTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier.padding(paddingValues).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Current: ${items[selectedIndex].label}",
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onBackground,
                            )
                            Text(descriptions[selectedIndex], color = MiuixTheme.colorScheme.onBackground)
                            Text(if (showActions) lastAction else "Search pressed: $searchCount", color = MiuixTheme.colorScheme.onBackground)
                            TextButton(
                                text = if (showActions) "Show navigation" else "Show actions",
                                onClick = { showActions = !showActions },
                            )
                        }
                    }
                }
            }
        }
    }
}
