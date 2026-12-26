// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.style.MiuixStyle

private val DemoSurfaceStyle = MiuixStyle {
    background(colors.background)
    cornerRadius(16.dp)
    dropShadow(Shadow(radius = 4.dp, color = Color.Black.copy(alpha = 0.14f)))
}

@Composable
fun SurfaceDemo() {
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
            Surface(
                modifier = Modifier
                    .size(height = 200.dp, width = 400.dp)
                    .padding(16.dp),
                style = DemoSurfaceStyle,
            ) {
                Text(
                    text = "Surface Example\n\n" +
                        "Size: height = 200.dp, width = 400.dp\n" +
                        "background: colors.background\n" +
                        "cornerRadius: 16.dp\n" +
                        "dropShadow: 4.dp\n" +
                        "isSystemInDarkTheme: ${isSystemInDarkTheme()}",
                    modifier = Modifier.padding(16.dp).fillMaxSize(),
                )
            }
        }
    }
}
