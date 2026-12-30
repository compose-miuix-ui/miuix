// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DialogImeFocusTest {

    @Test
    fun closingStackedDialogWithoutFocusKeepsUnderlyingDialogImeOpen() = runComposeUiTest {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        var hideCalls = 0
        val keyboardController = object : SoftwareKeyboardController {
            override fun show() {}
            override fun hide() {
                hideCalls++
            }
        }
        var showOuter by mutableStateOf(true)
        var showInner by mutableStateOf(false)
        var fieldFocused by mutableStateOf(false)
        val focusRequester = FocusRequester()

        setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides owner,
                LocalSoftwareKeyboardController provides keyboardController,
            ) {
                MiuixTheme {
                    Scaffold(modifier = Modifier.fillMaxSize()) {
                        OverlayDialog(
                            show = showOuter,
                            onDismissRequest = { showOuter = false },
                        ) {
                            val textState = rememberTextFieldState()
                            BasicTextField(
                                state = textState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("outer-field")
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { fieldFocused = it.isFocused },
                            )
                            TextButton(
                                text = "Open Nested",
                                onClick = { showInner = true },
                            )
                            OverlayDialog(
                                show = showInner,
                                onDismissRequest = { showInner = false },
                            ) {
                                TextButton(
                                    text = "Close Nested",
                                    onClick = { showInner = false },
                                )
                            }
                        }
                    }
                }
            }
        }

        waitForIdle()
        runOnIdle { focusRequester.requestFocus() }
        waitForIdle()
        assertTrue(fieldFocused, "Outer dialog text field should be focused")

        // Open stacked dialog and close it while focus stays in the outer dialog's text field.
        runOnIdle { showInner = true }
        waitForIdle()
        assertTrue(fieldFocused, "Outer dialog text field should remain focused while nested dialog is open")
        runOnIdle { showInner = false }
        waitForIdle()

        assertEquals(0, hideCalls, "Closing a stacked dialog without focus must not hide IME")
        assertTrue(fieldFocused, "Outer dialog text field should retain focus after stacked dialog closes")

        // Closing the dialog that actually owns focus should hide the IME.
        runOnIdle { showOuter = false }
        waitForIdle()
        assertTrue(hideCalls > 0, "Closing the dialog that owns focus must hide IME")
    }

    @Test
    fun closingStackedDialogThatOwnsFocusHidesIme() = runComposeUiTest {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        var hideCalls = 0
        val keyboardController = object : SoftwareKeyboardController {
            override fun show() {}
            override fun hide() {
                hideCalls++
            }
        }
        var showOuter by mutableStateOf(true)
        var showInner by mutableStateOf(true)
        var innerFocused by mutableStateOf(false)
        val innerFocusRequester = FocusRequester()

        setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides owner,
                LocalSoftwareKeyboardController provides keyboardController,
            ) {
                MiuixTheme {
                    Scaffold(modifier = Modifier.fillMaxSize()) {
                        OverlayDialog(
                            show = showOuter,
                            onDismissRequest = { showOuter = false },
                        ) {
                            BasicTextField(
                                state = rememberTextFieldState(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OverlayDialog(
                                show = showInner,
                                onDismissRequest = { showInner = false },
                            ) {
                                BasicTextField(
                                    state = rememberTextFieldState(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(innerFocusRequester)
                                        .onFocusChanged { innerFocused = it.isFocused },
                                )
                            }
                        }
                    }
                }
            }
        }

        waitForIdle()
        runOnIdle { innerFocusRequester.requestFocus() }
        waitForIdle()
        assertTrue(innerFocused, "Inner dialog text field should be focused")

        runOnIdle { showInner = false }
        waitForIdle()
        assertTrue(hideCalls > 0, "Closing a stacked dialog that owns focus must hide IME")
    }
}
