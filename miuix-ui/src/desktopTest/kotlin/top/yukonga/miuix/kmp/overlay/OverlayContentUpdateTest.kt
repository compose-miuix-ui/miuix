// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class OverlayContentUpdateTest {
    @Test
    fun bottomSheetTitleUpdatesDuringAndAfterOpening() = checkOpeningUpdate(framesBeforeUpdate = 2) { show, label ->
        OverlayBottomSheet(show = show, title = label) {
            Text("Details")
        }
    }

    @Test
    fun dialogTitleUpdatesDuringAndAfterOpening() = checkOpeningUpdate(framesBeforeUpdate = 2) { show, label ->
        OverlayDialog(show = show, title = label) {
            Text("Details")
        }
    }

    @Test
    fun listPopupContentUpdatesDuringAndAfterOpening() = checkOpeningUpdate(framesBeforeUpdate = 3) { show, label ->
        Box(Modifier.size(64.dp)) {
            OverlayListPopup(show = show) {
                ListPopupColumn { Text(label) }
            }
        }
    }

    private fun checkOpeningUpdate(
        framesBeforeUpdate: Int,
        overlay: @Composable (show: Boolean, label: String) -> Unit,
    ) = runDesktopComposeUiTest(width = 480, height = 800) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        var show by mutableStateOf(false)
        var label by mutableStateOf("Loading")
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                MiuixTheme {
                    Scaffold {
                        overlay(show, label)
                    }
                }
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        show = true
        repeat(framesBeforeUpdate) { mainClock.advanceTimeByFrame() }
        onNodeWithText("Loading").assertDoesNotExist()
        label = "Ready"
        mainClock.advanceTimeByFrame()
        onNodeWithText("Ready").assertExists()
        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithText("Ready").assertExists()

        label = "Complete"
        waitForIdle()
        onNodeWithText("Complete").assertExists()
    }
}
