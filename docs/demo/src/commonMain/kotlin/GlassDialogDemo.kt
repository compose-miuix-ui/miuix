// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GlassDialogDemo() {
    val backdrop = rememberLayerBackdrop()
    var showDialog by remember { mutableStateOf(false) }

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
            Box(
                modifier = Modifier
                    .glassPanel(backdrop = backdrop, shape = GlassCapsule, shadow = null)
                    .clickable { showDialog = true },
            ) {
                Text(
                    text = "Show a GlassDialog",
                    style = MiuixTheme.textStyles.button,
                    color = MiuixTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
            GlassDialog(
                show = showDialog,
                backdrop = backdrop,
                title = "Save appearance?",
                summary = "The normal and primary actions share the dialog's glass material.",
                onDismissRequest = { showDialog = false },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassDialogButton(
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Normal,
                        onClick = { showDialog = false },
                    ) {
                        Text("Cancel", style = MiuixTheme.textStyles.button)
                    }
                    GlassDialogButton(
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary,
                        onClick = { showDialog = false },
                    ) {
                        Text("Save", style = MiuixTheme.textStyles.button)
                    }
                }
            }
        }
    }
}
