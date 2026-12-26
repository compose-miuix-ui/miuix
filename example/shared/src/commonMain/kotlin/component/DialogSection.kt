// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

fun LazyListScope.dialogSection(glassBackdrop: LayerBackdrop?) {
    item(key = "dialog") {
        var showOverlayDialog by rememberSaveable { mutableStateOf(false) }
        var showGlassDialog by rememberSaveable { mutableStateOf(false) }
        var showWindowDialog by rememberSaveable { mutableStateOf(false) }
        var overlayDialogHoldDown by rememberSaveable { mutableStateOf(false) }
        var windowDialogHoldDown by rememberSaveable { mutableStateOf(false) }
        var showWideSuperDialog by rememberSaveable { mutableStateOf(false) }
        var showWideWindowDialog by rememberSaveable { mutableStateOf(false) }
        var wideSuperDialogHoldDown by rememberSaveable { mutableStateOf(false) }
        var wideWindowDialogHoldDown by rememberSaveable { mutableStateOf(false) }
        var showCenteredDialog by rememberSaveable { mutableStateOf(false) }
        var centeredDialogHoldDown by rememberSaveable { mutableStateOf(false) }
        var showCenteredWindowDialog by rememberSaveable { mutableStateOf(false) }
        var centeredWindowDialogHoldDown by rememberSaveable { mutableStateOf(false) }

        SmallTitle(text = "Overlay")
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            ArrowPreference(
                title = "Dialog",
                summary = "Standard overlay dialog",
                onClick = {
                    showOverlayDialog = true
                    overlayDialogHoldDown = true
                },
                holdDownState = overlayDialogHoldDown,
            )
            if (glassBackdrop != null) {
                ArrowPreference(
                    title = "GlassDialog",
                    summary = "Dialog with a glass backdrop",
                    onClick = { showGlassDialog = true },
                    holdDownState = showGlassDialog,
                )
            }
            ArrowPreference(
                title = "Wide Dialog",
                summary = "Two-column layout in landscape",
                onClick = {
                    showWideSuperDialog = true
                    wideSuperDialogHoldDown = true
                },
                holdDownState = wideSuperDialogHoldDown,
            )
            ArrowPreference(
                title = "Centered Dialog",
                summary = "Centered layout on any screen size",
                onClick = {
                    showCenteredDialog = true
                    centeredDialogHoldDown = true
                },
                holdDownState = centeredDialogHoldDown,
            )
        }

        SmallTitle(text = "Window")
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            ArrowPreference(
                title = "Dialog",
                summary = "Standard dialog in a separate window",
                onClick = {
                    showWindowDialog = true
                    windowDialogHoldDown = true
                },
                holdDownState = windowDialogHoldDown,
            )
            ArrowPreference(
                title = "Wide Dialog",
                summary = "Two-column layout in landscape",
                onClick = {
                    showWideWindowDialog = true
                    wideWindowDialogHoldDown = true
                },
                holdDownState = wideWindowDialogHoldDown,
            )
            ArrowPreference(
                title = "Centered Dialog",
                summary = "Centered layout on any screen size",
                onClick = {
                    showCenteredWindowDialog = true
                    centeredWindowDialogHoldDown = true
                },
                holdDownState = centeredWindowDialogHoldDown,
            )
        }

        if (glassBackdrop != null) {
            GlassDialogDemo(
                show = showGlassDialog,
                backdrop = glassBackdrop,
                onDismissRequest = { showGlassDialog = false },
            )
        }

        OverlayDialogDemo(
            show = showOverlayDialog,
            onDismissRequest = {
                showOverlayDialog = false
                overlayDialogHoldDown = false
            },
        )
        WindowDialogDemo(
            show = showWindowDialog,
            onDismissRequest = {
                showWindowDialog = false
                windowDialogHoldDown = false
            },
        )
        WideSuperDialogDemo(
            show = showWideSuperDialog,
            onDismissRequest = {
                showWideSuperDialog = false
                wideSuperDialogHoldDown = false
            },
        )
        WideWindowDialogDemo(
            show = showWideWindowDialog,
            onDismissRequest = {
                showWideWindowDialog = false
                wideWindowDialogHoldDown = false
            },
        )
        CenteredOverlayDialogDemo(
            show = showCenteredDialog,
            onDismissRequest = {
                showCenteredDialog = false
                centeredDialogHoldDown = false
            },
        )
        WindowDialogDemo(
            show = showCenteredWindowDialog,
            onDismissRequest = {
                showCenteredWindowDialog = false
                centeredWindowDialogHoldDown = false
            },
            centered = true,
        )
    }
}

@Composable
private fun OverlayDialogDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    OverlayDialog(
        show = show,
        title = "Dialog",
        summary = "A dialog component inside MiuixPopupHost.",
        onDismissRequest = onDismissRequest,
        content = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    text = "Cancel",
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(20.dp))
                TextButton(
                    text = "Confirm",
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        },
    )
}

@Composable
private fun WindowDialogDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
    centered: Boolean = false,
) {
    WindowDialog(
        show = show,
        title = if (centered) "Centered Dialog" else "Dialog",
        summary = if (centered) "Centered layout on any screen size." else "A window-level dialog, no MiuixPopupHost required.",
        largeScreen = if (centered) true else null,
        onDismissRequest = onDismissRequest,
        content = {
            val dismissState = LocalDismissState.current
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    text = "Cancel",
                    onClick = { dismissState?.invoke() },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(20.dp))
                TextButton(
                    text = "Confirm",
                    onClick = { dismissState?.invoke() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        },
    )
}

@Composable
private fun CenteredOverlayDialogDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    OverlayDialog(
        show = show,
        title = "Centered Dialog",
        summary = "largeScreen = true forces the centered presentation on any window size.",
        largeScreen = true,
        onDismissRequest = onDismissRequest,
        content = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    text = "Cancel",
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(20.dp))
                TextButton(
                    text = "Confirm",
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        },
    )
}

@Composable
private fun WideSuperDialogDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    val windowSize = LocalWindowInfo.current.containerDpSize
    val isLandscape = windowSize.width > windowSize.height

    OverlayDialog(
        show = show,
        title = if (isLandscape) null else "Wide Dialog",
        summary = if (isLandscape) null else "Rotate to landscape to see the effect.",
        maxWidth = if (isLandscape) 560.dp else DialogDefaults.MaxWidth,
        onDismissRequest = onDismissRequest,
        content = {
            WideDialogContent(isLandscape = isLandscape)
        },
    )
}

@Composable
private fun WideWindowDialogDemo(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    val windowSize = LocalWindowInfo.current.containerDpSize
    val isLandscape = windowSize.width > windowSize.height

    WindowDialog(
        show = show,
        title = if (isLandscape) null else "Wide Dialog",
        summary = if (isLandscape) null else "Rotate to landscape to see the effect.",
        maxWidth = if (isLandscape) 560.dp else DialogDefaults.MaxWidth,
        onDismissRequest = onDismissRequest,
        content = {
            WideDialogContent(isLandscape = isLandscape)
        },
    )
}

@Composable
private fun WideDialogContent(
    isLandscape: Boolean,
) {
    val dismissState = LocalDismissState.current

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Wide Dialog",
                    style = MiuixTheme.textStyles.title4,
                    color = MiuixTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Rotate to landscape to see the effect.",
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 20.dp),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(
                    space = 12.dp,
                    alignment = Alignment.CenterVertically,
                ),
            ) {
                TextButton(
                    text = "Allow Once",
                    onClick = { dismissState?.invoke() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
                TextButton(
                    text = "Always Allow",
                    onClick = { dismissState?.invoke() },
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(
                    text = "Deny",
                    onClick = { dismissState?.invoke() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(
                text = "Allow Once",
                onClick = { dismissState?.invoke() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
            TextButton(
                text = "Always Allow",
                onClick = { dismissState?.invoke() },
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                text = "Deny",
                onClick = { dismissState?.invoke() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
