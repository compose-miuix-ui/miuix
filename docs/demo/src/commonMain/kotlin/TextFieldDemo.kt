// Copyright 2025, compose-miuix-ui contributors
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
import top.yukonga.miuix.kmp.basic.TextField

@Composable
fun TextFieldDemo() {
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
            val usernameState = rememberTextFieldState()
            val placeholderState = rememberTextFieldState()
            val disabledState = rememberTextFieldState()
            val readOnlyState = rememberTextFieldState(initialText = "This is read-only content")

            TextField(
                state = usernameState,
                label = "Username",
            )

            TextField(
                state = placeholderState,
                label = "Please enter content",
                useLabelAsPlaceholder = true,
            )
            TextField(
                state = disabledState,
                label = "Disabled Input Field",
                enabled = false,
            )
            TextField(
                state = readOnlyState,
                label = "Read-Only Input Field",
                readOnly = true,
            )
        }
    }
}
