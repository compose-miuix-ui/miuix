// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val TextDemoCardStyle = MiuixStyle {
    contentPadding(16.dp)
}

@Composable
fun TextDemo() {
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Card(
                    modifier = Modifier.weight(0.5f),
                    style = TextDemoCardStyle,
                ) {
                    Text(
                        text = "Title Text",
                        style = MiuixTheme.textStyles.headline1,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text = "Subtitle Text",
                        style = MiuixTheme.textStyles.subtitle,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text = "Summary Text",
                        style = MiuixTheme.textStyles.body2,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text = "Main Text",
                        style = MiuixTheme.textStyles.main,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text = "Primary Color Text",
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text = "Secondary Text",
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                Card(
                    modifier = Modifier.weight(0.5f),
                    style = TextDemoCardStyle,
                ) {
                    Text(
                        text = "Early in the day it was whispered that we should sail in a boat, only thou and I, and never a soul in the world would know of this our pilgrimage to no country and to no end.",
                    )
                }
            }
        }
    }
}
