// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.preference.TextFieldPreference

@Composable
fun TextFieldPreferenceDemo() {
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
            val nameState = rememberTextFieldState(initialText = "Miuix")
            val addressState = rememberTextFieldState()
            val readOnlyState = rememberTextFieldState(initialText = "Read-only")
            val disabledState = rememberTextFieldState(initialText = "Disabled")

            Card {
                TextFieldPreference(
                    state = nameState,
                    title = "Device Name",
                )
                TextFieldPreference(
                    state = addressState,
                    title = "IP Address",
                    placeholder = "192.168.1.128",
                )
                TextFieldPreference(
                    state = readOnlyState,
                    title = "Read-Only Input",
                    readOnly = true,
                )
                TextFieldPreference(
                    state = disabledState,
                    title = "Disabled Input",
                    enabled = false,
                )
            }
        }
    }
}
