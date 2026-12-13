// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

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
