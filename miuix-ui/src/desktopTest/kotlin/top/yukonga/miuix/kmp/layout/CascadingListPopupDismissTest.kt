// Copyright 2027, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowCascadingListPopup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CascadingListPopupDismissTest {
    @Test
    fun overlayOutsideTapHonorsBothPolicies() {
        for (dismissAll in listOf(false, true)) checkDismissal(window = false, dismissAll = dismissAll)
    }

    @Test
    fun windowOutsideTapHonorsBothPolicies() {
        for (dismissAll in listOf(false, true)) checkDismissal(window = true, dismissAll = dismissAll)
    }

    @Test
    fun overlayBackHonorsBothPolicies() {
        for (dismissAll in listOf(false, true)) checkDismissal(window = false, dismissAll = dismissAll, back = true)
    }

    @Test
    fun windowBackHonorsBothPolicies() {
        for (dismissAll in listOf(false, true)) checkDismissal(window = true, dismissAll = dismissAll, back = true)
    }

    @Test
    fun overlayUsesLatestPolicyWhileSubmenuIsOpen() {
        for (dismissAll in listOf(false, true)) {
            for (back in listOf(false, true)) {
                checkDismissal(window = false, dismissAll = dismissAll, back = back, updatePolicy = true)
            }
        }
    }

    @Test
    fun windowUsesLatestPolicyWhileSubmenuIsOpen() {
        for (dismissAll in listOf(false, true)) {
            for (back in listOf(false, true)) {
                checkDismissal(window = true, dismissAll = dismissAll, back = back, updatePolicy = true)
            }
        }
    }

    @Test
    fun overlayPredictiveBackFollowsPolicyAndRestoresOnCancel() {
        for (dismissAll in listOf(false, true)) checkDismissal(window = false, dismissAll = dismissAll, back = true, cancelFirst = true)
    }

    @Test
    fun windowPredictiveBackFollowsPolicyAndRestoresOnCancel() {
        for (dismissAll in listOf(false, true)) checkDismissal(window = true, dismissAll = dismissAll, back = true, cancelFirst = true)
    }

    @Test
    fun overlayPrimaryTapStillCollapsesSubmenu() = checkDismissal(window = false, dismissAll = true, primaryTap = true)

    @Test
    fun windowPrimaryTapStillCollapsesSubmenu() = checkDismissal(window = true, dismissAll = true, primaryTap = true)

    @Test
    fun overlayCancellationRestoresMenusAfterPolicyChangesDuringGesture() {
        for (policy in listOf(false, true)) {
            checkDismissal(window = false, dismissAll = policy, back = true, cancelFirst = true, updateDuringGesture = true)
        }
    }

    @Test
    fun windowCancellationRestoresMenusAfterPolicyChangesDuringGesture() {
        for (policy in listOf(false, true)) {
            checkDismissal(window = true, dismissAll = policy, back = true, cancelFirst = true, updateDuringGesture = true)
        }
    }

    @Test
    fun overlayBackCompletionUsesPolicyChangedDuringGesture() {
        for (policy in listOf(false, true)) {
            checkDismissal(window = false, dismissAll = policy, back = true, updateDuringGesture = true)
        }
    }

    @Test
    fun windowBackCompletionUsesPolicyChangedDuringGesture() {
        for (policy in listOf(false, true)) {
            checkDismissal(window = true, dismissAll = policy, back = true, updateDuringGesture = true)
        }
    }

    private fun checkDismissal(
        window: Boolean,
        dismissAll: Boolean,
        back: Boolean = false,
        updatePolicy: Boolean = false,
        cancelFirst: Boolean = false,
        primaryTap: Boolean = false,
        updateDuringGesture: Boolean = false,
    ) = runComposeUiTest {
        mainClock.autoAdvance = false
        val dispatcher = NavigationEventDispatcher()
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = dispatcher
        }
        val input = DirectNavigationEventInput()
        dispatcher.addInput(input)
        val show = mutableStateOf(false)
        val policy = mutableStateOf(if (updatePolicy || (updateDuringGesture && !cancelFirst)) !dismissAll else dismissAll)
        var dismissals = 0
        var backgroundClicks = 0
        val entries = listOf(
            DropdownEntry(
                items = listOf(
                    DropdownItem(text = "Primary only"),
                    DropdownItem(text = "Submenu", children = listOf(DropdownItem(text = "Child"))),
                ),
            ),
        )

        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                MiuixTheme {
                    Scaffold {
                        Box(Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .offset((-24).dp, 24.dp)
                                    .size(64.dp)
                                    .testTag("anchor")
                                    .clickable { show.value = true },
                            ) {
                                val onDismiss = {
                                    dismissals++
                                    show.value = false
                                }
                                if (window) {
                                    if (!dismissAll && !updatePolicy && !updateDuringGesture) {
                                        WindowCascadingListPopup(
                                            show = show.value,
                                            entries = entries,
                                            onDismissRequest = onDismiss,
                                            popupModifier = Modifier.testTag("cascade"),
                                        )
                                    } else {
                                        WindowCascadingListPopup(
                                            show = show.value,
                                            entries = entries,
                                            onDismissRequest = onDismiss,
                                            surface = null,
                                            popupModifier = Modifier.testTag("cascade"),
                                            dismissAllOnBackOrOutside = policy.value,
                                        )
                                    }
                                } else {
                                    if (!dismissAll && !updatePolicy && !updateDuringGesture) {
                                        OverlayCascadingListPopup(
                                            show = show.value,
                                            entries = entries,
                                            onDismissRequest = onDismiss,
                                            popupModifier = Modifier.testTag("cascade"),
                                        )
                                    } else {
                                        OverlayCascadingListPopup(
                                            show = show.value,
                                            entries = entries,
                                            onDismissRequest = onDismiss,
                                            surface = null,
                                            popupModifier = Modifier.testTag("cascade"),
                                            dismissAllOnBackOrOutside = policy.value,
                                        )
                                    }
                                }
                            }
                            Box(
                                Modifier
                                    .align(Alignment.BottomStart)
                                    .size(80.dp)
                                    .testTag("background")
                                    .clickable { backgroundClicks++ },
                            )
                        }
                    }
                }
            }
        }

        onNodeWithTag("anchor").performClick()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val primaryBeforeExpansion = onNodeWithText("Primary only").fetchSemanticsNode().boundsInRoot
        onNodeWithText("Submenu").performClick()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        onAllNodesWithText("Child").onFirst().assertIsDisplayed()

        if (updatePolicy) {
            runOnIdle { policy.value = dismissAll }
            mainClock.advanceTimeByFrame()
            waitForIdle()
            onAllNodesWithText("Child").onFirst().assertIsDisplayed()
        }

        fun startBack() {
            runOnIdle { input.backStarted(NavigationEvent(progress = 0f)) }
            mainClock.advanceTimeByFrame()
            runOnIdle { input.backProgressed(NavigationEvent(progress = 0.5f)) }
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }

        fun outsideTap() {
            onNodeWithTag("cascade").performTouchInput { click(Offset(16f, height - 16f)) }
        }

        fun dismiss() {
            if (back) {
                startBack()
                if (updateDuringGesture) {
                    runOnIdle { policy.value = dismissAll }
                    mainClock.advanceTimeByFrame()
                    waitForIdle()
                }
                runOnIdle { input.backCompleted() }
            } else {
                outsideTap()
            }
            mainClock.advanceTimeByFrame()
            waitForIdle()
            if (!show.value) {
                onAllNodesWithText("Child", useUnmergedTree = true).assertCountEquals(0)
                onNodeWithText("Primary only", useUnmergedTree = true).assertExists()
            }
            mainClock.advanceTimeBy(1000)
            waitForIdle()
        }

        if (cancelFirst) {
            val expanded = onNodeWithText("Primary only").fetchSemanticsNode().boundsInRoot
            val expandedChild = onAllNodesWithText("Child").onFirst().fetchSemanticsNode().boundsInRoot
            startBack()
            val preview = onNodeWithText("Primary only").fetchSemanticsNode().boundsInRoot
            if (dismissAll) {
                assertTrue(preview.width < expanded.width, "The primary must retreat when dismissing all levels")
            } else {
                assertTrue(preview.width > expanded.width, "The primary must grow back when collapsing only the submenu")
            }
            if (updateDuringGesture) {
                runOnIdle { policy.value = !dismissAll }
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
            runOnIdle { input.backCancelled() }
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            val restored = onNodeWithText("Primary only").fetchSemanticsNode().boundsInRoot
            assertEquals(expanded.left, restored.left, 1f)
            assertEquals(expanded.top, restored.top, 1f)
            assertEquals(expanded.width, restored.width, 1f)
            assertEquals(expanded.height, restored.height, 1f)
            onAllNodesWithText("Child").onFirst().assertIsDisplayed()
            val restoredChild = onAllNodesWithText("Child").onFirst().fetchSemanticsNode().boundsInRoot
            assertEquals(expandedChild.left, restoredChild.left, 1f)
            assertEquals(expandedChild.top, restoredChild.top, 1f)
            assertEquals(expandedChild.width, restoredChild.width, 1f)
            assertEquals(expandedChild.height, restoredChild.height, 1f)
            assertEquals(0, dismissals)
            assertTrue(show.value)
            if (updateDuringGesture) {
                runOnIdle { policy.value = dismissAll }
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
        }

        if (primaryTap) {
            val primaryCenter = onNodeWithText("Primary only").fetchSemanticsNode().boundsInRoot.center
            val hostOrigin = onNodeWithTag("cascade").fetchSemanticsNode().boundsInRoot.topLeft
            onNodeWithTag("cascade").performTouchInput { click(primaryCenter - hostOrigin) }
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            onAllNodesWithText("Child").assertCountEquals(0)
            onNodeWithText("Primary only").assertIsDisplayed()
            assertEquals(0, dismissals)
            assertTrue(show.value)
        } else {
            dismiss()
            onAllNodesWithText("Child").assertCountEquals(0)
            assertEquals(0, backgroundClicks, "Dismissal must consume the outside tap")
            if (!dismissAll) {
                assertTrue(show.value)
                assertEquals(0, dismissals)
                onNodeWithText("Primary only").assertIsDisplayed()
                if (updateDuringGesture) {
                    val recovered = onNodeWithText("Primary only").fetchSemanticsNode().boundsInRoot
                    assertEquals(primaryBeforeExpansion.left, recovered.left, 1f)
                    assertEquals(primaryBeforeExpansion.top, recovered.top, 1f)
                    assertEquals(primaryBeforeExpansion.width, recovered.width, 1f)
                    assertEquals(primaryBeforeExpansion.height, recovered.height, 1f)
                }
                dismiss()
            }
        }

        if (primaryTap) dismiss()
        assertEquals(false, show.value)
        assertEquals(1, dismissals)
        onNodeWithText("Primary only").assertDoesNotExist()
        onNodeWithTag("background").performTouchInput { click() }
        assertEquals(1, backgroundClicks)
        assertEquals(1, dismissals)
    }
}
