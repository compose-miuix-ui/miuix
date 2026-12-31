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
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SecureTextField
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
            val passwordState = remember { TextFieldState() }
            var passwordVisible by remember { mutableStateOf(false) }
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
            SecureTextField(
                state = passwordState,
                label = "Password",
                textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.System,
                trailingIcon = { PasswordVisibilityButton(passwordVisible, onToggle = { passwordVisible = !passwordVisible }) },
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

@Composable
internal fun PasswordVisibilityButton(visible: Boolean, onToggle: () -> Unit) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.padding(end = 8.dp),
    ) {
        Icon(
            painter = rememberSymbolPainter(if (visible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show),
            contentDescription = if (visible) "Hide Password" else "Show Password",
            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
        )
    }
}
