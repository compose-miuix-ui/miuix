// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.overlay

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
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
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
