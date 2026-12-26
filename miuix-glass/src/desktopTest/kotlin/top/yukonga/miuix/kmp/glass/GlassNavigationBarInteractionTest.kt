// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.symbol.toImageVector
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassNavigationBarInteractionTest {
    @Test
    fun navigationAndTabCapsulesFollowSquircleSetting() = runComposeUiTest {
        val smooth = mutableStateOf(true)
        var outlines = emptyList<Outline>()
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides smooth.value) {
                outlines = listOf(
                    GlassNavigationBarDefaults.shape(),
                    GlassTabRowDefaults.shape(),
                    GlassSegmentedTabRowDefaults.shape(),
                ).map { it.createOutline(Size(240f, 54f), LayoutDirection.Ltr, Density(1f)) }
            }
        }
        runOnIdle {
            assertEquals(3, outlines.size)
            if (isRuntimeShaderSupported()) outlines.forEach { assertIs<Outline.Generic>(it) }
            smooth.value = false
        }
        runOnIdle { outlines.forEach { assertIs<Outline.Rounded>(it) } }
    }

    @Test
    fun draggingAfterResizeUsesOriginalHitRegions() = assertDragAfterResize(LayoutDirection.Ltr)

    @Test
    fun draggingAfterResizeUsesOriginalHitRegionsInRtl() = assertDragAfterResize(LayoutDirection.Rtl)

    @Test
    fun fadingCapsuleBlocksTapsUntilHidden() = runComposeUiTest {
        val visible = mutableStateOf(true)
        var selections = 0
        var backgroundClicks = 0
        setContent {
            DialogTestHost {
                Box(Modifier.size(360.dp, 100.dp)) {
                    Box(Modifier.matchParentSize().clickable { backgroundClicks++ })
                    GlassNavigationBar(
                        items = listOf(GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Search")),
                        selectedIndex = 0,
                        onSelect = { selections++ },
                        backdrop = null,
                        visible = visible.value,
                        defaultWindowInsetsPadding = false,
                    )
                }
            }
        }
        val center = onNodeWithContentDescription("Search").fetchSemanticsNode().boundsInRoot.center
        mainClock.autoAdvance = false
        runOnIdle { visible.value = false }
        mainClock.advanceTimeBy(48)
        onRoot().performTouchInput { click(center) }
        runOnIdle {
            assertEquals(0, selections)
            assertEquals(0, backgroundClicks)
        }
        mainClock.advanceTimeBy(500)
        onRoot().performTouchInput { click(center) }
        runOnIdle { assertEquals(1, backgroundClicks) }
    }

    @Test
    fun navigationBarResumesWithoutWaitingWhenHideIsInterrupted() = runComposeUiTest {
        val visible = mutableStateOf(true)
        setContent {
            DialogTestHost {
                Box(Modifier.size(410.dp, 120.dp), contentAlignment = Alignment.BottomCenter) {
                    GlassNavigationBar(
                        items = List(4) { GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Tab $it") },
                        selectedIndex = 0,
                        onSelect = {},
                        backdrop = null,
                        visible = visible.value,
                        defaultWindowInsetsPadding = false,
                    )
                }
            }
        }
        val bar = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup), useUnmergedTree = true)
        fun width() = bar.fetchSemanticsNode().boundsInRoot.width
        val fullWidth = width()
        mainClock.autoAdvance = false
        runOnIdle { visible.value = false }
        mainClock.advanceTimeBy(96)
        val interruptedWidth = width()
        assertTrue(interruptedWidth in fullWidth * 0.6f..<fullWidth)

        runOnIdle { visible.value = true }
        mainClock.advanceTimeBy(32)
        val turningWidth = width()
        mainClock.advanceTimeBy(32)
        val resumedWidth = width()
        assertTrue(resumedWidth > turningWidth, "Expected the bar to grow from $turningWidth, got $resumedWidth of $fullWidth")

        mainClock.advanceTimeBy(480)
        assertEquals(fullWidth, width(), absoluteTolerance = 0.01f)

        runOnIdle { visible.value = false }
        mainClock.advanceTimeBy(480)
        val hiddenWidth = width()
        runOnIdle { visible.value = true }
        mainClock.advanceTimeBy(80)
        assertEquals(hiddenWidth, width(), absoluteTolerance = 0.01f)

        var previous = hiddenWidth
        var finalStep = 0f
        repeat(32) {
            mainClock.advanceTimeByFrame()
            val current = width()
            if (previous < fullWidth && current >= fullWidth) finalStep = abs(current - previous)
            previous = current
        }
        assertEquals(fullWidth, previous, absoluteTolerance = 0.01f)
        assertTrue(finalStep <= 1f, "Settling should not add a visible last step, got $finalStep px")
    }

    @Test
    fun actionBarDelaysOnlyColdEntryAndReleasesClicksAfterFade() = runComposeUiTest {
        val visible = mutableStateOf(false)
        var backgroundClicks = 0
        setContent {
            DialogTestHost {
                Box(Modifier.size(360.dp, 100.dp).testTag("page").clickable { backgroundClicks++ }, contentAlignment = Alignment.BottomCenter) {
                    GlassActionBar(
                        items = listOf(GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Find", "Find")),
                        onAction = {},
                        backdrop = null,
                        visible = visible.value,
                        enterDelayMillis = 100L,
                        defaultWindowInsetsPadding = false,
                    )
                }
            }
        }
        mainClock.autoAdvance = false
        runOnIdle { visible.value = true }
        mainClock.advanceTimeBy(64)
        onNodeWithContentDescription("Find").assertDoesNotExist()
        mainClock.advanceTimeBy(600)
        val center = onNodeWithContentDescription("Find").fetchSemanticsNode().boundsInRoot.center
        runOnIdle { visible.value = false }
        mainClock.advanceTimeBy(96)
        runOnIdle { visible.value = true }
        mainClock.advanceTimeBy(64)
        onNodeWithContentDescription("Find").assertExists()
        mainClock.advanceTimeBy(500)
        runOnIdle { visible.value = false }
        mainClock.advanceTimeBy(208)
        onRoot().performTouchInput { click(center) }
        runOnIdle { assertEquals(1, backgroundClicks) }
    }

    @Test
    fun reversingTheActionBarCancelsTheHeldPress() = runComposeUiTest {
        val visible = mutableStateOf(true)
        var actions = 0
        setContent {
            DialogTestHost {
                GlassActionBar(
                    items = listOf(GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Find", "Find")),
                    onAction = { actions++ },
                    backdrop = null,
                    visible = visible.value,
                    defaultWindowInsetsPadding = false,
                )
            }
        }
        val center = onNodeWithContentDescription("Find").fetchSemanticsNode().boundsInRoot.center
        mainClock.autoAdvance = false
        onRoot().performTouchInput { down(center) }
        runOnIdle { visible.value = false }
        mainClock.advanceTimeBy(48)
        runOnIdle { visible.value = true }
        mainClock.advanceTimeBy(48)
        onRoot().performTouchInput { up() }
        runOnIdle { assertEquals(0, actions) }

        mainClock.advanceTimeBy(500)
        onRoot().performTouchInput { click(center) }
        runOnIdle { assertEquals(1, actions) }
    }

    @Test
    fun standaloneActionBarCentersAndLimitsTheActionSlots() = runComposeUiTest {
        val calls = mutableListOf<Int>()
        val items = List(4) { GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Action $it", "Action $it") }
        setContent {
            DialogTestHost {
                Box(Modifier.size(600.dp, 120.dp).testTag("page"), contentAlignment = Alignment.BottomCenter) {
                    GlassActionBar(
                        items = items,
                        onAction = { calls += it },
                        backdrop = null,
                        defaultWindowInsetsPadding = false,
                        stroke = null,
                    )
                }
            }
        }

        val first = onNodeWithContentDescription("Action 0").assertWidthIsEqualTo(82.dp)
        val last = onNodeWithContentDescription("Action 3").assertWidthIsEqualTo(82.dp)
        val actionCenter = (first.fetchSemanticsNode().boundsInRoot.left + last.fetchSemanticsNode().boundsInRoot.right) / 2
        assertEquals(onNodeWithTag("page").fetchSemanticsNode().boundsInRoot.center.x, actionCenter, absoluteTolerance = 1f)
        last.performClick()
        runOnIdle { assertEquals(listOf(3), calls) }
    }

    private fun assertDragAfterResize(direction: LayoutDirection) = runComposeUiTest {
        val width = mutableStateOf(360.dp)
        val selected = mutableIntStateOf(0)
        val selections = mutableListOf<Int>()
        setContent {
            DialogTestHost {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.size(600.dp, 120.dp), contentAlignment = AbsoluteAlignment.TopLeft) {
                        Box(Modifier.size(width.value, 120.dp)) {
                            GlassNavigationBar(
                                items = List(3) { GlassNavigationItem(MiuixIcons.Symbol.Search.toImageVector(), "Tab $it") },
                                selectedIndex = selected.intValue,
                                onSelect = {
                                    selections += it
                                    selected.intValue = it
                                },
                                backdrop = null,
                                defaultWindowInsetsPadding = false,
                                stroke = null,
                                shadow = null,
                            )
                        }
                    }
                }
            }
        }
        val first = onNodeWithContentDescription("Tab 0").fetchSemanticsNode().boundsInRoot.center
        val second = onNodeWithContentDescription("Tab 1").fetchSemanticsNode().boundsInRoot.center
        val delta = Offset(second.x - first.x, 0f)
        onRoot().performTouchInput { down(first) }
        runOnIdle {
            assertEquals(emptyList(), selections)
            width.value = 600.dp
        }
        waitForIdle()
        onRoot().performTouchInput { moveTo(first + delta) }
        runOnIdle { assertEquals(emptyList(), selections) }
        onRoot().performTouchInput { up() }
        onNodeWithContentDescription("Tab 1").assertIsSelected()
        runOnIdle { assertEquals(listOf(1), selections) }
    }
}
