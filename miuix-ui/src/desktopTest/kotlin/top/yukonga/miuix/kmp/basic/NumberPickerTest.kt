// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NumberPickerTest {

    @Test
    fun dragEmitsEachCrossedValueBeforeRelease() = runComposeUiTest {
        val value = mutableIntStateOf(5)
        val changes = mutableListOf<Int>()
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = {
                    changes += it
                    value.intValue = it
                },
                range = 0..20,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        onNodeWithTag("picker").performTouchInput {
            down(center)
            // Pass touch slop without crossing an item boundary yet
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            // Drag slowly across 3 items while keeping the pointer held down
            repeat(3) {
                moveBy(Offset(0f, -itemHeightPx), delayMillis = 60)
            }
        }

        runOnIdle {
            assertEquals(listOf(6, 7, 8), changes)
            assertEquals(8, value.intValue)
        }

        // Release with zero velocity; value should stay at 8 without extra callbacks
        onNodeWithTag("picker").performTouchInput {
            up()
        }
        waitForIdle()

        runOnIdle {
            assertEquals(listOf(6, 7, 8), changes)
            assertEquals(8, value.intValue)
        }
    }

    @Test
    fun flingCommitsTargetImmediatelyAndSurvivesEarlyDismiss() = runComposeUiTest {
        val showPicker = mutableStateOf(true)
        val value = mutableIntStateOf(0)
        val changes = mutableListOf<Int>()
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            if (showPicker.value) {
                NumberPicker(
                    value = value.intValue,
                    onValueChange = {
                        changes += it
                        value.intValue = it
                    },
                    range = 0..50,
                    modifier = Modifier.testTag("picker"),
                )
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        var valueBeforeRelease = 0
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            // Quick upward flick: ~1.5 items of raw drag distance at high speed
            repeat(3) {
                moveBy(Offset(0f, -itemHeightPx * 0.5f), delayMillis = 10)
            }
            valueBeforeRelease = value.intValue
            up()
        }

        // Advance only 1 frame (fling & snap animations have barely started)
        mainClock.advanceTimeByFrame()
        val committedImmediately = value.intValue
        assertTrue(
            committedImmediately > valueBeforeRelease,
            "Expected fling target ($committedImmediately) to exceed dragged value ($valueBeforeRelease) immediately on release",
        )

        // Dismiss the picker immediately before animations can finish
        showPicker.value = false
        mainClock.advanceTimeBy(1_000L)

        assertEquals(committedImmediately, value.intValue)
        assertEquals(committedImmediately, changes.last())
    }

    @Test
    fun flingCommittedValueMatchesSettledValue() = runComposeUiTest {
        val value = mutableIntStateOf(0)
        val changes = mutableListOf<Int>()
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = {
                    changes += it
                    value.intValue = it
                },
                range = 0..50,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        mainClock.autoAdvance = false
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(3) {
                moveBy(Offset(0f, -itemHeightPx * 0.6f), delayMillis = 10)
            }
            up()
        }

        mainClock.advanceTimeByFrame()
        val committedOnRelease = value.intValue
        val countOnRelease = changes.size
        assertTrue(committedOnRelease > 2, "Expected significant fling target, got $committedOnRelease")

        // Let the entire decay + spring snap settle completely
        mainClock.advanceTimeBy(2_000L)

        assertEquals(committedOnRelease, value.intValue)
        assertEquals(countOnRelease, changes.size)
        val semanticsNode = onNodeWithTag("picker").fetchSemanticsNode()
        val description = semanticsNode.config[SemanticsProperties.ContentDescription].single()
        assertTrue(description.startsWith("$committedOnRelease,"), "Unexpected contentDescription: $description")
    }

    @Test
    fun catchingMidFlingUpdatesValueToCaughtItem() = runComposeUiTest {
        val value = mutableIntStateOf(0)
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = { value.intValue = it },
                range = 0..50,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        mainClock.autoAdvance = false
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(4) {
                moveBy(Offset(0f, -itemHeightPx * 1.2f), delayMillis = 10)
            }
            up()
        }

        mainClock.advanceTimeByFrame()
        val flingTarget = value.intValue
        assertTrue(flingTarget >= 12, "Expected high fling target, got $flingTarget")

        // Advance briefly so wheel is mid-fling, well before reaching flingTarget
        mainClock.advanceTimeBy(48L)

        // Catch the spinning wheel with a new touch past touch slop, then release cleanly
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        mainClock.advanceTimeBy(1_000L)

        assertTrue(
            value.intValue < flingTarget,
            "Expected caught value (${value.intValue}) to revert below original fling target ($flingTarget)",
        )
    }

    @Test
    fun wrapAroundDragCrossesBoundaryAndNormalizesWhenIdle() = runComposeUiTest {
        val value = mutableIntStateOf(23)
        val changes = mutableListOf<Int>()
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = {
                    changes += it
                    value.intValue = it
                },
                range = 0..23,
                wrapAround = true,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(2) {
                moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            }
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()

        runOnIdle {
            assertEquals(listOf(0, 1), changes)
            assertEquals(1, value.intValue)
        }

        // Now drag downward by 2 items back across 0 -> 23
        changes.clear()
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, touchSlop + 1f), delayMillis = 16)
            repeat(2) {
                moveBy(Offset(0f, itemHeightPx), delayMillis = 80)
            }
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()

        runOnIdle {
            assertEquals(listOf(0, 23), changes)
            assertEquals(23, value.intValue)
        }
    }

    @Test
    fun externalValueChangeSyncsWhenIdleAndCancelsActiveFling() = runComposeUiTest {
        val value = mutableIntStateOf(5)
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = { value.intValue = it },
                range = 0..50,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        // External update while idle
        runOnIdle { value.intValue = 12 }
        waitForIdle()

        // Dragging 1 item upward from 12 should emit 13
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()
        runOnIdle { assertEquals(13, value.intValue) }

        // Fling upward, then reset externally mid-fling
        mainClock.autoAdvance = false
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(4) {
                moveBy(Offset(0f, -itemHeightPx * 1.2f), delayMillis = 10)
            }
            up()
        }
        mainClock.advanceTimeBy(32L)
        assertTrue(value.intValue > 18, "Expected fling target > 18, got ${value.intValue}")

        value.intValue = 2
        mainClock.advanceTimeBy(1_000L)
        assertEquals(2, value.intValue)

        // Subsequent 1-item upward drag must start from 2 -> 3
        mainClock.autoAdvance = true
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()
        runOnIdle { assertEquals(3, value.intValue) }
    }

    @Test
    fun ignoredOnValueChangeRevertsScrollPositionAfterSettle() = runComposeUiTest {
        val reported = mutableListOf<Int>()
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = 5,
                onValueChange = { reported += it },
                range = 0..20,
                itemHeight = 42.dp,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(2) {
                moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            }
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()

        runOnIdle {
            assertEquals(listOf(6, 7), reported)
            reported.clear()
        }

        // Since parent kept value = 5, scroll position should have reverted to 5
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()

        runOnIdle {
            assertEquals(listOf(6), reported)
        }
    }

    @Test
    fun rangeShiftMidFlingRealignsIndexSpace() = runComposeUiTest {
        val value = mutableIntStateOf(5)
        val range = mutableStateOf(0..30)
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = { value.intValue = it },
                range = range.value,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        mainClock.autoAdvance = false
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(3) {
                moveBy(Offset(0f, -itemHeightPx * 0.8f), delayMillis = 10)
            }
            up()
        }
        mainClock.advanceTimeBy(32L)
        val flingTarget = value.intValue
        assertTrue(flingTarget >= 10, "Expected fling target >= 10, got $flingTarget")

        // Shift range.first while keeping flingTarget inside the new range
        range.value = 5..35
        mainClock.advanceTimeBy(1_000L)
        assertEquals(flingTarget, value.intValue)

        // Dragging 1 item upward from flingTarget must advance to flingTarget + 1
        mainClock.autoAdvance = true
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()
        runOnIdle { assertEquals(flingTarget + 1, value.intValue) }
    }

    @Test
    fun disablingMidFlingPreservesCommittedValueAndAllowsFutureDrag() = runComposeUiTest {
        val value = mutableIntStateOf(0)
        val enabled = mutableStateOf(true)
        var itemHeightPx = 0f
        var touchSlop = 0f

        setContent {
            itemHeightPx = with(LocalDensity.current) { NumberPickerDefaults.ItemHeight.toPx() }
            touchSlop = LocalViewConfiguration.current.touchSlop
            NumberPicker(
                value = value.intValue,
                onValueChange = { value.intValue = it },
                enabled = enabled.value,
                range = 0..50,
                modifier = Modifier.testTag("picker"),
            )
        }
        waitForIdle()

        mainClock.autoAdvance = false
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            repeat(3) {
                moveBy(Offset(0f, -itemHeightPx * 0.8f), delayMillis = 10)
            }
            up()
        }
        mainClock.advanceTimeBy(32L)
        val committed = value.intValue
        assertTrue(committed > 3, "Expected committed fling target > 3, got $committed")

        // Disable mid-fling, then re-enable
        enabled.value = false
        mainClock.advanceTimeBy(200L)
        assertEquals(committed, value.intValue)

        enabled.value = true
        mainClock.autoAdvance = true
        waitForIdle()

        // Dragging 1 item upward must start cleanly from committed -> committed + 1
        onNodeWithTag("picker").performTouchInput {
            down(center)
            moveBy(Offset(0f, -(touchSlop + 1f)), delayMillis = 16)
            moveBy(Offset(0f, -itemHeightPx), delayMillis = 80)
            moveBy(Offset(0f, 0f), delayMillis = 80)
            up()
        }
        waitForIdle()
        runOnIdle { assertEquals(committed + 1, value.intValue) }
    }
}
