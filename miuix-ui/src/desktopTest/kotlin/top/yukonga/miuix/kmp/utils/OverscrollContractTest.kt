// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.PullToRefreshState
import top.yukonga.miuix.kmp.basic.RefreshState
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class OverscrollContractTest {
    @Test
    fun factoryClipsOverflowAtRestAndAfterTranslation() = runComposeUiTest {
        lateinit var effect: MiuixOverscrollEffect
        setContent {
            effect = remember { MiuixOverscrollEffect() }
            Box(Modifier.size(120.dp).background(Color.White).testTag("viewport"), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(40.dp).overscroll(effect).drawBehind {
                        drawRect(Color.Red, Offset(-size.width, 0f), Size(size.width * 2f, size.height))
                    },
                )
            }
        }
        fun assertClipped(shift: Int) {
            val image = onNodeWithTag("viewport").captureToImage().toPixelMap()
            val left = image.width / 3 + shift
            assertEquals(Color.White, image[left - 2, image.height / 2])
            assertEquals(Color.Red, image[left + 2, image.height / 2])
        }
        assertClipped(0)
        val shift = runOnIdle {
            effect.applyToScroll(Offset(24f, 0f), NestedScrollSource.UserInput) { Offset.Zero }
            kotlin.math.round(effect.offsetX).toInt()
        }
        assertTrue(shift > 2)
        assertClipped(shift)
        runOnIdle { effect.resetAll() }
        assertClipped(0)
    }

    @Test
    fun lazyRowWithLayerClippingDisabledPreservesCrossAxisDecoration() = assertScrollableDecoration(vertical = false) { viewport, effect, card ->
        LazyRow(modifier = viewport, overscrollEffect = effect) {
            items(3) { Box(card) }
        }
    }

    @Test
    fun lazyColumnWithLayerClippingDisabledPreservesCrossAxisDecoration() = assertScrollableDecoration(vertical = true) { viewport, effect, card ->
        LazyColumn(modifier = viewport, overscrollEffect = effect) {
            items(3) { Box(card) }
        }
    }

    @Test
    fun horizontalScrollWithLayerClippingDisabledPreservesCrossAxisDecoration() = assertScrollableDecoration(vertical = false) { viewport, effect, card ->
        Row(viewport.horizontalScroll(rememberScrollState(), overscrollEffect = effect)) {
            repeat(3) { Box(card) }
        }
    }

    private fun assertScrollableDecoration(
        vertical: Boolean,
        content: @Composable (Modifier, MiuixOverscrollEffect, Modifier) -> Unit,
    ) = runComposeUiTest {
        setContent {
            MiuixTheme {
                Box(Modifier.size(120.dp).background(Color.White).testTag("viewport"), contentAlignment = Alignment.Center) {
                    content(
                        Modifier.size(40.dp).testTag("scrollable"),
                        remember { MiuixOverscrollEffect(clipToBounds = false) },
                        Modifier.size(40.dp).drawBehind {
                            val overflow = size.width / 4f
                            drawRect(Color.Red, Offset(-overflow, -overflow), Size(size.width + 2f * overflow, size.height + 2f * overflow))
                            drawRect(Color.Blue)
                        },
                    )
                }
            }
        }

        fun assertRendering(atRest: Boolean) {
            val pixels = onNodeWithTag("viewport").captureToImage().toPixelMap()
            fun sample(main: Int, cross: Int): Color = if (vertical) {
                pixels[pixels.width / 2 + cross, pixels.height / 2 + main]
            } else {
                pixels[pixels.width / 2 + main, pixels.height / 2 + cross]
            }
            val outside = pixels.width * 5 / 24
            assertEquals(Color.Red, sample(0, -outside), "Cross-axis decoration should remain visible")
            assertEquals(Color.White, sample(-outside, 0), "The viewport should still clip the leading edge")
            assertEquals(Color.White, sample(outside, 0), "The viewport should still clip the trailing edge")
            val leadingEdge = sample(-pixels.width / 6 + 2, 0)
            if (atRest) {
                assertEquals(Color.Blue, leadingEdge, "The card should be at its original position")
            } else {
                assertNotEquals(Color.Blue, leadingEdge, "The card should still translate during overscroll")
            }
        }

        assertRendering(atRest = true)
        val scrollable = onNodeWithTag("scrollable")
        scrollable.performTouchInput {
            down(center)
            val distance = width * 0.3f
            repeat(3) { moveBy(if (vertical) Offset(0f, distance) else Offset(distance, 0f), delayMillis = 16) }
        }
        assertRendering(atRest = false)
        scrollable.performTouchInput { up() }
        assertRendering(atRest = true)
    }

    @Test
    fun ancestorConsumptionIsAccountedOnceDuringTouchDrag() = assertAncestorAccounting(wheel = false)

    @Test
    fun wheelPassesThroughToAncestorWithoutDuplicateConsumption() = assertAncestorAccounting(wheel = true)

    private fun assertAncestorAccounting(wheel: Boolean) = runComposeUiTest {
        var ancestorPreConsumed = 0f
        var ancestorPostConsumed = 0f
        var childPreAvailable = 0f
        var childPostAvailable = 0f
        var offset = 0f
        val ancestor = object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val consumed = available.y / 4f
                ancestorPreConsumed += consumed
                return Offset(0f, consumed)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val taken = available.y / 2f
                ancestorPostConsumed += taken
                return Offset(0f, taken)
            }
        }
        val child = object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                childPreAvailable += available.y
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                childPostAvailable += available.y
                return Offset.Zero
            }
        }
        setContent {
            val originalWindow = LocalWindowInfo.current
            val density = LocalDensity.current
            val window = remember { ResizableWindowInfo(originalWindow, density) }
            CompositionLocalProvider(
                LocalWindowInfo provides window,
                LocalOverScrollState provides remember { OverScrollState() },
            ) {
                Box(Modifier.size(300.dp).nestedScroll(ancestor).overScrollVertical(onOffsetChanged = { offset = it })) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().testTag("drag").nestedScroll(child),
                        overscrollEffect = null,
                    ) {
                        items(if (wheel) 20 else 1) { Box(Modifier.size(40.dp)) }
                    }
                }
            }
        }
        if (wheel) {
            onNodeWithTag("drag").performMouseInput { scroll(120f) }
        } else {
            onNodeWithTag("drag").performTouchInput {
                down(center)
                repeat(3) { moveBy(Offset(0f, 40f), delayMillis = 16) }
            }
        }
        runOnIdle {
            assertTrue(abs(childPreAvailable) > 1f, "Input must reach the real scrollable")
            assertEquals(
                childPreAvailable / 3f,
                ancestorPreConsumed,
                0.01f,
                "An ancestor takes one quarter, leaving three quarters for the child",
            )
            if (wheel) {
                assertEquals(childPostAvailable / 2f, ancestorPostConsumed, 0.01f, "Wheel leftovers must reach the parent exactly once")
                assertEquals(0f, offset, 0f, "Wheel input must never stretch the content")
            } else {
                assertEquals(0f, ancestorPostConsumed, 0.01f, "Overscroll consumes the remainder before the ancestor post pass")
                assertEquals(
                    damping(childPostAvailable, 800f),
                    offset,
                    0.01f,
                    "The content stretches only by the actual remaining distance",
                )
            }
        }
        if (!wheel) onNodeWithTag("drag").performTouchInput { up() }
    }

    @Test
    fun idlePullToRefreshStartsBeforeExplicitOverscroll() = runComposeUiTest {
        lateinit var refresh: PullToRefreshState
        var overscrollOffset = 0f
        var refreshRequests = 0
        setContent {
            MiuixTheme {
                CompositionLocalProvider(LocalOverScrollState provides remember { OverScrollState() }) {
                    refresh = rememberPullToRefreshState(refreshThreshold = 1f)
                    PullToRefresh(
                        isRefreshing = false,
                        onRefresh = { refreshRequests++ },
                        modifier = Modifier.size(300.dp),
                        pullToRefreshState = refresh,
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().testTag("refresh-list")
                                .overScrollVertical(onOffsetChanged = { overscrollOffset = it }),
                            overscrollEffect = null,
                        ) {
                            item { Box(Modifier.size(40.dp)) }
                        }
                    }
                }
            }
        }
        onNodeWithTag("refresh-list").performTouchInput {
            down(Offset(centerX, height * 0.2f))
            repeat(3) { moveBy(Offset(0f, 35f), delayMillis = 16) }
        }
        var pulledOffset = 0f
        runOnIdle {
            assertEquals(RefreshState.Pulling, refresh.refreshState)
            assertTrue(refresh.dragOffset > 1f, "The idle ancestor must receive the first downward edge delta")
            assertEquals(0f, overscrollOffset, 0f)
            pulledOffset = refresh.dragOffset
        }
        onNodeWithTag("refresh-list").performTouchInput {
            moveBy(Offset(0f, -30f), delayMillis = 16)
        }
        runOnIdle {
            assertTrue(refresh.dragOffset < pulledOffset, "The active refresh retains priority while pulling back")
            assertEquals(0f, overscrollOffset, 0f)
            assertEquals(0, refreshRequests)
        }
        onNodeWithTag("refresh-list").performTouchInput { up() }
    }

    @Test
    fun callbackReplacementAndRemovalClearThePreviousOwner() = runComposeUiTest {
        var firstOffset = 0f
        var secondOffset = 0f
        val first: (Float) -> Unit = { firstOffset = it }
        val second: (Float) -> Unit = { secondOffset = it }
        var callback by mutableStateOf<((Float) -> Unit)?>(first)
        setContent {
            LazyColumn(
                modifier = Modifier.size(300.dp).testTag("callback-list")
                    .overScrollVertical(onOffsetChanged = callback),
                overscrollEffect = null,
            ) {
                item { Box(Modifier.size(40.dp)) }
            }
        }
        onNodeWithTag("callback-list").performTouchInput {
            down(center)
            repeat(3) { moveBy(Offset(0f, 30f), delayMillis = 16) }
        }
        var displacement = 0f
        runOnIdle {
            assertTrue(firstOffset > 1f)
            displacement = firstOffset
            callback = second
        }
        runOnIdle {
            assertEquals(0f, firstOffset)
            assertEquals(displacement, secondOffset)
            callback = null
        }
        runOnIdle {
            assertEquals(0f, secondOffset)
            callback = first
        }
        runOnIdle { assertEquals(displacement, firstOffset) }
        onNodeWithTag("callback-list").performTouchInput { up() }
        waitForIdle()
        assertEquals(0f, firstOffset)
    }

    @Test
    fun mouseDragOverscrollsWhenPullToRefreshCannotHandleIt() = runComposeUiTest {
        lateinit var refresh: PullToRefreshState
        var offset = 0f
        var refreshRequests = 0
        setContent {
            MiuixTheme {
                refresh = rememberPullToRefreshState()
                val dispatcher = remember { NestedScrollDispatcher() }
                val connection = remember { object : NestedScrollConnection {} }
                PullToRefresh(
                    isRefreshing = false,
                    onRefresh = { refreshRequests++ },
                    pullToRefreshState = refresh,
                ) {
                    Box(
                        Modifier.size(300.dp).testTag("mouse-drag")
                            .overScrollVertical(onOffsetChanged = { offset = it })
                            .nestedScroll(connection, dispatcher)
                            .draggable(
                                state = rememberDraggableState { delta ->
                                    dispatcher.dispatchPostScroll(Offset.Zero, Offset(0f, delta), NestedScrollSource.UserInput)
                                },
                                orientation = Orientation.Vertical,
                            ),
                    )
                }
            }
        }
        onNodeWithTag("mouse-drag").performMouseInput {
            moveTo(center)
            press()
            repeat(3) { moveBy(Offset(0f, 30f), delayMillis = 16) }
        }
        runOnIdle {
            assertTrue(offset > 1f, "A custom mouse drag must stretch when refresh declines it")
            assertEquals(0f, refresh.dragOffset)
            assertEquals(RefreshState.Idle, refresh.refreshState)
            assertEquals(0, refreshRequests)
        }
        onNodeWithTag("mouse-drag").performMouseInput { release() }
        waitForIdle()
        assertEquals(0f, offset)
    }

    @Test
    fun resizingSameWindowUpdatesModifierDamping() = assertResizeDamping(factory = false, vertical = true)

    @Test
    fun resizingSameWindowUpdatesFactoryVerticalDamping() = assertResizeDamping(factory = true, vertical = true)

    @Test
    fun resizingSameWindowUpdatesFactoryHorizontalDamping() = assertResizeDamping(factory = true, vertical = false)

    private fun assertResizeDamping(factory: Boolean, vertical: Boolean) = runComposeUiTest {
        lateinit var window: ResizableWindowInfo
        lateinit var effect: MiuixOverscrollEffect
        var modifierOffset = 0f
        var rawDistance = 0f
        val observer = object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) rawDistance += if (vertical) available.y else available.x
                return Offset.Zero
            }
        }
        setContent {
            val originalWindow = LocalWindowInfo.current
            val density = LocalDensity.current
            window = remember { ResizableWindowInfo(originalWindow, density) }
            effect = remember { MiuixOverscrollEffect() }
            CompositionLocalProvider(
                LocalWindowInfo provides window,
                LocalOverScrollState provides remember { OverScrollState() },
            ) {
                Box(
                    Modifier.size(300.dp).then(
                        if (factory) Modifier else Modifier.overScrollOutOfBound(vertical, onOffsetChanged = { modifierOffset = it }),
                    ),
                ) {
                    val listModifier = Modifier.fillMaxSize().testTag("drag").nestedScroll(observer)
                    if (vertical) {
                        LazyColumn(modifier = listModifier, overscrollEffect = if (factory) effect else null) {
                            items(if (factory) 20 else 1) { Box(Modifier.size(40.dp)) }
                        }
                    } else {
                        LazyRow(modifier = listModifier, overscrollEffect = if (factory) effect else null) {
                            items(if (factory) 20 else 1) { Box(Modifier.size(40.dp)) }
                        }
                    }
                }
            }
        }
        var initialOffset = 0f
        repeat(2) { pass ->
            if (pass == 1) {
                runOnIdle {
                    // The provider identity and density stay unchanged; only its observable size changes.
                    window.containerSize = IntSize(800, 1600)
                    rawDistance = 0f
                }
                waitForIdle()
            }
            onNodeWithTag("drag").performTouchInput {
                down(Offset(width * 0.2f, height * 0.2f))
                repeat(3) { moveBy(if (vertical) Offset(0f, 40f) else Offset(40f, 0f), delayMillis = 16) }
            }
            runOnIdle {
                val actual = if (factory) (if (vertical) effect.offsetY else effect.offsetX) else modifierOffset
                val range = (if (vertical) 800f else 400f) * (pass + 1)
                assertTrue(rawDistance > 1f)
                assertEquals(damping(rawDistance, range), actual, 0.01f)
                if (pass == 0) {
                    initialOffset = actual
                } else {
                    assertTrue(
                        actual > initialOffset,
                        "The larger window must change the visible damping",
                    )
                }
            }
            onNodeWithTag("drag").performTouchInput { up() }
            waitForIdle()
        }
    }

    @Test
    fun changingAxisCancelsReboundAndUsesNewAxisRange() = runComposeUiTest {
        var vertical by mutableStateOf(true)
        var offset = 0f
        var rawDistance = 0f
        val observer = object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) rawDistance += if (vertical) available.y else available.x
                return Offset.Zero
            }
        }
        setContent {
            val originalWindow = LocalWindowInfo.current
            val density = LocalDensity.current
            val window = remember { ResizableWindowInfo(originalWindow, density) }
            CompositionLocalProvider(
                LocalWindowInfo provides window,
                LocalOverScrollState provides remember { OverScrollState() },
            ) {
                Box(Modifier.size(300.dp).overScrollOutOfBound(vertical, onOffsetChanged = { offset = it })) {
                    val listModifier = Modifier.fillMaxSize().testTag("drag").nestedScroll(observer)
                    if (vertical) {
                        LazyColumn(modifier = listModifier, overscrollEffect = null) {
                            item { Box(Modifier.size(40.dp)) }
                        }
                    } else {
                        LazyRow(modifier = listModifier, overscrollEffect = null) {
                            item { Box(Modifier.size(40.dp)) }
                        }
                    }
                }
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        onNodeWithTag("drag").performTouchInput {
            down(Offset(width * 0.2f, height * 0.2f))
            repeat(3) { moveBy(Offset(0f, 40f), delayMillis = 16) }
            up()
        }
        mainClock.advanceTimeByFrame()
        runOnIdle { assertTrue(offset > 1f, "A vertical rebound must still be running") }
        runOnIdle {
            vertical = false
            rawDistance = 0f
        }
        mainClock.advanceTimeByFrame()
        runOnIdle { assertEquals(0f, offset, 0f, "Changing axis clears the previous displacement") }
        mainClock.advanceTimeBy(500)
        runOnIdle { assertEquals(0f, offset, 0f, "The cancelled vertical spring must not write into the horizontal axis") }
        onNodeWithTag("drag").performTouchInput {
            down(Offset(width * 0.2f, height * 0.2f))
            repeat(3) { moveBy(Offset(40f, 0f), delayMillis = 16) }
        }
        runOnIdle {
            assertTrue(rawDistance > 1f)
            assertEquals(damping(rawDistance, 400f), offset, 0.01f, "The new horizontal drag uses width rather than cached height")
        }
        onNodeWithTag("drag").performTouchInput { up() }
        mainClock.advanceTimeBy(2500)
    }

    private class ResizableWindowInfo(delegate: WindowInfo, private val density: Density) : WindowInfo by delegate {
        override var containerSize by mutableStateOf(IntSize(400, 800))
        override val containerDpSize: DpSize
            get() = with(density) { DpSize(containerSize.width.toDp(), containerSize.height.toDp()) }
    }

    private fun damping(distance: Float, range: Float): Float = SpringMath.obtainDampingDistance(distance / range, range)
}
