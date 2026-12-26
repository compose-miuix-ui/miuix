// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class OverlaySharedTransitionTest {

    @Test
    fun overlayDialogWithoutSharedElementsHasZeroParticipants() = runComposeUiTest {
        var show by mutableStateOf(false)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            MiuixTheme {
                Scaffold(modifier = Modifier.size(360.dp, 640.dp)) { padding ->
                    coordinator = LocalSharedTransitionCoordinator.current
                    Box(Modifier.fillMaxSize().padding(padding))
                    OverlayDialog(
                        show = show,
                        title = "Plain",
                        onDismissRequest = { show = false },
                    ) {
                        Box(Modifier.size(80.dp).background(Color.Blue))
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertFalse(state.hasAnyParticipants())
        assertTrue(state.activeSessions.isEmpty())

        show = true
        waitForIdle()
        assertFalse(state.hasAnyParticipants())
        assertTrue(state.activeSessions.isEmpty())
    }

    @Test
    fun overlayDialogFliesSharedElementOnOpenAndCloseAcrossSmallAndLargeScreens() = runComposeUiTest {
        for (largeScreen in listOf(false, true)) {
            var show by mutableStateOf(false)
            var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    MiuixTheme {
                        Scaffold(modifier = Modifier.size(360.dp, 640.dp)) { padding ->
                            coordinator = LocalSharedTransitionCoordinator.current
                            Box(Modifier.fillMaxSize().padding(padding)) {
                                Box(
                                    Modifier
                                        .offset(x = 24.dp, y = 40.dp)
                                        .size(64.dp)
                                        .sharedElement(key = "hero-dialog")
                                        .background(Color.Red),
                                )
                            }
                            OverlayDialog(
                                show = show,
                                largeScreen = largeScreen,
                                onDismissRequest = { show = false },
                            ) {
                                Box(
                                    Modifier
                                        .size(120.dp)
                                        .sharedElement(key = "hero-dialog")
                                        .background(Color.Blue),
                                )
                            }
                        }
                    }
                }
            }
            waitForIdle()
            val state = assertNotNull(coordinator)
            assertTrue(state.hasAnyParticipants())
            assertNull(state.activeBoundary)

            mainClock.autoAdvance = false
            runOnIdle { show = true }
            mainClock.advanceTimeBy(80)
            waitForIdle()

            val openBoundary = assertNotNull(
                state.activeBoundary,
                "Expected active shared session during OverlayDialog open (largeScreen=$largeScreen)",
            )
            val openFlights = state.resolveFlights(IntSize(360, 640), openBoundary)
            assertEquals(1, openFlights.size)
            val targetBounds = assertNotNull(openFlights.single().upperHandle.boundsInHost)
            // Resting bounds inside centered/bottom dialog must be well below the top-start trigger.
            assertTrue(targetBounds.top > 100f, "Expected resting dialog bounds in host space, got $targetBounds")
            // Overlay draw pass must complete cleanly without exceptions.
            onRoot().captureToImage()

            // Settle open: session clears and layers are reclaimed, while the lower source card stays
            // hidden behind the translucent dialog so the element does not appear duplicated.
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertNull(state.activeBoundary)
            val settledPixels = onRoot().captureToImage().toPixelMap()
            val triggerCenter = settledPixels[56, 72]
            assertTrue(
                triggerCenter.red - triggerCenter.green < 0.05f && triggerCenter.red - triggerCenter.blue < 0.05f,
                "Expected lower source trigger to stay hidden (neutral dimmed surface) while OverlayDialog is open (largeScreen=$largeScreen), got $triggerCenter",
            )

            // Dismiss: shared flight activates again in reverse and resolves active flight frames.
            runOnIdle { show = false }
            val dismissSamples = mutableListOf<Float>()
            repeat(12) {
                mainClock.advanceTimeBy(16)
                waitForIdle()
                state.activeSession?.let { session ->
                    val flights = state.resolveFlights(IntSize(360, 640), session.boundary, session.allowFrozenFallback)
                    if (flights.isNotEmpty()) {
                        dismissSamples.add(session.progressProvider())
                    }
                }
            }
            assertTrue(
                dismissSamples.size >= 2 && dismissSamples.first() > dismissSamples.last(),
                "Expected reverse progress samples during OverlayDialog close (largeScreen=$largeScreen), got $dismissSamples",
            )
            onRoot().captureToImage()

            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertNull(state.activeBoundary)
            // After dismissal finishes, the lower source trigger reappears cleanly in place.
            val closedPixels = onRoot().captureToImage().toPixelMap()
            val restoredTrigger = closedPixels[56, 72]
            assertTrue(
                restoredTrigger.red > 0.8f && restoredTrigger.blue < 0.2f,
                "Expected lower source trigger to reappear after OverlayDialog closes (largeScreen=$largeScreen), got $restoredTrigger",
            )
            mainClock.autoAdvance = true
        }
    }

    @Test
    fun overlayBottomSheetFliesSharedBoundsOnOpenAndClose() = runComposeUiTest {
        var show by mutableStateOf(false)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme {
                    Scaffold(modifier = Modifier.size(360.dp, 640.dp)) { padding ->
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().padding(padding)) {
                            Box(
                                Modifier
                                    .offset(x = 24.dp, y = 40.dp)
                                    .size(100.dp, 60.dp)
                                    .sharedBounds(key = "sheet-card", containerColor = Color.Red)
                                    .background(Color.Red),
                            )
                        }
                        OverlayBottomSheet(
                            show = show,
                            onDismissRequest = { show = false },
                        ) {
                            Box(
                                Modifier
                                    .size(240.dp, 140.dp)
                                    .sharedBounds(key = "sheet-card", containerColor = Color.Green)
                                    .background(Color.Green),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertTrue(state.hasAnyParticipants())
        assertNull(state.activeBoundary)

        mainClock.autoAdvance = false
        runOnIdle { show = true }
        mainClock.advanceTimeBy(80)
        waitForIdle()

        val boundary = assertNotNull(state.activeBoundary, "Expected active shared session during OverlayBottomSheet open")
        val flights = state.resolveFlights(IntSize(360, 640), boundary)
        assertEquals(1, flights.size)
        val targetBounds = assertNotNull(flights.single().upperHandle.boundsInHost)
        assertTrue(targetBounds.top > 200f, "Expected resting bottom sheet bounds near bottom, got $targetBounds")
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1200)
        waitForIdle()
        assertNull(state.activeBoundary)

        runOnIdle { show = false }
        val dismissSamples = mutableListOf<Float>()
        repeat(20) {
            mainClock.advanceTimeBy(16)
            waitForIdle()
            state.activeSession?.let { session ->
                val sheetFlights = state.resolveFlights(IntSize(360, 640), session.boundary, session.allowFrozenFallback)
                if (sheetFlights.isNotEmpty()) {
                    dismissSamples.add(session.progressProvider())
                }
            }
        }
        assertTrue(
            dismissSamples.size >= 2 && dismissSamples.first() > dismissSamples.last() && dismissSamples.last() < 0.35f,
            "Expected OverlayBottomSheet reverse progress to traverse smoothly toward 0f, got $dismissSamples",
        )
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1200)
        waitForIdle()
        assertNull(state.activeBoundary)
        mainClock.autoAdvance = true
    }

    @Test
    fun overlayDialogPredictiveBackFromSettledStateActivatesSharedSession() = runComposeUiTest {
        val dispatcher = NavigationEventDispatcher()
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = dispatcher
        }
        val input = DirectNavigationEventInput()
        dispatcher.addInput(input)

        var show by mutableStateOf(false)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalNavigationEventDispatcherOwner provides owner,
            ) {
                MiuixTheme {
                    Scaffold(modifier = Modifier.size(360.dp, 640.dp)) { padding ->
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().padding(padding)) {
                            Box(
                                Modifier
                                    .offset(x = 24.dp, y = 40.dp)
                                    .size(64.dp)
                                    .sharedElement(key = "hero-dialog-back")
                                    .background(Color.Red),
                            )
                        }
                        OverlayDialog(
                            show = show,
                            largeScreen = false,
                            onDismissRequest = { show = false },
                        ) {
                            Box(
                                Modifier
                                    .size(120.dp)
                                    .sharedElement(key = "hero-dialog-back")
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }

        // Open and wait until completely settled (session removed, heldBoundary active).
        show = true
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertNull(state.activeSession)

        // Start predictive back without changing `show` or triggering any unrelated recomposition.
        input.backStarted(NavigationEvent(progress = 0f))
        input.backProgressed(NavigationEvent(progress = 0.4f))
        waitForIdle()

        val activeSession = assertNotNull(
            state.activeSession,
            "Predictive back from settled OverlayDialog must activate shared transition session",
        )
        assertEquals(0.6f, activeSession.progressProvider(), absoluteTolerance = 0.05f)
        assertEquals(1, state.resolveFlights(IntSize(360, 640), activeSession.boundary).size)
        onRoot().captureToImage()

        // Cancelling predictive back returns the dialog to rest and clears the active session.
        input.backCancelled()
        waitForIdle()
        assertNull(state.activeSession)
    }

    @Test
    fun overlayBottomSheetPredictiveBackFromSettledStateActivatesSharedSession() = runComposeUiTest {
        val dispatcher = NavigationEventDispatcher()
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = dispatcher
        }
        val input = DirectNavigationEventInput()
        dispatcher.addInput(input)

        var show by mutableStateOf(false)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalNavigationEventDispatcherOwner provides owner,
            ) {
                MiuixTheme {
                    Scaffold(modifier = Modifier.size(360.dp, 640.dp)) { padding ->
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().padding(padding)) {
                            Box(
                                Modifier
                                    .offset(x = 24.dp, y = 40.dp)
                                    .size(100.dp, 60.dp)
                                    .sharedBounds(key = "sheet-back-card", containerColor = Color.Red)
                                    .background(Color.Red),
                            )
                        }
                        OverlayBottomSheet(
                            show = show,
                            onDismissRequest = { show = false },
                        ) {
                            Box(
                                Modifier
                                    .size(240.dp, 140.dp)
                                    .sharedBounds(key = "sheet-back-card", containerColor = Color.Green)
                                    .background(Color.Green),
                            )
                        }
                    }
                }
            }
        }

        // Open and settle completely before starting predictive back.
        show = true
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertNull(state.activeSession)

        input.backStarted(NavigationEvent(progress = 0f))
        input.backProgressed(NavigationEvent(progress = 0.4f))
        waitForIdle()

        val activeSession = assertNotNull(
            state.activeSession,
            "Predictive back from settled OverlayBottomSheet must activate shared transition session",
        )
        assertTrue(
            activeSession.progressProvider() in 0.45f..0.75f,
            "Expected intermediate reverse progress during OverlayBottomSheet predictive back, got ${activeSession.progressProvider()}",
        )
        assertEquals(1, state.resolveFlights(IntSize(360, 640), activeSession.boundary).size)
        onRoot().captureToImage()

        input.backCompleted()
        waitForIdle()
        assertFalse(show)
        assertNull(state.activeSession)
    }
}
