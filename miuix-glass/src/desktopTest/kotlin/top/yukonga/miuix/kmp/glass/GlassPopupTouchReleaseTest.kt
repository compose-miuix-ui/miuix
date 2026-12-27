// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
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
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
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

    @Test
    fun customClickableRowsDoNotRetriggerDuringExitAcrossGlassPopups() = runComposeUiTest {
        mainClock.autoAdvance = false
        val variant = mutableIntStateOf(0)
        val show = mutableStateOf(false)
        val stacked = mutableStateOf(false)
        var customRowClicks = 0
        var underlyingClicks = 0
        val fixedAnchor = Rect(40f, 40f, 240f, 88f)

        setContent {
            DialogTestHost {
                val anchor = rememberGlassPopupAnchor()
                Box(Modifier.size(600.dp)) {
                    Box(
                        Modifier
                            .size(600.dp)
                            .testTag("underlying")
                            .clickable { underlyingClicks++ },
                    )
                    Box(
                        Modifier
                            .offset(40.dp, 40.dp)
                            .size(44.dp)
                            .glassPopupAnchor(anchor, cornerRadius = 22.dp),
                    )
                    when (variant.intValue) {
                        0 -> GlassTransformPopup(
                            show = show.value,
                            onDismissRequest = { show.value = false },
                            anchor = anchor,
                            backdrop = null,
                            anchorContent = {},
                            stacked = stacked.value,
                            modifier = Modifier.testTag("popup"),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("customRow")
                                    .clickable {
                                        customRowClicks++
                                        show.value = false
                                    },
                            )
                        }

                        1 -> GlassSecondaryPopup(
                            show = show.value,
                            onDismissRequest = { show.value = false },
                            anchorBounds = fixedAnchor,
                            backdrop = null,
                            modifier = Modifier.testTag("popup"),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("customRow")
                                    .clickable {
                                        customRowClicks++
                                        show.value = false
                                    },
                            )
                        }

                        2 -> GlassDropdownPopup(
                            show = show.value,
                            onDismissRequest = { show.value = false },
                            anchorBounds = fixedAnchor,
                            backdrop = null,
                            modifier = Modifier.testTag("popup"),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("customRow")
                                    .clickable {
                                        customRowClicks++
                                        show.value = false
                                    },
                            )
                        }

                        else -> GlassPopup(
                            show = show.value,
                            onDismissRequest = { show.value = false },
                            anchorBounds = fixedAnchor,
                            backdrop = null,
                            modifier = Modifier.testTag("popup"),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("customRow")
                                    .clickable {
                                        customRowClicks++
                                        show.value = false
                                    },
                            )
                        }
                    }
                }
            }
        }

        // Verify stacked GlassTransformPopup ignores custom clickable row taps without passing through.
        runOnIdle {
            variant.intValue = 0
            show.value = true
            stacked.value = true
        }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val popupCenter = onNodeWithTag("popup").fetchSemanticsNode().boundsInRoot.center
        onRoot().performTouchInput { click(popupCenter) }
        waitForIdle()
        assertEquals(0, customRowClicks)
        assertEquals(0, underlyingClicks)
        runOnIdle {
            stacked.value = false
            show.value = false
        }
        mainClock.advanceTimeBy(1000)
        waitForIdle()

        // Verify all 4 glass popup variants: click custom row to close, click same spot 48ms later -> 1 trigger.
        for (v in 0..3) {
            customRowClicks = 0
            underlyingClicks = 0
            runOnIdle {
                variant.intValue = v
                show.value = true
            }
            mainClock.advanceTimeBy(1000)
            waitForIdle()

            val rowCenter = onNodeWithTag("customRow").fetchSemanticsNode().boundsInRoot.center
            onRoot().performTouchInput { click(rowCenter) }
            waitForIdle()
            assertEquals(1, customRowClicks, "Custom row should trigger once on variant $v")
            assertEquals(false, show.value)

            mainClock.advanceTimeBy(48)
            waitForIdle()
            onNodeWithTag("popup").assertExists()

            onRoot().performTouchInput { click(rowCenter) }
            waitForIdle()
            assertEquals(1, customRowClicks, "Closing custom row must not retrigger at 48ms on variant $v")
            assertEquals(1, underlyingClicks, "Second tap during exit should pass through to underlying content on variant $v")

            mainClock.advanceTimeBy(1000)
            waitForIdle()
        }
    }

    @Test
    fun scrollableGlassPopupRetainsContentAndScrollBarDuringExitWhileReleasingTouches() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(true)
        var underlyingClicks = 0
        val anchor = Rect(40f, 40f, 240f, 80f)

        setContent {
            DialogTestHost {
                MiuixTheme(
                    colors = lightColorScheme(
                        background = Color.White,
                        surfaceContainer = Color.White,
                        onSurface = Color.Red,
                    ),
                ) {
                    Box(Modifier.size(400.dp).background(Color.White)) {
                        Box(
                            Modifier
                                .size(400.dp)
                                .clickable { underlyingClicks++ },
                        )
                        GlassPopup(
                            show = show.value,
                            onDismissRequest = { show.value = false },
                            anchorBounds = anchor,
                            backdrop = null,
                            sizing = GlassPopupSizing(minWidth = 200.dp, maxWidth = 200.dp, maxHeight = 160.dp),
                            visuals = GlassPopupDefaults.visuals(
                                stroke = null,
                                shadow = null,
                                containerColor = Color.White,
                            ),
                            modifier = Modifier.testTag("popup"),
                        ) {
                            repeat(12) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(end = 20.dp)
                                        .height(36.dp)
                                        .background(Color.Blue),
                                )
                            }
                        }
                    }
                }
            }
        }

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val openBounds = onNodeWithTag("popup").fetchSemanticsNode().boundsInRoot

        runOnIdle { show.value = false }
        mainClock.advanceTimeBy(32)
        waitForIdle()
        onNodeWithTag("popup").assertExists()

        // Capture root pixels mid-exit: both foreground (blue) and scrollbar thumb (red) must still render.
        val pixels = onRoot().captureToImage().toPixelMap()
        var foundForegroundBlue = false
        var foundScrollBarRed = false
        val minX = openBounds.left.toInt().coerceAtLeast(0)
        val maxX = openBounds.right.toInt().coerceAtMost(pixels.width - 1)
        val minY = openBounds.top.toInt().coerceAtLeast(0)
        val maxY = openBounds.bottom.toInt().coerceAtMost(pixels.height - 1)
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                val c = pixels[x, y]
                if (c.blue > c.red + 0.15f) foundForegroundBlue = true
                if (c.red > c.blue + 0.05f && c.red > c.green + 0.05f) foundScrollBarRed = true
            }
        }
        assertTrue(foundForegroundBlue, "Closing popup foreground must remain visible during exit")
        assertTrue(foundScrollBarRed, "Closing popup scrollbar must fade out with panel instead of disappearing")

        // Even with verticalScroll and verticalScrollBar still mounted, touches pass straight through.
        onRoot().performTouchInput { click(openBounds.center) }
        waitForIdle()
        assertEquals(1, underlyingClicks)
    }

    @Test
    fun closingGlassPopupKeepsScrollOffsetAndContentState() = runComposeUiTest {
        mainClock.autoAdvance = false
        val show = mutableStateOf(true)
        var disposals = 0
        var rowY = 0f

        setContent {
            DialogTestHost {
                Box(Modifier.size(400.dp)) {
                    GlassPopup(
                        show = show.value,
                        onDismissRequest = { show.value = false },
                        anchorBounds = Rect(40f, 40f, 240f, 80f),
                        backdrop = null,
                        sizing = GlassPopupSizing(minWidth = 200.dp, maxWidth = 200.dp, maxHeight = 160.dp),
                        modifier = Modifier.testTag("popup"),
                    ) {
                        DisposableEffect(Unit) { onDispose { disposals++ } }
                        repeat(12) { index ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .testTag(if (index == 2) "dragRow" else "row$index")
                                    .onGloballyPositioned { if (index == 0) rowY = it.positionInRoot().y },
                            )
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
