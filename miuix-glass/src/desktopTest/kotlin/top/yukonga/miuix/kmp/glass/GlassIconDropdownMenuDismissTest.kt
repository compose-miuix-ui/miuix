// Copyright 2027, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEvent
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Text
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassIconDropdownMenuDismissTest {
    @Test
    fun defaultOutsideTapCollapsesSubmenuFirst() = checkDismissal(false, omitPolicy = true)

    @Test
    fun singleEntryOutsideTapHonorsBothPolicies() {
        for (policy in listOf(false, true)) checkDismissal(policy)
    }

    @Test
    fun groupedEntryOutsideTapHonorsBothPolicies() {
        for (policy in listOf(false, true)) checkDismissal(policy, grouped = true)
    }

    @Test
    fun systemBackHonorsBothPolicies() {
        for (policy in listOf(false, true)) checkDismissal(policy, back = true)
    }

    @Test
    fun policyUpdatesWhileSubmenuIsOpen() {
        for (policy in listOf(false, true)) {
            for (back in listOf(false, true)) checkDismissal(policy, back = back, updatePolicy = true)
        }
    }

    @Test
    fun primaryMenuTapOnlyCollapsesSubmenu() {
        for (policy in listOf(false, true)) checkDismissal(policy, primaryTap = true)
    }

    @Test
    fun offsetHostHonorsOutsideAndMaskedPrimaryTaps() {
        for (policy in listOf(false, true)) {
            checkDismissal(policy, offsetHost = true)
            checkDismissal(policy, offsetHost = true, primaryTap = true)
        }
    }

    @Test
    fun submenuHeaderOnlyCollapsesSubmenu() {
        for (policy in listOf(false, true)) checkDismissal(policy, headerTap = true)
    }

    @Test
    fun predictiveBackPreviewsPolicyAndRestoresOnCancellation() {
        for (policy in listOf(false, true)) checkDismissal(policy, back = true, cancelFirst = true)
    }

    @Test
    fun selectionDismissalRemainsIndependentOfOutsidePolicy() {
        for (policy in listOf(false, true)) {
            for (collapse in listOf(false, true)) checkDismissal(policy, selection = true, collapseOnSelection = collapse)
        }
    }

    private fun checkDismissal(
        dismissAll: Boolean,
        grouped: Boolean = false,
        back: Boolean = false,
        updatePolicy: Boolean = false,
        primaryTap: Boolean = false,
        headerTap: Boolean = false,
        cancelFirst: Boolean = false,
        selection: Boolean = false,
        collapseOnSelection: Boolean = true,
        omitPolicy: Boolean = false,
        offsetHost: Boolean = false,
    ) = runDesktopComposeUiTest(width = 640, height = 520) {
        mainClock.autoAdvance = false
        val owner = TestNavigationOwner()
        val show = mutableStateOf(false)
        val policy = mutableStateOf(if (updatePolicy) !dismissAll else dismissAll)
        var dismissals = 0
        var backgroundClicks = 0
        var selections = 0
        var primarySelections = 0
        lateinit var anchor: GlassPopupAnchor
        val entry = DropdownEntry(
            items = listOf(
                DropdownItem(text = "Primary only", onClick = { primarySelections++ }),
                DropdownItem(
                    text = "Submenu",
                    children = listOf(DropdownItem(text = "Child", selected = true, onClick = { selections++ })),
                ),
            ),
        )
        setContent {
            DialogTestHost(owner) {
                Box(Modifier.offset(if (offsetHost) 24.dp else 0.dp, if (offsetHost) 32.dp else 0.dp).fillMaxSize().testTag("host")) {
                    Box(
                        Modifier.align(Alignment.BottomStart).size(80.dp)
                            .testTag("background").clickable { backgroundClicks++ },
                    )
                    anchor = rememberGlassPopupAnchor()
                    GlassIconButton(
                        onClick = { show.value = true },
                        modifier = Modifier.offset(540.dp, 24.dp)
                            .glassPopupAnchor(anchor, 20.dp, floating = true).testTag("trigger"),
                    ) { Text("More") }
                    val onDismiss = {
                        dismissals++
                        show.value = false
                    }
                    if (grouped) {
                        GlassIconDropdownMenu(
                            show = show.value,
                            onDismissRequest = onDismiss,
                            anchor = anchor,
                            anchorContent = { Text("More") },
                            entries = listOf(DropdownEntry(listOf(DropdownItem("Group"))), entry),
                            backdrop = null,
                            collapseOnSelection = collapseOnSelection,
                            dismissAllOnBackOrOutside = policy.value,
                        )
                    } else if (omitPolicy) {
                        GlassIconDropdownMenu(
                            show = show.value,
                            onDismissRequest = onDismiss,
                            anchor = anchor,
                            anchorContent = { Text("More") },
                            entry = entry,
                            backdrop = null,
                        )
                    } else {
                        GlassIconDropdownMenu(
                            show = show.value,
                            onDismissRequest = onDismiss,
                            anchor = anchor,
                            anchorContent = { Text("More") },
                            entry = entry,
                            backdrop = null,
                            collapseOnSelection = collapseOnSelection,
                            dismissAllOnBackOrOutside = policy.value,
                        )
                    }
                }
            }
        }
        fun settle() {
            mainClock.advanceTimeBy(1000)
            waitForIdle()
        }
        onNodeWithTag("trigger").performClick()
        settle()
        onNodeWithText("Submenu").performClick()
        settle()
        onNodeWithText("Child").assertIsDisplayed()
        if (updatePolicy) {
            runOnIdle { policy.value = dismissAll }
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }
        fun startBack() {
            runOnIdle { owner.input.backStarted(NavigationEvent(progress = 0f)) }
            mainClock.advanceTimeByFrame()
            runOnIdle { owner.input.backProgressed(NavigationEvent(progress = 0.4f)) }
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }
        fun dismiss() {
            if (back) {
                startBack()
                runOnIdle { owner.input.backCompleted() }
            } else {
                onNodeWithTag("host").performTouchInput { click(Offset(16f, 470f)) }
            }
            mainClock.advanceTimeByFrame()
            waitForIdle()
            if (!show.value) {
                onNodeWithText("Child", useUnmergedTree = true).assertDoesNotExist()
                onNodeWithText("Primary only", useUnmergedTree = true).assertExists()
            }
            settle()
        }
        if (cancelFirst) {
            val primary = anchor.cascadingState!!.primaryBounds
            val child = selectedPixels(onRoot().captureToImage())
            startBack()
            val previewPrimary = anchor.cascadingState!!.primaryBounds
            if (dismissAll) {
                assertTrue(previewPrimary.width < primary.width * 0.9f, "Primary must retreat with the whole menu")
                assertTrue(selectedPixels(onRoot().captureToImage()).width < child.width * 0.9f, "Child must follow the primary toward its button")
            } else {
                assertTrue(previewPrimary.width >= primary.width, "Primary must recover as the submenu collapses")
            }
            runOnIdle { owner.input.backCancelled() }
            settle()
            assertEquals(primary.width, anchor.cascadingState!!.primaryBounds.width, 1f)
            assertEquals(child, selectedPixels(onRoot().captureToImage()), "Cancellation must restore rendered submenu geometry")
            assertTrue(show.value)
            assertEquals(0, dismissals)
            onNodeWithText("Child").assertIsDisplayed()
        }
        if (primaryTap || headerTap) {
            if (headerTap) {
                onAllNodesWithText("Submenu").onLast().performClick()
            } else {
                val center = onNodeWithText("Primary only", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center
                val origin = onNodeWithTag("host").fetchSemanticsNode().boundsInRoot.topLeft
                onNodeWithTag("host").performTouchInput { click(center - origin) }
            }
            settle()
            onNodeWithText("Child").assertDoesNotExist()
            onNodeWithText("Primary only").assertIsDisplayed()
            assertTrue(show.value)
            assertEquals(0, dismissals)
            dismiss()
        } else if (selection) {
            onNodeWithText("Child").performClick()
            settle()
            assertEquals(1, selections)
            if (!collapseOnSelection) {
                assertTrue(show.value)
                assertEquals(0, dismissals)
                onNodeWithText("Child").assertIsDisplayed()
                onAllNodesWithText("Submenu").onLast().performClick()
                settle()
                dismiss()
            }
        } else {
            dismiss()
            onAllNodesWithText("Child").assertCountEquals(0)
            assertEquals(0, backgroundClicks, "Outside tap must be consumed")
            if (!dismissAll) {
                assertTrue(show.value)
                assertEquals(0, dismissals)
                onNodeWithText("Primary only").assertIsDisplayed()
                dismiss()
            }
        }
        assertFalse(show.value)
        assertEquals(0, primarySelections, "Masked primary taps must not activate its item")
        assertEquals(1, dismissals)
        onNodeWithText("Primary only").assertDoesNotExist()
        onNodeWithTag("background").performTouchInput { click() }
        assertEquals(1, backgroundClicks)
        assertEquals(1, dismissals)
    }

    private fun selectedPixels(image: ImageBitmap): Rect {
        val pixels = image.toPixelMap()
        var left = image.width
        var right = -1
        var top = image.height
        var bottom = -1
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                val color = pixels[x, y]
                if (color.blue - color.red > 0.15f && color.blue - color.green > 0.1f) {
                    left = minOf(left, x)
                    right = maxOf(right, x)
                    top = minOf(top, y)
                    bottom = maxOf(bottom, y)
                }
            }
        }
        assertTrue(right >= left, "Selected submenu must remain visible during preview")
        return Rect(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
    }
}
