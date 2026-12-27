// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassPopupTouchReleaseTest {

    @Test
    fun glassTransformPopupReleasesTouchesDuringExitAndUnmountsBeforeSpringTail() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(false)
        var backgroundClicks = 0
        var dismissCalls = 0
        var itemClicks = 0

        setContent {
            DialogTestHost {
                val anchor = rememberGlassPopupAnchor()
                Box(Modifier.size(600.dp)) {
                    Box(
                        Modifier
                            .offset(16.dp, 16.dp)
                            .size(44.dp)
                            .glassPopupAnchor(anchor, cornerRadius = 22.dp),
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(80.dp)
                            .testTag("under")
                            .clickable { backgroundClicks++ },
                    )
                    GlassTransformPopup(
                        show = show.value,
                        onDismissRequest = {
                            dismissCalls++
                            show.value = false
                        },
                        anchor = anchor,
                        backdrop = null,
                        anchorContent = {},
                        modifier = Modifier.testTag("popup"),
                    ) {
                        GlassPopupItem(
                            text = "Item",
                            onClick = {
                                itemClicks++
                                show.value = false
                            },
                        )
                    }
                }
            }
        }

        runOnIdle { show.value = true }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val target = onNodeWithTag("under").fetchSemanticsNode().boundsInRoot.center
        val itemCenter = onNodeWithText("Item").fetchSemanticsNode().boundsInRoot.center

        // Outside tap while open dismisses without reaching underlying content.
        onRoot().performTouchInput { click(target) }
        waitForIdle()
        assertEquals(false, show.value)
        assertEquals(1, dismissCalls)
        assertEquals(0, backgroundClicks)

        // During exit animation, underlying touches pass through and closing rows stay inert.
        mainClock.advanceTimeBy(64)
        waitForIdle()
        onNodeWithTag("popup").assertExists()
        onRoot().performTouchInput { click(itemCenter) }
        waitForIdle()
        assertEquals(0, itemClicks)
        onRoot().performTouchInput { click(target) }
        waitForIdle()
        assertEquals(1, backgroundClicks)
        assertEquals(1, dismissCalls)

        // Bounds/center cross TRANSFORM_VISIBILITY_THRESHOLD around ~252ms, well before ~524ms spring tail.
        mainClock.advanceTimeBy(240)
        waitForIdle()
        onNodeWithTag("popup").assertDoesNotExist()
        onRoot().performTouchInput { click(target) }
        assertEquals(2, backgroundClicks)
    }

    @Test
    fun glassTransformPopupAnchorCanBeTappedMidExitToReopen() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(false)
        var anchorClicks = 0
        var itemClicks = 0
        var dismissCalls = 0
        lateinit var anchorRef: GlassPopupAnchor

        setContent {
            DialogTestHost {
                val anchor = rememberGlassPopupAnchor()
                anchorRef = anchor
                Box(Modifier.size(600.dp)) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .offset((-24).dp, (-24).dp)
                            .size(44.dp)
                            .glassPopupAnchor(anchor, cornerRadius = 22.dp)
                            .testTag("anchor")
                            .clickable {
                                anchorClicks++
                                show.value = !show.value
                            },
                    )
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .offset(24.dp, 24.dp)
                            .size(80.dp)
                            .testTag("outside"),
                    )
                    GlassTransformPopup(
                        show = show.value,
                        onDismissRequest = {
                            dismissCalls++
                            show.value = false
                        },
                        anchor = anchor,
                        backdrop = null,
                        anchorContent = {},
                        modifier = Modifier.testTag("popup"),
                    ) {
                        GlassPopupItem(
                            text = "Item 1",
                            onClick = {
                                itemClicks++
                                show.value = false
                            },
                        )
                        GlassPopupItem(
                            text = "Item 2",
                            onClick = {
                                itemClicks++
                                show.value = false
                            },
                        )
                    }
                }
            }
        }

        val anchorCenter = onNodeWithTag("anchor").fetchSemanticsNode().boundsInRoot.center
        val outsideCenter = onNodeWithTag("outside").fetchSemanticsNode().boundsInRoot.center

        // Open via anchor button.
        onRoot().performTouchInput { click(anchorCenter) }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(true, show.value)
        assertEquals(1, anchorClicks)

        // Dismiss via outside tap.
        onRoot().performTouchInput { click(outsideCenter) }
        waitForIdle()
        assertEquals(false, show.value)
        assertEquals(1, dismissCalls)

        // 120ms into the closing animation (panel still shrinking onto anchor), tap anchor again.
        mainClock.advanceTimeBy(120)
        waitForIdle()
        onNodeWithTag("popup").assertExists()
        onRoot().performTouchInput { click(anchorCenter) }
        waitForIdle()

        assertEquals(2, anchorClicks)
        assertEquals(true, show.value)
        assertEquals(0, itemClicks)
        assertEquals(1, dismissCalls)

        // Popup smoothly reopens and becomes interactive again.
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertTrue(anchorRef.contentHidden)
        assertEquals(0f, anchorRef.reboundBounds.value)
        onNodeWithText("Item 1").performTouchInput { click() }
        waitForIdle()
        assertEquals(1, itemClicks)
        assertEquals(false, show.value)
    }
}
