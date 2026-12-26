// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** Consumes input while hidden, and cancels presses that began before the latest visibility change. */
@Composable
internal fun rememberVisibilityPressGuard(visible: Boolean): Modifier {
    // Controls can exit and re-enter between down and up without receiving a move.
    val visibleSession by rememberUpdatedState(remember(visible) { if (visible) Any() else null })
    return remember {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                var pressSession: Any? = null
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.changes.none { it.previousPressed }) pressSession = visibleSession
                    if (pressSession == null || pressSession !== visibleSession) {
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        }
    }
}
