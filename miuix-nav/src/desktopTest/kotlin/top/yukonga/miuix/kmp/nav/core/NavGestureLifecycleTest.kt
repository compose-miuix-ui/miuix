// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import kotlin.test.Test
import kotlin.test.assertEquals

private data object GestureRouteA : NavKey

private data object GestureRouteB : NavKey

/**
 * End-to-end check of the gesture lifecycle cap: while an interactive swipe-back owns the float,
 * the top entry must be held at STARTED (no RESUMED<->STARTED flapping when the finger hovers
 * around the midpoint), and must return to RESUMED once the cancelled gesture settles back.
 */
@OptIn(ExperimentalTestApi::class)
class NavGestureLifecycleTest {

    @Test
    fun consumedReleasePastCommitThreshold_keepsStackAndAllowsNextSwipe() = runComposeUiTest {
        val backStack = navBackStackOf(GestureRouteA, GestureRouteB)
        var consumeRelease = true
        setContent {
            NavDisplay(
                backStack = backStack,
                effects = NavDisplayEffects.None,
                modifier = Modifier.pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (consumeRelease) event.changes.filter { !it.pressed }.forEach { it.consume() }
                        }
                    }
                },
            ) {
                entry<GestureRouteA> { Box(Modifier.fillMaxSize()) { BasicText("page-a") } }
                entry<GestureRouteB>(swipeDismiss = NavSwipeDirection.LeftToRight) {
                    Box(Modifier.fillMaxSize()) { BasicText("page-b") }
                }
            }
        }
        waitForIdle()

        // Android's ACTION_CANCEL becomes an already-consumed release in Compose. Desktop's
        // cancel() does not reproduce that event, so consume a release explicitly to model it.
        onRoot().performTouchInput {
            down(Offset(width * 0.05f, centerY))
            repeat(6) { step ->
                moveTo(Offset(width * (0.05f + 0.12f * (step + 1)), centerY))
            }
            up()
        }
        waitForIdle()
        assertEquals(listOf<NavKey>(GestureRouteA, GestureRouteB), backStack.toList())

        // Cancellation must also leave the recognizer usable for a normal release.
        runOnIdle { consumeRelease = false }
        onRoot().performTouchInput {
            down(Offset(width * 0.05f, centerY))
            repeat(6) { step ->
                moveTo(Offset(width * (0.05f + 0.12f * (step + 1)), centerY))
            }
            up()
        }
        waitForIdle()
        assertEquals(listOf<NavKey>(GestureRouteA), backStack.toList())
    }

    @Test
    fun topEntryHeldAtStartedWhileSwipeGestureActive() = runComposeUiTest {
        val backStack = navBackStackOf(GestureRouteA, GestureRouteB)
        var topLifecycle: Lifecycle? = null
        setContent {
            NavDisplay(backStack = backStack, effects = NavDisplayEffects.None) {
                // Full-size pages so the display container (sized by its content) covers the
                // window and the injected pointer events actually hit the swipe recognizer.
                entry<GestureRouteA> { Box(Modifier.fillMaxSize()) { BasicText("page-a") } }
                entry<GestureRouteB>(swipeDismiss = NavSwipeDirection.LeftToRight) {
                    topLifecycle = LocalLifecycleOwner.current.lifecycle
                    Box(Modifier.fillMaxSize()) { BasicText("page-b") }
                }
            }
        }
        waitForIdle()
        assertEquals(Lifecycle.State.RESUMED, checkNotNull(topLifecycle).currentState, "settled top must be RESUMED")

        // Drag right past touch slop and hold the finger mid-gesture (~30% progress, below the
        // 0.5 commit threshold). The trailing stationary moves decay the tracked velocity so the
        // later release resolves as a cancel, not a velocity commit.
        onRoot().performTouchInput {
            down(Offset(width * 0.05f, centerY))
            repeat(6) { step ->
                moveTo(Offset(width * (0.05f + 0.05f * (step + 1)), centerY))
            }
            repeat(5) { moveTo(Offset(width * 0.35f, centerY), delayMillis = 100) }
        }
        waitForIdle()
        assertEquals(
            Lifecycle.State.STARTED,
            checkNotNull(topLifecycle).currentState,
            "top entry must be capped at STARTED while the gesture is active",
        )

        // Release below both commit thresholds: the gesture cancels, settles back, and the top
        // entry is promoted back to RESUMED exactly once.
        onRoot().performTouchInput { up() }
        waitForIdle()
        assertEquals(
            Lifecycle.State.RESUMED,
            checkNotNull(topLifecycle).currentState,
            "cancelled gesture must restore the settled top to RESUMED",
        )
    }

    @Test
    fun cancelledSwipePastHalfway_neverResumesCoveredEntry() = runComposeUiTest {
        val backStack = navBackStackOf(GestureRouteA, GestureRouteB)
        val events = mutableListOf<String>()
        var recordEvents = false

        setContent {
            NavDisplay(backStack = backStack, effects = NavDisplayEffects.None) {
                entry<GestureRouteA> {
                    val lifecycle = LocalLifecycleOwner.current.lifecycle
                    DisposableEffect(lifecycle) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (recordEvents) events += "A:$event"
                        }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }
                    Box(Modifier.fillMaxSize()) { BasicText("page-a") }
                }
                entry<GestureRouteB>(swipeDismiss = NavSwipeDirection.LeftToRight) {
                    val lifecycle = LocalLifecycleOwner.current.lifecycle
                    DisposableEffect(lifecycle) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (recordEvents) events += "B:$event"
                        }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }
                    Box(Modifier.fillMaxSize()) { BasicText("page-b") }
                }
            }
        }
        waitForIdle()
        runOnIdle { recordEvents = true }

        // Swipe right well past the 0.5 midpoint (~77% progress) and hold so composition settles
        // while the covered entry's relative depth sits below 0.5 (d ≈ 0.23).
        onRoot().performTouchInput {
            down(Offset(width * 0.05f, centerY))
            repeat(6) { step ->
                moveTo(Offset(width * (0.05f + 0.12f * (step + 1)), centerY))
            }
        }
        waitForIdle()
        assertEquals(listOf("B:ON_PAUSE"), events)

        // Bring the finger back slightly while still past the midpoint (progress ≈ 0.65 > 0.5)
        // with a strong return velocity so release classifies as cancel and springs back across d = 0.5.
        events.clear()
        onRoot().performTouchInput {
            moveTo(Offset(width * 0.72f, centerY), delayMillis = 8)
            moveTo(Offset(width * 0.65f, centerY), delayMillis = 8)
            up()
        }
        waitForIdle()

        assertEquals(listOf<NavKey>(GestureRouteA, GestureRouteB), backStack.toList())
        assertEquals(
            listOf("B:ON_RESUME"),
            events,
            "covered entry must never receive ON_RESUME/ON_PAUSE during a cancelled swipe spring-back",
        )
    }

    @Test
    fun cancelledPredictiveBackPastHalfway_neverResumesCoveredEntry() = runComposeUiTest {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
            val input = DirectNavigationEventInput().also { navigationEventDispatcher.addInput(it) }
        }
        val backStack = navBackStackOf(GestureRouteA, GestureRouteB)
        val events = mutableListOf<String>()
        var recordEvents = false

        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                NavDisplay(backStack = backStack, effects = NavDisplayEffects.None) {
                    entry<GestureRouteA> {
                        val lifecycle = LocalLifecycleOwner.current.lifecycle
                        DisposableEffect(lifecycle) {
                            val observer = LifecycleEventObserver { _, event ->
                                if (recordEvents) events += "A:$event"
                            }
                            lifecycle.addObserver(observer)
                            onDispose { lifecycle.removeObserver(observer) }
                        }
                        Box(Modifier.fillMaxSize()) { BasicText("page-a") }
                    }
                    entry<GestureRouteB> {
                        val lifecycle = LocalLifecycleOwner.current.lifecycle
                        DisposableEffect(lifecycle) {
                            val observer = LifecycleEventObserver { _, event ->
                                if (recordEvents) events += "B:$event"
                            }
                            lifecycle.addObserver(observer)
                            onDispose { lifecycle.removeObserver(observer) }
                        }
                        Box(Modifier.fillMaxSize()) { BasicText("page-b") }
                    }
                }
            }
        }
        waitForIdle()
        runOnIdle { recordEvents = true }

        runOnIdle {
            owner.input.backStarted(NavigationEvent(progress = 0f))
            owner.input.backProgressed(NavigationEvent(progress = 0.75f))
        }
        waitForIdle()
        assertEquals(listOf("B:ON_PAUSE"), events)

        events.clear()
        runOnIdle { owner.input.backCancelled() }
        waitForIdle()

        assertEquals(listOf<NavKey>(GestureRouteA, GestureRouteB), backStack.toList())
        assertEquals(
            listOf("B:ON_RESUME"),
            events,
            "covered entry must never receive ON_RESUME/ON_PAUSE during a cancelled predictive-back spring-back",
        )
    }
}
