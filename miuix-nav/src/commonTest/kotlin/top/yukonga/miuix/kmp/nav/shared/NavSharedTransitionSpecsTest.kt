// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NavSharedTransitionSpecsTest {

    @Test
    fun linearBoundsTransformHitsEndpointsAndMidpoint() {
        val start = Rect(10f, 20f, 70f, 100f)
        val end = Rect(110f, 220f, 310f, 420f)
        val transform = NavSharedDefaults.BoundsTransform

        assertEquals(start, transform.transform(start, end, 0f))
        assertEquals(end, transform.transform(start, end, 1f))
        val mid = transform.transform(start, end, 0.5f)
        assertEquals(60f, mid.left, 1e-3f)
        assertEquals(120f, mid.top, 1e-3f)
        assertEquals(190f, mid.right, 1e-3f)
        assertEquals(260f, mid.bottom, 1e-3f)
    }

    @Test
    fun arcBoundsTransformBowsInRequestedDirectionAndHitsExactEndpoints() {
        val start = Rect(0f, 0f, 40f, 40f)
        val end = Rect(200f, 200f, 280f, 280f)
        val linearMid = NavSharedDefaults.BoundsTransform.transform(start, end, 0.5f)

        val arcBelow = NavBoundsTransform.arc(NavArcMode.ArcBelow)
        assertEquals(start, arcBelow.transform(start, end, 0f))
        assertEquals(end, arcBelow.transform(start, end, 1f))
        val belowMid = arcBelow.transform(start, end, 0.5f)
        assertTrue(
            belowMid.center.y > linearMid.center.y + 10f,
            "ArcBelow midpoint Y (${belowMid.center.y}) must bow below linear midpoint Y (${linearMid.center.y})",
        )

        val arcAbove = NavBoundsTransform.arc(NavArcMode.ArcAbove)
        assertEquals(start, arcAbove.transform(start, end, 0f))
        assertEquals(end, arcAbove.transform(start, end, 1f))
        val aboveMid = arcAbove.transform(start, end, 0.5f)
        assertTrue(
            aboveMid.center.y < linearMid.center.y - 10f,
            "ArcAbove midpoint Y (${aboveMid.center.y}) must bow above linear midpoint Y (${linearMid.center.y})",
        )

        val zeroBias = NavBoundsTransform.arc(NavArcMode.ArcAbove, arcBias = 0f)
        assertEquals(linearMid, zeroBias.transform(start, end, 0.5f))

        val strongerAbove = NavBoundsTransform.arc(NavArcMode.ArcAbove, arcBias = 1.0f)
        assertTrue(
            strongerAbove.transform(start, end, 0.5f).center.y < aboveMid.center.y,
            "Higher arcBias must bend the trajectory further toward the arc corner",
        )
    }

    @Test
    fun fadeThroughEnterAndExitRespectProgressWindows() {
        val exit = NavSharedDefaults.FadeThroughExit
        val enter = NavSharedDefaults.FadeThroughEnter

        assertEquals(1f, exit.alphaAt(0f), 1e-4f)
        assertEquals(0.5f, exit.alphaAt(0.15f), 1e-4f)
        assertEquals(0f, exit.alphaAt(0.3f), 1e-4f)
        assertEquals(0f, exit.alphaAt(0.8f), 1e-4f)

        assertEquals(0f, enter.alphaAt(0f), 1e-4f)
        assertEquals(0f, enter.alphaAt(0.3f), 1e-4f)
        assertEquals(0.5f, enter.alphaAt(0.65f), 1e-4f)
        assertEquals(1f, enter.alphaAt(1f), 1e-4f)
    }

    @Test
    fun placeholderSizesReportSettledOrAnimatedDimensions() {
        val settled = IntSize(80, 40)
        val animated = IntSize(160, 120)
        assertEquals(settled, NavSharedTransitionScope.PlaceholderSize.ContentSize.calculateSize(settled, animated))
        assertEquals(animated, NavSharedTransitionScope.PlaceholderSize.AnimatedSize.calculateSize(settled, animated))
    }
}
