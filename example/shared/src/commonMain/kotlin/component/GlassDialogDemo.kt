// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassSecureTextField
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun GlassDialogDemo(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    material: GlassMaterial = GlassDialogDefaults.material(),
    stroke: EdgeStroke? = GlassDialogDefaults.stroke(),
    onDismissFinished: (() -> Unit)? = null,
) {
    GlassDialog(
        show = show,
        backdrop = backdrop,
        title = "Glass Dialog",
        summary = "Blurred background with the dialog's own three-layer material.",
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        material = material,
        stroke = stroke,
    ) {
        var showNestedDialog by remember { mutableStateOf(false) }
        val dialogTextState = rememberTextFieldState()
        val passwordState = remember { TextFieldState() }
        var passwordVisible by remember { mutableStateOf(false) }
        GlassTextField(
            state = dialogTextState,
            label = "Input something...",
            useLabelAsPlaceholder = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        GlassSecureTextField(
            state = passwordState,
            label = "Password",
            useLabelAsPlaceholder = true,
            textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.System,
            trailingIcon = { PasswordVisibilityButton(passwordVisible, onToggle = { passwordVisible = !passwordVisible }) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        GlassDialogButton(
            onClick = { showNestedDialog = true },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
            Text(text = "Show Another Dialog", style = MiuixTheme.textStyles.button)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = "Cancel", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
            ) {
                Text(text = "Confirm", style = MiuixTheme.textStyles.button)
            }
        }
        GlassDialog(
            show = showNestedDialog,
            backdrop = backdrop,
            title = "Another Glass Dialog",
            summary = "Stacked over the first dialog.",
            onDismissRequest = { showNestedDialog = false },
            material = material,
            stroke = stroke,
        ) {
            GlassDialogButton(
                onClick = { showNestedDialog = false },
                modifier = Modifier.fillMaxWidth(),
                role = GlassDialogButtonRole.Primary,
            ) {
                Text(text = "Close", style = MiuixTheme.textStyles.button)
            }
        }
    }
}
