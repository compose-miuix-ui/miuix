// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SecureTextField
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.preference.SecureTextFieldPreference
import top.yukonga.miuix.kmp.preference.TextFieldPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

fun LazyListScope.textFieldSection() {
    item(key = "textField") {
        val focusManager = LocalFocusManager.current

        val text1 = rememberTextFieldState(initialText = "")
        val text2 = rememberTextFieldState(initialText = "")
        val text3 = rememberTextFieldState(initialText = "")
        val text4 = rememberTextFieldState(initialText = "")

        SmallTitle(text = "TextField")
        TextField(
            state = text1,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            onKeyboardAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        TextField(
            state = text2,
            label = "With title",
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            onKeyboardAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        TextField(
            state = text3,
            label = "State-based (max 20)",
            inputTransformation = InputTransformation.maxLengthReject(20),
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            onKeyboardAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        TextField(
            state = text4,
            label = "Placeholder & SingleLine",
            useLabelAsPlaceholder = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            onKeyboardAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
    }
    item(key = "secureTextField") {
        val focusManager = LocalFocusManager.current

        // Kept in memory only, so the passwords do not end up in the saved state.
        val password1 = remember { TextFieldState() }
        val password2 = remember { TextFieldState() }
        var visible by remember { mutableStateOf(false) }

        SmallTitle(text = "SecureTextField")
        SecureTextField(
            state = password1,
            label = "Password",
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            onKeyboardAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        SecureTextField(
            state = password2,
            label = "With visibility toggle",
            textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.System,
            trailingIcon = { PasswordVisibilityButton(visible, onToggle = { visible = !visible }) },
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            onKeyboardAction = { focusManager.clearFocus() },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
    }
}

@Composable
internal fun PasswordVisibilityButton(visible: Boolean, onToggle: () -> Unit) {
    IconButton(
        onClick = onToggle,
        // Lines the icon up with the 16.dp margin of the field.
        modifier = Modifier.padding(end = 8.dp),
    ) {
        Icon(
            painter = rememberSymbolPainter(if (visible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show),
            contentDescription = if (visible) "Hide password" else "Show password",
            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
        )
    }
}

fun LazyListScope.textFieldPreferenceSection() {
    item(key = "textFieldPreference") {
        val focusManager = LocalFocusManager.current
        val ipAddress = rememberTextFieldState()
        val router = rememberTextFieldState()
        val prefixLength = rememberTextFieldState()
        val dns = rememberTextFieldState()
        val disabled = rememberTextFieldState(initialText = "Text")

        SmallTitle(text = "TextFieldPreference")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            TextFieldPreference(
                state = ipAddress,
                title = "IP address",
                placeholder = "192.168.1.128",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            TextFieldPreference(
                state = router,
                title = "Router",
                placeholder = "192.168.1.1",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            TextFieldPreference(
                state = prefixLength,
                title = "Prefix length",
                placeholder = "24",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
            )
            TextFieldPreference(
                state = dns,
                title = "DNS 1 (unless overridden by Private DNS)",
                placeholder = "8.8.8.8",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = { focusManager.clearFocus() },
            )
            TextFieldPreference(
                state = disabled,
                title = "Disabled",
                enabled = false,
            )
        }
    }
    item(key = "secureTextFieldPreference") {
        val focusManager = LocalFocusManager.current
        val password = remember { TextFieldState() }
        val pin = remember { TextFieldState() }
        val disabled = remember { TextFieldState(initialText = "Password") }
        var visible by remember { mutableStateOf(false) }

        SmallTitle(text = "SecureTextFieldPreference")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            SecureTextFieldPreference(
                state = password,
                title = "Password",
                placeholder = "Required",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.System,
                trailingIcon = { PasswordVisibilityButton(visible, onToggle = { visible = !visible }) },
            )
            SecureTextFieldPreference(
                state = pin,
                title = "PIN (max 6)",
                placeholder = "Optional",
                inputTransformation = InputTransformation.maxLengthReject(6),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { focusManager.clearFocus() },
            )
            SecureTextFieldPreference(
                state = disabled,
                title = "Disabled",
                enabled = false,
            )
        }
    }
}
