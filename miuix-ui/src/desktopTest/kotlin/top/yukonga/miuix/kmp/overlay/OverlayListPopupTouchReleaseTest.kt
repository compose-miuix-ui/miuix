// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class OverlayListPopupTouchReleaseTest {

    @Test
    fun overlayListPopupReleasesTouchesAndDisablesRowsDuringExit() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(false)
        var anchorClicks = 0
        var bgClicks = 0
        var itemClicks = 0
        var dismissCalls = 0

        setContent {
            MiuixTheme {
                Scaffold {
                    Box(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.TopStart)
                                .offset(24.dp, 24.dp)
                                .size(64.dp)
                                .testTag("anchor")
                                .clickable {
                                    anchorClicks++
                                    show.value = !show.value
                                },
                        ) {
                            OverlayListPopup(
                                show = show.value,
                                popupModifier = Modifier.testTag("popup"),
                                onDismissRequest = {
                                    dismissCalls++
                                    show.value = false
                                },
                            ) {
                                ListPopupColumn {
                                    DropdownImpl(
                                        text = "Option 1",
                                        optionSize = 1,
                                        isSelected = false,
                                        index = 0,
                                        onSelectedIndexChange = {
                                            itemClicks++
                                            show.value = false
                                        },
                                    )
                                }
                            }
                        }
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .offset((-24).dp, (-24).dp)
                                .size(80.dp)
                                .testTag("bg")
                                .clickable { bgClicks++ },
                        )
                    }
                }
            }
        }

        val anchorCenter = onNodeWithTag("anchor").fetchSemanticsNode().boundsInRoot.center
        val bgCenter = onNodeWithTag("bg").fetchSemanticsNode().boundsInRoot.center

        // Open popup via anchor button.
        onRoot().performTouchInput { click(anchorCenter) }
        mainClock.advanceTimeBy(500)
        waitForIdle()
        assertEquals(true, show.value)
        val itemCenter = onNodeWithText("Option 1").fetchSemanticsNode().boundsInRoot.center

        // Outside tap dismisses without clicking background.
        onRoot().performTouchInput { click(bgCenter) }
        waitForIdle()
        assertEquals(false, show.value)
        assertEquals(1, dismissCalls)
        assertEquals(0, bgClicks)

        // Mid-exit (48ms into the 150ms fade-out): popup is still mounted, yet closing rows are
        // inert and background/anchor touches pass through immediately without extra dismissals.
        mainClock.advanceTimeBy(48)
        waitForIdle()
        onNodeWithTag("popup").assertExists()
        onNodeWithText("Option 1").assertDoesNotExist()

        onRoot().performTouchInput { click(itemCenter) }
        waitForIdle()
        assertEquals(0, itemClicks)

        onRoot().performTouchInput { click(bgCenter) }
        waitForIdle()
        assertEquals(1, bgClicks)
        assertEquals(1, dismissCalls)

        // Tapping the anchor mid-exit reopens immediately.
        onRoot().performTouchInput { click(anchorCenter) }
        waitForIdle()
        assertEquals(2, anchorClicks)
        assertEquals(true, show.value)

        mainClock.advanceTimeBy(500)
        waitForIdle()
        onNodeWithText("Option 1").performTouchInput { click() }
        waitForIdle()
        assertEquals(1, itemClicks)
        assertEquals(false, show.value)
    }

    @Test
    fun overlayCascadingListPopupReleasesTouchesDuringExit() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(false)
        var bgClicks = 0
        var itemClicks = 0
        var dismissCalls = 0

        setContent {
            MiuixTheme {
                Scaffold {
                    Box(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset((-24).dp, 24.dp)
                                .size(64.dp)
                                .testTag("anchor")
                                .clickable { show.value = !show.value },
                        ) {
                            OverlayCascadingListPopup(
                                show = show.value,
                                entries = listOf(
                                    DropdownEntry(
                                        listOf(
                                            DropdownItem(text = "Choice A", onClick = { itemClicks++ }),
                                        ),
                                    ),
                                ),
                                onDismissRequest = {
                                    dismissCalls++
                                    show.value = false
                                },
                                popupModifier = Modifier.testTag("cascade"),
                            )
                        }
                        Box(
                            Modifier
                                .align(Alignment.BottomStart)
                                .offset(24.dp, (-24).dp)
                                .size(80.dp)
                                .testTag("bg")
                                .clickable { bgClicks++ },
                        )
                    }
                }
            }
        }

        val anchorCenter = onNodeWithTag("anchor").fetchSemanticsNode().boundsInRoot.center
        val bgCenter = onNodeWithTag("bg").fetchSemanticsNode().boundsInRoot.center

        onRoot().performTouchInput { click(anchorCenter) }
        mainClock.advanceTimeBy(500)
        waitForIdle()
        val itemCenter = onNodeWithText("Choice A").fetchSemanticsNode().boundsInRoot.center

        onRoot().performTouchInput { click(bgCenter) }
        waitForIdle()
        assertEquals(false, show.value)
        assertEquals(1, dismissCalls)
        assertEquals(0, bgClicks)

        mainClock.advanceTimeBy(48)
        waitForIdle()
        onNodeWithTag("cascade").assertExists()
        onNodeWithText("Choice A").assertDoesNotExist()

        onRoot().performTouchInput { click(itemCenter) }
        waitForIdle()
        assertEquals(0, itemClicks)

        onRoot().performTouchInput { click(bgCenter) }
        waitForIdle()
        assertEquals(1, bgClicks)
        assertEquals(1, dismissCalls)
    }

    @Test
    fun customClickableRowInOverlayListPopupDoesNotRetriggerAndScrollBarStaysVisibleDuringExit() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(true)
        var customRowClicks = 0
        var underlyingClicks = 0

        setContent {
            MiuixTheme(
                colors = lightColorScheme(
                    background = Color.White,
                    surfaceContainer = Color.White,
                    onSurface = Color.Red,
                ),
            ) {
                Scaffold {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .clickable { underlyingClicks++ },
                        )
                        Box(
                            Modifier
                                .align(Alignment.TopStart)
                                .offset(24.dp, 24.dp)
                                .size(48.dp),
                        ) {
                            OverlayListPopup(
                                show = show.value,
                                enableWindowDim = false,
                                maxHeight = 160.dp,
                                popupModifier = Modifier.testTag("popup"),
                                onDismissRequest = { show.value = false },
                            ) {
                                ListPopupColumn {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(end = 20.dp)
                                            .height(44.dp)
                                            .background(Color.Blue)
                                            .testTag("customRow")
                                            .clickable {
                                                customRowClicks++
                                                show.value = false
                                            },
                                    )
                                    repeat(8) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(end = 20.dp)
                                                .height(44.dp)
                                                .background(Color.Blue),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        mainClock.advanceTimeBy(500)
        waitForIdle()
        val rowBounds = onNodeWithTag("customRow").fetchSemanticsNode().boundsInRoot
        val rowCenter = rowBounds.center

        // Click custom row to dismiss.
        onRoot().performTouchInput { click(rowCenter) }
        waitForIdle()
        assertEquals(1, customRowClicks)
        assertEquals(false, show.value)

        // 48ms into the 150ms exit animation: foreground and scrollbar must still draw, yet clicking
        // the exact same custom row coordinate must not retrigger it and must reach underlying content.
        mainClock.advanceTimeBy(48)
        waitForIdle()
        onNodeWithTag("popup").assertExists()

        val pixels = onRoot().captureToImage().toPixelMap()
        var foundForegroundBlue = false
        var foundScrollBarRed = false
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) {
                val c = pixels[x, y]
                if (c.blue > c.red + 0.15f) foundForegroundBlue = true
                if (c.red > c.blue + 0.05f && c.red > c.green + 0.05f) foundScrollBarRed = true
            }
        }
        assertTrue(foundForegroundBlue, "Closing OverlayListPopup foreground must remain visible during exit")
        assertTrue(foundScrollBarRed, "Closing OverlayListPopup scrollbar must fade out instead of disappearing")

        onRoot().performTouchInput { click(rowCenter) }
        waitForIdle()
        assertEquals(1, customRowClicks)
        assertEquals(1, underlyingClicks)
    }

    @Test
    fun closingOverlayListPopupKeepsScrollOffsetAndContentState() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(true)
        var disposals = 0
        var rowY = 0f

        setContent {
            MiuixTheme {
                Scaffold {
                    Box(Modifier.fillMaxSize()) {
                        Box(Modifier.size(48.dp)) {
                            OverlayListPopup(
                                show = show.value,
                                maxHeight = 160.dp,
                                popupModifier = Modifier.testTag("popup"),
                                onDismissRequest = { show.value = false },
                            ) {
                                DisposableEffect(Unit) { onDispose { disposals++ } }
                                ListPopupColumn {
                                    repeat(12) { index ->
                                        Box(
                                            Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .testTag(if (index == 2) "dragRow" else "row$index")
                                                .onGloballyPositioned {
                                                    // The column's offset in its scroll viewport, unaffected by the exit scale.
                                                    if (index == 0) rowY = it.parentLayoutCoordinates!!.positionInParent().y
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val initialRowY = rowY
        val dragStart = onNodeWithTag("dragRow").fetchSemanticsNode().boundsInRoot.center
        onRoot().performTouchInput {
            down(dragStart)
            repeat(5) { moveBy(Offset(0f, -20f), delayMillis = 16) }
            up()
        }
        mainClock.advanceTimeBy(1500)
        waitForIdle()
        val scrolledRowY = rowY
        assertEquals(true, show.value)
        assertTrue(scrolledRowY < initialRowY, "Popup content must scroll before it closes")

        // Closing, then reopening mid-exit, must keep the same content instance and scroll offset.
        runOnIdle { show.value = false }
        mainClock.advanceTimeBy(32)
        waitForIdle()
        onNodeWithTag("popup").assertExists()
        assertEquals(scrolledRowY, rowY, "Closing popup must keep its scroll offset")
        assertEquals(0, disposals, "Closing popup must not recreate its content")

        runOnIdle { show.value = true }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(scrolledRowY, rowY, "Popup reopened mid-exit must keep its scroll offset")
        assertEquals(0, disposals, "Popup reopened mid-exit must not recreate its content")
    }
}
