// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec
import top.yukonga.miuix.kmp.nav.transition.NavTransitionAnchor
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.internal.LocalNavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.navExpandFrame
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.nav.transition.navTransitionSourceContent
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

private data object ExpandRoot : NavKey

private data class ExpandDetail(val id: Int) : NavKey

@OptIn(ExperimentalTestApi::class)
class NavExpandRenderingTest {
    @Test
    fun switchingThePolicyEnablesSourcesAndARealPressSelectsTheRightBinding() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        val preset = mutableStateOf(NavTransitions.MiuixDefault)
        var expansion: NavExpansionState? = null
        setContent {
            NavDisplay(stack, effects = NavDisplayEffects.None, transition = preset.value) {
                entry<ExpandRoot> {
                    expansion = LocalNavExpansionState.current
                    Row {
                        for ((tag, color) in listOf("left" to Color.Red, "right" to Color.Green)) {
                            Box(
                                Modifier.size(80.dp).testTag(tag)
                                    .navTransitionSource(detail, containerColor = color)
                                    .background(color)
                                    .clickable { stack.add(detail) },
                            )
                        }
                    }
                }
                entry<ExpandDetail> { Box(Modifier.fillMaxSize().background(Color.Green)) }
            }
        }
        onNodeWithTag("right").performTouchInput { click() }
        waitForIdle()
        val state = assertNotNull(expansion)
        assertEquals(detail, stack.last())
        assertNull(state.anchorState(detail).value)
        runOnIdle { stack.removeLastOrNull() }
        waitForIdle()

        runOnIdle { preset.value = NavTransitions.Expansion }
        waitForIdle()
        onNodeWithTag("right").performTouchInput { click() }
        waitForIdle()
        val anchor = assertNotNull(state.anchorState(detail).value)
        assertEquals(Color.Green, anchor.containerColor)
        assertNotNull(anchor.source?.layer)
        runOnIdle {
            stack.removeLastOrNull()
            preset.value = NavTransitions.MiuixDefault
        }
        waitForIdle()
        assertNull(state.anchorState(detail).value)
    }

    @Test
    fun coveredSourceStopsDrawingAndAReplacementForTheSameRouteDoesNotBecomeTheLandingTarget() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        val present = mutableStateOf(true)
        val color = mutableStateOf(Color.Green)
        var expansion: NavExpansionState? = null
        var detailScope: LiveNavTransitionScope? = null
        var sourceDraws = 0
        setContent {
            NavDisplay(stack, effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                entry<ExpandRoot> {
                    expansion = LocalNavExpansionState.current
                    Box(Modifier.fillMaxSize()) {
                        if (present.value) {
                            Box(
                                Modifier.size(80.dp)
                                    .navTransitionSource(detail, containerColor = Color.Green, sourceKey = "original")
                                    .drawWithContent {
                                        sourceDraws++
                                        drawRect(color.value)
                                        drawContent()
                                    },
                            )
                        } else {
                            Box(Modifier.padding(start = 120.dp).size(80.dp).navTransitionSource(detail, sourceKey = "replacement").background(Color.Red))
                        }
                    }
                }
                entry<ExpandDetail> {
                    detailScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(detail) }
        waitForIdle()
        val anchor = assertNotNull(assertNotNull(expansion).anchorState(detail).value)
        val original = assertNotNull(anchor.source)
        val drawsAtRest = sourceDraws
        runOnIdle { color.value = Color.Red }
        waitForIdle()
        assertEquals(drawsAtRest, sourceDraws)

        runOnIdle { present.value = false }
        waitForIdle()
        assertFalse(original.hasLivePlacement)
        assertSame(original, anchor.source)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(96)
        waitForIdle()
        runOnIdle {
            val scope = assertNotNull(detailScope)
            assertTrue(scope.isReturningExpansion)
            assertNull(scope.expansionReturnBounds(anchor))
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(ExpandRoot, stack.last())
        assertNull(original.layer)
    }

    @Test
    fun recycledLazyListSourceReturnsWithTheCenteredFadeAndKeepsTheScrollPosition() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        val listState = LazyListState()
        var expansion: NavExpansionState? = null
        var detailScope: LiveNavTransitionScope? = null
        setContent {
            NavDisplay(stack, effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                entry<ExpandRoot> {
                    expansion = LocalNavExpansionState.current
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize().background(Color.Red)) {
                        items(120) { index ->
                            if (index == 0) {
                                Box(
                                    Modifier.size(80.dp).testTag("lazy-source")
                                        .navTransitionSource(detail, containerColor = Color.Green, sourceKey = "lazy-source")
                                        .background(Color.Green)
                                        .clickable { stack.add(detail) },
                                )
                            } else {
                                Spacer(Modifier.height(56.dp))
                            }
                        }
                    }
                }
                entry<ExpandDetail> {
                    detailScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        onNodeWithTag("lazy-source").performTouchInput { click() }
        waitForIdle()
        val anchor = assertNotNull(assertNotNull(expansion).anchorState(detail).value)
        val source = assertNotNull(anchor.source)
        assertTrue(source.hasLivePlacement)

        runOnIdle { listState.requestScrollToItem(100) }
        waitForIdle()
        assertEquals(100, listState.firstVisibleItemIndex)
        assertNull(source.coordinates, "LazyColumn must recycle the actual source node")

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeUntil(400) { assertNotNull(detailScope).relativeDepth <= -0.5f }
        waitForIdle()
        runOnIdle {
            val scope = assertNotNull(detailScope)
            assertTrue(scope.isReturningExpansion)
            assertNull(scope.expansionReturnBounds(anchor))
        }
        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[1, pixels.height / 2])
        assertTrue(pixels[pixels.width / 2, pixels.height / 2].blue > 0f, "the departing page must still be drawn at the center")

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(ExpandRoot, stack.last())
        assertEquals(100, listState.firstVisibleItemIndex)
    }

    @Test
    fun predictiveReturnKeepsCenteredFallbackWhenAClippedSourceBecomesVisibleMidGesture() = runComposeUiTest {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        val input = DirectNavigationEventInput().also { owner.navigationEventDispatcher.addInput(it) }
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        val offscreen = mutableStateOf(false)
        var expansion: NavExpansionState? = null
        var detailScope: LiveNavTransitionScope? = null
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                NavDisplay(stack, effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.size(100.dp).clipToBounds()) {
                                Box(
                                    Modifier.offset(y = if (offscreen.value) 120.dp else 0.dp).size(80.dp)
                                        .navTransitionSource(detail, containerColor = Color.Green)
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                    entry<ExpandDetail> {
                        detailScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                        Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(detail) }
        waitForIdle()
        val anchor = assertNotNull(assertNotNull(expansion).anchorState(detail).value)
        val scope = assertNotNull(detailScope)
        runOnIdle { offscreen.value = true }
        waitForIdle()
        runOnIdle {
            assertTrue(assertNotNull(anchor.source).hasLivePlacement)
            assertNotNull(scope.boundsInHost(assertNotNull(anchor.source?.coordinates)))
            assertNull(anchor.visibleSourceBounds(scope))
            input.backStarted(NavigationEvent(progress = 0f, frameTimeMillis = 1000L))
            input.backProgressed(NavigationEvent(progress = 0.5f, frameTimeMillis = 1100L))
        }
        waitForIdle()
        runOnIdle {
            assertTrue(scope.relativeDepth < 0f)
            assertNull(scope.expansionReturnBounds(anchor))
            offscreen.value = false
        }
        waitForIdle()
        runOnIdle {
            assertNotNull(anchor.visibleSourceBounds(scope))
            assertNull(scope.expansionReturnBounds(anchor))
            input.backCancelled()
        }
        waitForIdle()
        runOnIdle {
            input.backStarted(NavigationEvent(progress = 0f, frameTimeMillis = 2000L))
            input.backProgressed(NavigationEvent(progress = 0.5f, frameTimeMillis = 2100L))
        }
        waitForIdle()
        runOnIdle {
            assertNotNull(scope.expansionReturnBounds(anchor))
            input.backCompleted()
        }
        waitForIdle()
        assertEquals(ExpandRoot, stack.last())
    }

    @Test
    fun stackedExpansionReconnectsTheOriginalVisibleSourceAfterItsPageWasCulled() = runComposeUiTest {
        val middle = ExpandDetail(1)
        val top = ExpandDetail(2)
        val stack = navBackStackOf(ExpandRoot)
        var expansion: NavExpansionState? = null
        var middleScope: LiveNavTransitionScope? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(stack, modifier = Modifier.size(320.dp), effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Row {
                            for (key in listOf("alternative", "original")) {
                                Box(
                                    Modifier.size(80.dp).testTag(key)
                                        .navTransitionSource(middle, containerColor = Color.Green, sourceKey = key)
                                        .background(Color.Green)
                                        .clickable { stack.add(middle) },
                                )
                            }
                        }
                    }
                    entry<ExpandDetail> { route ->
                        Box(Modifier.fillMaxSize().background(Color.Blue)) {
                            if (route == middle) {
                                middleScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                                Box(
                                    Modifier.size(80.dp)
                                        .navTransitionSource(top, containerColor = Color.Green, sourceKey = "toTop")
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                }
            }
        }
        onNodeWithTag("original").performTouchInput { click() }
        waitForIdle()
        val state = assertNotNull(expansion)
        val middleAnchor = assertNotNull(state.anchorState(middle).value)
        val originalSource = assertNotNull(middleAnchor.source)

        runOnIdle { stack.add(top) }
        waitForIdle()
        assertNotNull(state.anchorState(top).value)
        assertFalse(originalSource.hasLivePlacement)

        runOnIdle { stack.removeLastOrNull() }
        waitForIdle()
        val reconnectedSource = assertNotNull(middleAnchor.source)
        assertNotSame(originalSource, reconnectedSource)
        assertTrue(reconnectedSource.hasLivePlacement)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeUntil(400) { assertNotNull(middleScope).relativeDepth <= -0.5f }
        waitForIdle()
        runOnIdle {
            val scope = assertNotNull(middleScope)
            assertTrue(scope.isReturningExpansion)
            assertEquals(Rect(80f, 0f, 160f, 80f), assertNotNull(scope.expansionReturnBounds(middleAnchor)).visible)
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())
    }

    @Test
    fun interruptedExitIsDisposedBeforeItsReplacementIsPresented() = runComposeUiTest {
        val first = ExpandDetail(1)
        val second = ExpandDetail(2)
        val stack = navBackStackOf(ExpandRoot)
        var firstOwner: LifecycleOwner? = null
        var stateAtReplacement: Lifecycle.State? = null
        setContent {
            NavDisplay(stack, effects = NavDisplayEffects.None) {
                entry<ExpandRoot> { Box(Modifier.fillMaxSize()) }
                entry<ExpandDetail>(transition = NavTransitions.Expansion) { route ->
                    if (route == first) firstOwner = LocalLifecycleOwner.current
                    if (route == second) {
                        SideEffect {
                            if (stateAtReplacement == null) stateAtReplacement = firstOwner?.lifecycle?.currentState
                        }
                    }
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(first) }
        waitForIdle()
        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(96)
        waitForIdle()
        runOnIdle { stack.add(second) }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertEquals(Lifecycle.State.DESTROYED, stateAtReplacement)
        assertEquals(listOf<NavKey>(ExpandRoot, second), stack.toList())
        mainClock.autoAdvance = true
        waitForIdle()
    }

    @Test
    fun componentSourceCanReopenAfterItsDestinationIsRemoved() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        var owner: LifecycleOwner? = null
        setContent {
            NavDisplay(stack, effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                entry<ExpandRoot> {
                    Box(Modifier.size(100.dp).navTransitionSource(detail, containerColor = Color.Green).background(Color.Green))
                }
                entry<ExpandDetail> {
                    owner = LocalLifecycleOwner.current
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(detail) }
        waitForIdle()
        val previousOwner = assertNotNull(owner)
        assertEquals(Lifecycle.State.RESUMED, previousOwner.lifecycle.currentState)
        runOnIdle { stack.removeLastOrNull() }
        waitForIdle()
        assertEquals(Lifecycle.State.DESTROYED, previousOwner.lifecycle.currentState)
        runOnIdle { stack.add(detail) }
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot, detail), stack.toList())
        assertNotSame(previousOwner, owner)
        assertEquals(Lifecycle.State.RESUMED, assertNotNull(owner).lifecycle.currentState)
    }

    @Test
    fun reentryTapReopensFromThePressedSourceAfterTheExitIsDisposed() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        var expansion: NavExpansionState? = null
        var scope: LiveNavTransitionScope? = null
        var owner: LifecycleOwner? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(stack, modifier = Modifier.size(320.dp), effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Row {
                            for ((tag, color) in listOf("first-source" to Color.Red, "pressed-source" to Color.Green)) {
                                Box(
                                    Modifier.size(80.dp).testTag(tag)
                                        .navTransitionSource(detail, containerColor = color)
                                        .background(color)
                                        .clickable { stack.add(detail) },
                                )
                            }
                        }
                    }
                    entry<ExpandDetail> {
                        scope = LocalNavTransitionScope.current as LiveNavTransitionScope
                        owner = LocalLifecycleOwner.current
                        Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        onNodeWithTag("pressed-source").performTouchInput { click() }
        waitForIdle()
        val state = assertNotNull(expansion)
        val originalSlot = state.anchorState(detail)
        val originalAnchor = assertNotNull(originalSlot.value)
        val originalOwner = assertNotNull(owner)
        assertEquals(Color.Green, originalAnchor.containerColor)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeUntil(600) { assertNotNull(scope).relativeDepth <= -0.75f }
        waitForIdle()
        assertSame(originalAnchor, originalSlot.value)
        onRoot().performTouchInput { down(Offset(120f, 40f)) }

        mainClock.advanceTimeBy(600)
        waitForIdle()
        assertEquals(Lifecycle.State.DESTROYED, originalOwner.lifecycle.currentState)
        assertNull(originalSlot.value)
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())

        onRoot().performTouchInput { up() }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf(ExpandRoot, detail), stack.toList())
        assertNotSame(originalOwner, owner)
        val reopenedAnchor = assertNotNull(state.anchorState(detail).value)
        assertNotSame(originalAnchor, reopenedAnchor)
        assertSame(originalAnchor.source, reopenedAnchor.source)
    }

    @Test
    fun reentryTapPassesThroughTheClippedAreaAndReopensFromTheVisibleArea() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        val sourceClipped = mutableStateOf(false)
        var expansion: NavExpansionState? = null
        var scope: LiveNavTransitionScope? = null
        var neighborClicks = 0
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(stack, modifier = Modifier.size(320.dp), effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.size(80.dp, 100.dp).clipToBounds()) {
                                Box(
                                    Modifier.offset(y = if (sourceClipped.value) 80.dp else 0.dp)
                                        .size(80.dp).testTag("clippable-source")
                                        .navTransitionSource(detail, containerColor = Color.Green)
                                        .background(Color.Green)
                                        .clickable { stack.add(detail) },
                                )
                            }
                            Box(
                                Modifier.offset(y = 130.dp).size(80.dp, 40.dp).testTag("clipped-area-neighbor")
                                    .background(Color.Red)
                                    .clickable { neighborClicks++ },
                            )
                        }
                    }
                    entry<ExpandDetail> {
                        scope = LocalNavTransitionScope.current as LiveNavTransitionScope
                        Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        onNodeWithTag("clippable-source").performTouchInput { click() }
        waitForIdle()
        val state = assertNotNull(expansion)
        val anchor = assertNotNull(state.anchorState(detail).value)
        runOnIdle { sourceClipped.value = true }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeUntil(600) { assertNotNull(scope).relativeDepth <= -0.9f }
        waitForIdle()
        runOnIdle {
            val bounds = assertNotNull(anchor.visibleSourceBounds(assertNotNull(scope)))
            assertTrue(bounds.full.contains(Offset(40f, 150f)))
            assertFalse(bounds.visible.contains(Offset(40f, 150f)))
            assertTrue(bounds.visible.contains(Offset(40f, 90f)))
        }
        onNodeWithTag("clipped-area-neighbor").performTouchInput { click() }
        assertEquals(1, neighborClicks)
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())

        onRoot().performTouchInput { click(Offset(40f, 90f)) }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf(ExpandRoot, detail), stack.toList())
        assertSame(anchor, state.anchorState(detail).value)
    }

    @Test
    fun scaledPaneConvertsWindowAnchorsInsteadOfOnlySubtractingTheOrigin() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val source = NavTransitionAnchor(Rect(100f, 316f, 310f, 412f), 0.dp)
        val transition = NavTransitions.expandFrom(Color.Blue, cornerRadius = 0.dp) { source }
        var detailScope: NavTransitionScope? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(Modifier.size(420.dp, 760.dp).padding(start = 40.dp, top = 60.dp, end = 20.dp, bottom = 20.dp)) {
                    NavDisplay(
                        stack,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            scaleX = 0.75f
                            scaleY = 0.8f
                            transformOrigin = TransformOrigin(0f, 0f)
                        },
                        effects = NavDisplayEffects.None,
                    ) {
                        entry<ExpandRoot> { Box(Modifier.fillMaxSize().background(Color.Green)) }
                        entry<ExpandDetail>(transition = transition) {
                            detailScope = LocalNavTransitionScope.current
                            Box(Modifier.fillMaxSize().background(Color.Blue))
                        }
                    }
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(ExpandDetail(1)) }
        waitForIdle()
        val scope = assertNotNull(detailScope)
        val local = scope.windowToLocal(source.bounds.topLeft)
        assertEquals(80f, local.x, 0.001f)
        assertEquals(320f, local.y, 0.001f)
        val frame = navExpandFrame(
            source, scope.layoutSize, scope.layoutPositionInWindow, 0f, 0.85f,
            0f, 0f, scope.density, scope::windowToLocal,
        )
        assertEquals(80f, frame.bounds.left, 0.001f)
        assertEquals(320f, frame.bounds.top, 0.001f)
        assertEquals(280f, frame.bounds.width, 0.001f)
        assertEquals(120f, frame.bounds.height, 0.001f)
    }

    @Test
    fun stackedDestinationsKeepTheirKeysThroughPredictiveCancelAndPop() = runComposeUiTest {
        val dispatcher = NavigationEventDispatcher()
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = dispatcher
        }
        val input = DirectNavigationEventInput().also { dispatcher.addInput(it) }
        val first = ExpandDetail(1)
        val second = ExpandDetail(2)
        val stack = navBackStackOf(ExpandRoot)
        val anchors = mapOf(
            first to NavTransitionAnchor(Rect(20f, 100f, 300f, 220f)),
            second to NavTransitionAnchor(Rect(40f, 300f, 280f, 450f)),
        )
        val observed = mutableSetOf<NavKey?>()
        val transition = NavTransitions.expandFrom(Color.Blue, targetCornerRadius = 48.dp) { scope ->
            observed.add(scope.entryKey)
            anchors[scope.entryKey]
        }
        val scopes = mutableMapOf<NavKey, NavTransitionScope>()
        setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                NavDisplay(stack, effects = NavDisplayEffects.None) {
                    entry<ExpandRoot> { Box(Modifier.fillMaxSize().background(Color.Green)) }
                    entry<ExpandDetail>(contentKey = { "detail-${it.id}" }, transition = transition) { route ->
                        scopes[route] = LocalNavTransitionScope.current
                        Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(first) }
        waitForIdle()
        assertFalse(assertNotNull(scopes[first]).isRunning)
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[2, 2], "a settled page must release the transition's rounded clip")
        runOnIdle { stack.add(second) }
        waitForIdle()
        assertEquals(setOf<NavKey?>(first, second), observed)

        runOnIdle {
            input.backStarted(NavigationEvent(progress = 0f, frameTimeMillis = 1000L))
            input.backProgressed(NavigationEvent(progress = 0.4f, frameTimeMillis = 1100L))
        }
        waitForIdle()
        assertTrue(assertNotNull(scopes[second]).isRunning)
        assertTrue(assertNotNull(scopes[second]).relativeDepth < 0f)
        runOnIdle { input.backCancelled() }
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot, first, second), stack.toList())
        assertFalse(assertNotNull(scopes[second]).isRunning)
        assertEquals(0f, assertNotNull(scopes[second]).relativeDepth, 0.001f)

        observed.clear()
        runOnIdle {
            input.backStarted(NavigationEvent(progress = 0f, frameTimeMillis = 2000L))
            input.backProgressed(NavigationEvent(progress = 0.7f, frameTimeMillis = 2100L))
            input.backCompleted()
        }
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot, first), stack.toList())
        assertTrue(second in observed, "the leaving route must retain its own anchor lookup key")
        assertEquals(first, assertNotNull(scopes[first]).entryKey)
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[2, 2], "returning to a settled page must not retain a rounded clip")
        runOnIdle { stack.removeLastOrNull() }
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())
    }

    @Test
    fun returningExpansionTracksScrolledSourceBoundsAndHandlesOffscreenScroll() = runComposeUiTest {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher()
        }
        val input = DirectNavigationEventInput().also { owner.navigationEventDispatcher.addInput(it) }
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        val scrollOffsetDp = mutableStateOf(160.dp)
        var expansion: NavExpansionState? = null
        var detailScope: LiveNavTransitionScope? = null
        setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides owner,
                LocalDensity provides Density(1f),
            ) {
                NavDisplay(stack, modifier = Modifier.size(320.dp), effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().clipToBounds()) {
                            Box(
                                Modifier.offset(y = scrollOffsetDp.value).size(80.dp)
                                    .navTransitionSource(detail, containerColor = Color.Green)
                                    .background(Color.Green),
                            )
                        }
                    }
                    entry<ExpandDetail> {
                        detailScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                        Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        waitForIdle()
        runOnIdle { stack.add(detail) }
        waitForIdle()
        val anchor = assertNotNull(assertNotNull(expansion).anchorState(detail).value)
        val scope = assertNotNull(detailScope)
        runOnIdle {
            input.backStarted(NavigationEvent(progress = 0f, frameTimeMillis = 1000L))
            input.backProgressed(NavigationEvent(progress = 0.4f, frameTimeMillis = 1100L))
        }
        waitForIdle()
        runOnIdle {
            val initialBounds = assertNotNull(scope.expansionReturnBounds(anchor))
            assertEquals(Rect(0f, 160f, 80f, 240f), initialBounds.visible)
            assertTrue(initialBounds.isLiveVisible)
            scrollOffsetDp.value = 40.dp
        }
        waitForIdle()
        runOnIdle {
            val scrolledBounds = assertNotNull(scope.expansionReturnBounds(anchor))
            assertEquals(Rect(0f, 40f, 80f, 120f), scrolledBounds.visible)
            assertTrue(scrolledBounds.isLiveVisible)
            scrollOffsetDp.value = (-120).dp
        }
        waitForIdle()
        runOnIdle {
            val offscreenBounds = assertNotNull(scope.expansionReturnBounds(anchor))
            assertEquals(Rect(0f, 40f, 80f, 120f), offscreenBounds.visible)
            assertFalse(offscreenBounds.isLiveVisible)
            input.backCompleted()
        }
        waitForIdle()
        assertEquals(ExpandRoot, stack.last())
    }

    @Test
    fun returningExpansionUsesUpdatedSourceContainerColorAfterThemeSwitch() = runComposeUiTest {
        val darkSurface = Color(0xFF000000)
        val darkCard = Color(0xFF1F1F1F)
        val lightSurface = Color(0xFFF7F7F7)
        val lightCard = Color(0xFFFFFFFF)
        val isDark = mutableStateOf(true)
        val stack = navBackStackOf(ExpandRoot)
        val detail = ExpandDetail(1)
        var expansion: NavExpansionState? = null
        var detailScope: LiveNavTransitionScope? = null
        setContent {
            val surface = if (isDark.value) darkSurface else lightSurface
            val card = if (isDark.value) darkCard else lightCard
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects(
                        enableCornerClip = false,
                        dimAmount = 0f,
                        backdropColor = surface,
                    ),
                    transition = NavTransitions.Expansion,
                ) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(surface)) {
                            // Mirror CardSegment + ArrowPreference: background sits outside navTransitionSource.
                            Box(Modifier.padding(16.dp).size(120.dp, 64.dp).background(card)) {
                                Box(
                                    Modifier.fillMaxSize().testTag("theme-source")
                                        .navTransitionSource(detail, containerColor = card, sourceKey = "theme")
                                        .clickable { stack.add(detail) },
                                )
                            }
                        }
                    }
                    entry<ExpandDetail> {
                        detailScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                        Box(Modifier.fillMaxSize().background(surface))
                    }
                }
            }
        }
        onNodeWithTag("theme-source").performTouchInput { click() }
        waitForIdle()
        val anchor = assertNotNull(assertNotNull(expansion).anchorState(detail).value)
        assertEquals(darkCard, anchor.containerColor)

        runOnIdle { isDark.value = false }
        waitForIdle()
        assertEquals(lightCard, anchor.containerColor)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeUntil(800) { assertNotNull(detailScope).relativeDepth <= -0.82f }
        waitForIdle()
        runOnIdle {
            val d = assertNotNull(detailScope).relativeDepth
            assertTrue(d < -0.76f && d > -1f, "expected handoff frame before landing, got d=$d")
        }
        val pixels = onRoot().captureToImage().toPixelMap()
        val sample = pixels[76, 48]
        assertTrue(sample.red > 0.9f && sample.green > 0.9f && sample.blue > 0.9f, "expected updated light container color, got $sample")

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())
    }

    @Test
    fun reconnectedCulledSourceUpdatesContainerColorAfterThemeSwitch() = runComposeUiTest {
        val darkCard = Color(0xFF1F1F1F)
        val lightCard = Color(0xFFFFFFFF)
        val isDark = mutableStateOf(true)
        val middle = ExpandDetail(1)
        val top = ExpandDetail(2)
        val stack = navBackStackOf(ExpandRoot)
        var expansion: NavExpansionState? = null
        setContent {
            val card = if (isDark.value) darkCard else lightCard
            NavDisplay(stack, effects = NavDisplayEffects.None, transition = NavTransitions.expansion(Color.Blue)) {
                entry<ExpandRoot> {
                    expansion = LocalNavExpansionState.current
                    Box(
                        Modifier.size(80.dp).testTag("culled-source")
                            .navTransitionSource(middle, containerColor = card, sourceKey = "culled")
                            .background(card)
                            .clickable { stack.add(middle) },
                    )
                }
                entry<ExpandDetail> { route ->
                    Box(Modifier.fillMaxSize().background(Color.Blue)) {
                        if (route == middle) {
                            Box(
                                Modifier.size(80.dp)
                                    .navTransitionSource(top, containerColor = card, sourceKey = "toTop")
                                    .background(card),
                            )
                        }
                    }
                }
            }
        }
        onNodeWithTag("culled-source").performTouchInput { click() }
        waitForIdle()
        val state = assertNotNull(expansion)
        val middleAnchor = assertNotNull(state.anchorState(middle).value)
        assertEquals(darkCard, middleAnchor.containerColor)

        runOnIdle { stack.add(top) }
        waitForIdle()
        assertFalse(assertNotNull(middleAnchor.source).hasLivePlacement)

        runOnIdle {
            isDark.value = false
            stack.removeLastOrNull()
        }
        waitForIdle()
        assertTrue(assertNotNull(middleAnchor.source).hasLivePlacement)
        assertEquals(lightCard, middleAnchor.containerColor)
    }

    @Test
    fun multiPopThroughCulledOriginReconnectsExpansionSourceKey() = runComposeUiTest {
        val middle = ExpandDetail(1)
        val top = ExpandDetail(2)
        val stack = navBackStackOf(ExpandRoot)
        var expansion: NavExpansionState? = null
        var middleScope: LiveNavTransitionScope? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                    transition = NavTransitions.expansion(Color.Blue),
                ) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .padding(start = 16.dp, top = 16.dp)
                                    .size(80.dp)
                                    .testTag("multi-pop-source")
                                    .navTransitionSource(middle, containerColor = Color.Green, sourceKey = "multi-pop")
                                    .background(Color.Green)
                                    .clickable { stack.add(middle) },
                            )
                        }
                    }
                    entry<ExpandDetail> { route ->
                        if (route == middle) {
                            middleScope = LocalNavTransitionScope.current as LiveNavTransitionScope
                        }
                        Box(Modifier.fillMaxSize().background(Color.Blue)) {
                            if (route == middle) {
                                Box(
                                    Modifier
                                        .padding(start = 160.dp, top = 160.dp)
                                        .size(80.dp)
                                        .navTransitionSource(top, containerColor = Color.Green, sourceKey = "to-top")
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                }
            }
        }
        onNodeWithTag("multi-pop-source").performTouchInput { click() }
        waitForIdle()
        val state = assertNotNull(expansion)
        val middleAnchor = assertNotNull(state.anchorState(middle).value)

        // Push top so ExpandRoot is depth-culled and middleAnchor.source loses live placement.
        runOnIdle { stack.add(top) }
        waitForIdle()
        assertFalse(assertNotNull(middleAnchor.source).hasLivePlacement)

        // Simulate return evaluation while ExpandRoot is still depth-culled (latches returnHasSource = false).
        assertEquals(null, assertNotNull(middleScope).expansionReturnBounds(anchor = middleAnchor, returning = true))

        // Multi-pop both top and middle back to ExpandRoot in one continuous sweep.
        mainClock.autoAdvance = false
        runOnIdle {
            stack.removeLastOrNull()
            stack.removeLastOrNull()
        }
        mainClock.advanceTimeUntil(1200) {
            val s = middleScope
            s != null && s.relativeDepth < -0.5f && s.relativeDepth > -0.95f
        }
        waitForIdle()

        // ExpandRoot has remounted with sourceKey="multi-pop"; middle's return bounds must reconnect
        // to the top-left (16,16,96,96) anchor rather than staying latched on centered fallback.
        assertTrue(assertNotNull(middleAnchor.source).hasLivePlacement)
        val resolvedReturn = assertNotNull(
            assertNotNull(middleScope).expansionReturnBounds(anchor = middleAnchor, returning = true),
        )
        assertTrue(
            resolvedReturn.full.left < 30f && resolvedReturn.full.top < 30f,
            "Expected reconnected top-left return bounds near (16,16), got $resolvedReturn",
        )

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())
    }

    @Test
    fun rapidSiblingMultiPushCapturesExpansionAnchorsForBothDestinations() = runComposeUiTest {
        val first = ExpandDetail(1)
        val second = ExpandDetail(2)
        val stack = navBackStackOf(ExpandRoot)
        var expansion: NavExpansionState? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                    transition = NavTransitions.expansion(Color.Blue),
                ) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Row {
                            Box(
                                Modifier
                                    .size(80.dp)
                                    .navTransitionSource(first, containerColor = Color.Green, sourceKey = "first")
                                    .background(Color.Green),
                            )
                            Box(
                                Modifier
                                    .size(80.dp)
                                    .navTransitionSource(second, containerColor = Color.Red, sourceKey = "second")
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<ExpandDetail> {
                        Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        waitForIdle()

        // Simulate multi-tap pushing two sibling expansion destinations from ExpandRoot before
        // the first transition finishes covering ExpandRoot.
        mainClock.autoAdvance = false
        runOnIdle { stack.add(first) }
        mainClock.advanceTimeBy(48)
        waitForIdle()
        runOnIdle { stack.add(second) }
        mainClock.advanceTimeBy(48)
        waitForIdle()

        val state = assertNotNull(expansion)
        assertNotNull(state.anchorState(first).value, "First sibling destination must capture its expansion anchor")
        assertNotNull(state.anchorState(second).value, "Second rapidly pushed sibling must also capture its expansion anchor from live origin")

        mainClock.autoAdvance = true
        waitForIdle()
    }

    @Test
    fun rapidSingleExpansionPushPopAndChainedTapsNeverCrash() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        var expansion: NavExpansionState? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                    transition = NavTransitions.expansion(Color.Blue),
                ) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        val next = ExpandDetail(1)
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(40.dp, 120.dp)
                                    .size(80.dp)
                                    .testTag("rapid-expand-root")
                                    .navTransitionSource(next, cornerRadius = 0.dp, containerColor = Color.Green, shape = CircleShape, sourceKey = "circle")
                                    .clip(CircleShape)
                                    .background(Color.Green)
                                    .clickable { if (stack.lastOrNull() == ExpandRoot) stack.add(next) },
                            )
                        }
                    }
                    entry<ExpandDetail> { route ->
                        val next = ExpandDetail(route.id + 1)
                        Box(Modifier.fillMaxSize().background(Color.Blue)) {
                            Box(
                                Modifier
                                    .offset(40.dp, 120.dp)
                                    .size(80.dp)
                                    .testTag("rapid-expand-${route.id}")
                                    .navTransitionSource(next, cornerRadius = 0.dp, containerColor = Color.Green, shape = CircleShape, sourceKey = "circle")
                                    .clip(CircleShape)
                                    .background(Color.Green)
                                    .clickable { if (stack.lastOrNull() == route) stack.add(next) },
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        // Rapidly push -> pop -> revive the single expansion component.
        for (step in listOf(16L, 32L, 48L, 80L, 160L, 32L)) {
            runOnIdle { if (stack.lastOrNull() == ExpandRoot) stack.add(ExpandDetail(1)) }
            mainClock.advanceTimeBy(step)
            waitForIdle()
            runOnIdle { if (stack.size > 1) stack.removeLastOrNull() }
            mainClock.advanceTimeBy(step)
            waitForIdle()
        }

        // Rapidly chain 5 stacked expansion pushes at 48ms intervals.
        for (id in 1..5) {
            runOnIdle { stack.add(ExpandDetail(id)) }
            mainClock.advanceTimeBy(48)
            waitForIdle()
        }
        val state = assertNotNull(expansion)
        assertNotNull(state.anchorState(ExpandDetail(1)).value)

        // Rapidly pop all the way back to root.
        while (stack.size > 1) {
            runOnIdle { stack.removeLastOrNull() }
            mainClock.advanceTimeBy(32)
            waitForIdle()
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())
    }

    @Test
    fun compactTransparentTopActionAndColoredFabExpandAndReturnCleanly() = runComposeUiTest {
        val topActionRoute = ExpandDetail(10)
        val fabRoute = ExpandDetail(11)
        val stack = navBackStackOf(ExpandRoot)
        var expansion: NavExpansionState? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    stack,
                    modifier = Modifier.size(360.dp, 640.dp),
                    effects = NavDisplayEffects.None,
                    transition = NavTransitions.expansion(Color.White),
                ) {
                    entry<ExpandRoot> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(Color.LightGray)) {
                            // Compact transparent circular top-bar '+' button (36dp < 22% of 360dp).
                            Box(
                                Modifier
                                    .offset(308.dp, 16.dp)
                                    .size(36.dp)
                                    .testTag("compact-top-add")
                                    .navTransitionSource(
                                        route = topActionRoute,
                                        cornerRadius = 0.dp,
                                        shape = CircleShape,
                                        sourceKey = "top-add",
                                    )
                                    .clip(CircleShape)
                                    .clickable { stack.add(topActionRoute) },
                            ) {
                                Box(Modifier.offset(12.dp, 12.dp).size(12.dp).background(Color.Black))
                            }
                            // Compact colored circular FAB (52dp < 22% of 360dp).
                            Box(
                                Modifier
                                    .offset(292.dp, 572.dp)
                                    .size(52.dp)
                                    .testTag("compact-fab")
                                    .navTransitionSource(
                                        route = fabRoute,
                                        cornerRadius = 0.dp,
                                        containerColor = Color.Red,
                                        shape = CircleShape,
                                        sourceKey = "fab-add",
                                    )
                                    .clip(CircleShape)
                                    .background(Color.Red)
                                    .clickable { stack.add(fabRoute) },
                            ) {
                                Box(Modifier.offset(18.dp, 18.dp).size(16.dp).background(Color.White))
                            }
                        }
                    }
                    entry<ExpandDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White))
                    }
                }
            }
        }
        waitForIdle()

        // 1. Tap transparent top-bar '+' button: captures anchor, expands cleanly, and returns.
        mainClock.autoAdvance = false
        onNodeWithTag("compact-top-add").performTouchInput { click() }
        mainClock.advanceTimeBy(64)
        waitForIdle()
        val state = assertNotNull(expansion)
        assertNotNull(state.anchorState(topActionRoute).value, "Transparent compact top-bar button must capture expansion anchor")
        onRoot().captureToImage()
        mainClock.advanceTimeBy(600)
        waitForIdle()
        assertEquals(listOf(ExpandRoot, topActionRoute), stack.toList())
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        onRoot().captureToImage()
        mainClock.advanceTimeBy(600)
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())

        // 2. Tap colored circular FAB: captures anchor, expands cleanly, and returns.
        onNodeWithTag("compact-fab").performTouchInput { click() }
        mainClock.advanceTimeBy(64)
        waitForIdle()
        assertNotNull(state.anchorState(fabRoute).value, "Colored compact FAB must capture expansion anchor")
        onRoot().captureToImage()
        mainClock.advanceTimeBy(600)
        waitForIdle()
        assertEquals(listOf(ExpandRoot, fabRoute), stack.toList())
        runOnIdle { stack.removeLastOrNull() }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot), stack.toList())
    }

    @Test
    fun separatedSourceContentHidesOuterButtonPillAndDrawsOnlyInnerIconOverTranslucentOverlay() = runComposeUiTest {
        val stack = navBackStackOf(ExpandRoot)
        val topActionRoute = ExpandDetail(30)
        val linearOverlayExpansion = NavTransitions.expansion(
            motion = NavMotion(
                programmatic = NavSettleSpec.Tween(
                    durationMillis = 400,
                    easing = androidx.compose.animation.core.LinearEasing,
                ),
            ),
            translucentSurface = true,
            surfaceOverlay = { state ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .layout { measurable, constraints ->
                            val rect = state.bounds
                            val w = rect.width.roundToInt().coerceAtLeast(1)
                            val h = rect.height.roundToInt().coerceAtLeast(1)
                            val p = measurable.measure(Constraints.fixed(w, h))
                            layout(constraints.maxWidth, constraints.maxHeight) {
                                p.place(rect.left.roundToInt(), rect.top.roundToInt())
                            }
                        }
                        .background(Color.Green),
                )
            },
        )
        var capturedBounds: Rect? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    stack,
                    modifier = Modifier.size(360.dp, 640.dp),
                    effects = NavDisplayEffects.None,
                    transition = NavTransitions.MiuixDefault,
                ) {
                    entry<ExpandRoot> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            // Outer circular RED button pill with a centered WHITE icon marked with
                            // navTransitionSourceContent(): only the white icon must carry over into
                            // the green surfaceOverlay, with zero red button pill duplicated inside.
                            Box(
                                modifier = Modifier
                                    .offset(300.dp, 20.dp)
                                    .size(44.dp)
                                    .testTag("glass-add-btn")
                                    .navTransitionSource(
                                        route = topActionRoute,
                                        cornerRadius = 22.dp,
                                        containerColor = Color.Red,
                                        shape = CircleShape,
                                        sourceKey = "top-add",
                                    )
                                    .clip(CircleShape)
                                    .background(Color.Red)
                                    .clickable { stack.add(topActionRoute) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    Modifier
                                        .size(16.dp)
                                        .navTransitionSourceContent()
                                        .background(Color.White),
                                )
                            }
                        }
                    }
                    entry<ExpandDetail>(transition = linearOverlayExpansion) {
                        val scope = LocalNavTransitionScope.current
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Color.Blue)
                                .drawWithContent {
                                    capturedBounds = navExpandFrame(
                                        anchor = null,
                                        layoutSize = scope.layoutSize,
                                        layoutPosition = scope.layoutPositionInWindow,
                                        progress = (1f + scope.relativeDepth).coerceIn(0f, 1f),
                                        initialScale = 0.85f,
                                        cornerRadius = 28f,
                                        targetCornerRadius = 0f,
                                        density = scope.density,
                                    ).bounds
                                    drawContent()
                                },
                        )
                    }
                }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        onNodeWithTag("glass-add-btn").performTouchInput { click() }
        mainClock.advanceTimeBy(16)
        waitForIdle()
        // At ~p = 0.16 (64ms / 400ms): source icon is still visible (coverEnd = 0.36) and incoming
        // page hasn't started revealing (revealStart = 0.30).
        mainClock.advanceTimeBy(48)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        // Verify ZERO bright-red pixels anywhere in the frame (the outer red button pill must be
        // hidden in place AND excluded from the expanding container).
        var redCount = 0
        var greenCount = 0
        var whiteishCount = 0
        for (y in 0 until pixels.height step 2) {
            for (x in 0 until pixels.width step 2) {
                val c = pixels[x, y]
                if (c.red > 0.6f && c.green < 0.25f && c.blue < 0.25f) redCount++
                if (c.green > 0.6f && c.red < 0.25f && c.blue < 0.25f) greenCount++
                if (c.red > 0.5f && c.green > 0.5f && c.blue > 0.5f) whiteishCount++
            }
        }
        assertEquals(0, redCount, "Outer button's red pill background must not stack inside translucent expansion overlay")
        assertTrue(greenCount > 100, "Translucent expansion surfaceOverlay must render visibly, saw $greenCount green samples")
        assertTrue(whiteishCount > 5, "Separated white icon content must render inside expanding overlay, saw $whiteishCount samples")
        assertNotNull(capturedBounds)

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandRoot, topActionRoute), stack.toList())
    }
}
