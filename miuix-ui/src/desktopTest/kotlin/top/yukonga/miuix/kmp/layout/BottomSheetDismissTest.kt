// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BottomSheetDismissTest {
    @Test
    fun scrimTapDuringUpwardDragReboundAnimatesExit() = runDesktopComposeUiTest(width = 480, height = 1400) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        var show by mutableStateOf(true)
        var finished = 0
        var sheetTop = Float.NaN
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                MiuixTheme {
                    Scaffold {
                        OverlayBottomSheet(
                            show = show,
                            modifier = Modifier.onGloballyPositioned { sheetTop = it.positionInRoot().y },
                            onDismissRequest = { show = false },
                            onDismissFinished = { finished++ },
                        ) {
                            Box(Modifier.height(240.dp))
                        }
                    }
                }
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        val restingTop = sheetTop
        onRoot().performTouchInput {
            down(Offset(centerX, restingTop + 12.dp.toPx()))
            repeat(16) { moveBy(Offset(0f, -56f), delayMillis = 16) }
        }
        mainClock.advanceTimeByFrame()
        assertTrue(sheetTop < restingTop)
        onRoot().performTouchInput { up() }

        // Tap as the spring first carries the sheet just below its resting position.
        mainClock.advanceTimeUntil(timeoutMillis = 1000) { sheetTop > restingTop }
        val reboundTop = sheetTop
        onRoot().performTouchInput { click(Offset(centerX, restingTop / 2)) }
        mainClock.advanceTimeBy(48)
        assertFalse(show)
        assertEquals(0, finished)
        assertTrue(sheetTop > reboundTop + 16f)

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(1, finished)
    }

    @Test
    fun scrimTapDuringDownwardDragReboundContinuesDownwardWithoutJump() = runDesktopComposeUiTest(width = 480, height = 1400) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        var show by mutableStateOf(true)
        var finished = 0
        var sheetTop = Float.NaN
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                MiuixTheme {
                    Scaffold {
                        OverlayBottomSheet(
                            show = show,
                            modifier = Modifier.onGloballyPositioned { sheetTop = it.positionInRoot().y },
                            onDismissRequest = { show = false },
                            onDismissFinished = { finished++ },
                        ) {
                            Box(Modifier.height(240.dp))
                        }
                    }
                }
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        val restingTop = sheetTop
        onRoot().performTouchInput {
            down(Offset(centerX, restingTop + 12.dp.toPx()))
            repeat(10) { moveBy(Offset(0f, 10f), delayMillis = 16) }
        }
        mainClock.advanceTimeByFrame()
        assertTrue(sheetTop > restingTop + 50f)
        onRoot().performTouchInput { up() }

        // Advance until the settle spring is actively pulling the sheet back up.
        val releaseTop = sheetTop
        mainClock.advanceTimeUntil(timeoutMillis = 1000) { sheetTop < releaseTop && sheetTop > restingTop + 20f }
        onRoot().performTouchInput { click(Offset(centerX, restingTop / 2)) }
        // First frame recomposes show = false and stops the in-flight settle spring.
        mainClock.advanceTimeByFrame()
        assertFalse(show)
        val dismissStartTop = sheetTop
        // Next frame starts the exit slide; the settle spring must not pull the sheet back up.
        mainClock.advanceTimeByFrame()
        assertTrue(sheetTop >= dismissStartTop, "Exit slide should not jump upward: $sheetTop < $dismissStartTop")
        mainClock.advanceTimeByFrame()
        assertEquals(0, finished)
        assertTrue(sheetTop > dismissStartTop + 16f)

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(1, finished)
    }

    @Test
    fun dragOffScreenStillCompletesDismissalImmediately() = runDesktopComposeUiTest(width = 480, height = 1400) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        var show by mutableStateOf(true)
        var finished = 0
        var sheetTop = Float.NaN
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                MiuixTheme {
                    Scaffold {
                        OverlayBottomSheet(
                            show = show,
                            modifier = Modifier.onGloballyPositioned { sheetTop = it.positionInRoot().y },
                            onDismissRequest = { show = false },
                            onDismissFinished = { finished++ },
                        ) {
                            Box(Modifier.height(240.dp))
                        }
                    }
                }
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        val restingTop = sheetTop
        onRoot().performTouchInput {
            down(Offset(centerX, restingTop + 12.dp.toPx()))
            repeat(12) { moveBy(Offset(0f, 16f), delayMillis = 16) }
            up()
        }

        mainClock.advanceTimeUntil(timeoutMillis = 1000) { !show }
        mainClock.advanceTimeByFrame()
        assertFalse(show)
        assertEquals(1, finished)
    }
}
