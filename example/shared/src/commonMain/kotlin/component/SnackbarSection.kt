// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarResult
import top.yukonga.miuix.kmp.preference.ArrowPreference

fun LazyListScope.snackbarSection(snackbarHostState: SnackbarHostState) {
    item(key = "snackbar") {
        val scope = rememberCoroutineScope()
        var actionTitle by remember { mutableStateOf("Action") }
        SmallTitle(text = "Show Snackbar")
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            ArrowPreference(
                title = "Short (4s)",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("This message stays for 4 seconds.")
                    }
                },
            )
            ArrowPreference(
                title = "Long (10s)",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "This is a longer message that stays for 10 seconds.",
                            duration = SnackbarDuration.Long,
                        )
                    }
                },
            )
            ArrowPreference(
                title = "Custom (2s)",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "This message uses a custom 2-second duration.",
                            duration = SnackbarDuration.Custom(2000L),
                        )
                    }
                },
            )
            ArrowPreference(
                title = actionTitle,
                onClick = {
                    scope.launch {
                        actionTitle = "Action: Alive"
                        val result = snackbarHostState.showSnackbar(
                            message = "This message has an action button.",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                        actionTitle = when (result) {
                            SnackbarResult.ActionPerformed -> "Action: Undo"
                            else -> "Action: Expired"
                        }
                    }
                },
            )
            ArrowPreference(
                title = "Dismissible",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Tap the close button to dismiss this message.",
                            withDismissAction = true,
                            duration = SnackbarDuration.Long,
                        )
                    }
                },
            )
            ArrowPreference(
                title = "Indefinite",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "This message stays until you dismiss it manually.",
                            withDismissAction = true,
                            duration = SnackbarDuration.Indefinite,
                        )
                    }
                },
            )
            ArrowPreference(
                title = "Action + Close",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "This message has both an action and a close button.",
                            actionLabel = "Undo",
                            withDismissAction = true,
                            duration = SnackbarDuration.Long,
                        )
                    }
                },
            )
        }
        SmallTitle(text = "Queue Actions")
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            ArrowPreference(
                title = "Dismiss Oldest",
                onClick = { scope.launch { snackbarHostState.oldestSnackbarData()?.dismiss() } },
            )
            ArrowPreference(
                title = "Dismiss Newest",
                onClick = { scope.launch { snackbarHostState.newestSnackbarData()?.dismiss() } },
            )
        }
    }
}
