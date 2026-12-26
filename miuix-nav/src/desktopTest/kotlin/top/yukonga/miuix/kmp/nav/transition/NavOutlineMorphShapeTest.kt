// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.PathHitTester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpandFrame
import top.yukonga.miuix.kmp.nav.transition.internal.NavOutlineMorph
import top.yukonga.miuix.kmp.nav.transition.internal.NavSquircleShape
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedSourceOutline
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class NavOutlineMorphShapeTest {

    @Test
    fun navSourceOutlineSupportsCurvedStarAndRejectsMultiContour() = runComposeUiTest {
        val roundedStar = GenericShape { size, _ ->
            val pts = List(10) { i ->
                val a = -PI / 2.0 + i * PI / 5.0
                val r = if (i % 2 == 0) 0.5f else 0.25f
                Offset(size.width * (0.5f + r * cos(a).toFloat()), size.height * (0.5f + r * sin(a).toFloat()))
            }
            for (i in pts.indices) {
                val pIn = pts[i] + (pts[(i + 9) % 10] - pts[i]) * 0.22f
                val pOut = pts[i] + (pts[(i + 1) % 10] - pts[i]) * 0.22f
                if (i == 0) moveTo(pIn.x, pIn.y) else lineTo(pIn.x, pIn.y)
                quadraticTo(pts[i].x, pts[i].y, pOut.x, pOut.y)
            }
            close()
        }
        val density = Density(1f)
        val size = Size(120f, 120f)
        val sourceBounds = Rect(40f, 80f, 160f, 200f)
        val sourceOutline = SharedSourceOutline()
        assertTrue(sourceOutline.update(roundedStar, size, LayoutDirection.Ltr, density))
        assertNotNull(sourceOutline.concavePolygon)
        assertTrue(sourceOutline.contains(Offset(60f, 60f)) && !sourceOutline.contains(Offset(4f, 4f)))

        val frame = NavExpandFrame(
            bounds = Rect(20f, 40f, 220f, 320f),
            origin = sourceBounds,
            sourceBounds = sourceBounds,
            scale = 1f,
            cornerRadius = 16f,
            movingRadius = 28f,
            sourceFraction = 0.08f,
            progress = 0.08f,
            hasSource = true,
        )
        val outline = NavOutlineMorph().outline(roundedStar, size, sourceBounds, frame, true, LayoutDirection.Ltr, density)
        assertTrue(outline is Outline.Generic && Offset(80f, 100f) in PathHitTester().apply { updatePath(outline.path) })

        val donut = GenericShape { s, _ ->
            addRect(Rect(0f, 0f, s.width, s.height))
            addRect(Rect(s.width * 0.25f, s.height * 0.25f, s.width * 0.75f, s.height * 0.75f))
        }
        assertFalse(SharedSourceOutline().update(donut, Size(100f, 100f), LayoutDirection.Ltr, density))

        // NavSquircleShape preserves asymmetric corners > minDim/2 as exact Outline.Rounded while keeping 999.dp pills on smooth squircle caps.
        val sectorCorner = RoundedCornerShape(topStart = 100.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 0.dp)
        val sectorOutline = assertIs<Outline.Rounded>(
            NavSquircleShape(sectorCorner, squircleEnabled = true).createOutline(Size(100f, 100f), LayoutDirection.Ltr, density),
        )
        assertEquals(100f, sectorOutline.roundRect.topLeftCornerRadius.x, 1e-3f)

        assertIs<Outline.Generic>(
            NavSquircleShape(RoundedCornerShape(999.dp), squircleEnabled = true).createOutline(Size(160f, 40f), LayoutDirection.Ltr, density),
        )

        // Real GlassShape instances extract radii accurately across non-zero, 0.dp rectangle, and RTL asymmetric corners.
        val radii = FloatArray(4)
        assertTrue(extractInterpolatableCornerRadiiPx(GlassShape(18.dp), Size(120f, 80f), LayoutDirection.Ltr, density, radii))
        for (i in 0..3) assertEquals(18f, radii[i], 1e-3f)
        assertEquals(SquircleDefaults.Extension, resolveCornerExtension(GlassShape(18.dp), squircleEnabled = true))

        assertTrue(extractInterpolatableCornerRadiiPx(GlassShape(0.dp), Size(120f, 80f), LayoutDirection.Ltr, density, radii))
        for (i in 0..3) assertEquals(0f, radii[i], 1e-3f)

        val asymmetricGlass = GlassShape(topStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp, bottomStart = 20.dp)
        assertTrue(extractInterpolatableCornerRadiiPx(asymmetricGlass, Size(120f, 80f), LayoutDirection.Rtl, density, radii))
        assertEquals(6f, radii[0], 1e-3f)
        assertEquals(20f, radii[1], 1e-3f)
    }

    // Real Path graphics for squircle outlines; Android host tests use unmocked graphics stubs.
    @Test
    fun navSquircleShapeAdaptsRoundedRectOnlyWhenSquircleEnabled() {
        val density = Density(2f)
        val size = Size(160f, 120f)
        val rounded = RoundedCornerShape(16.dp)

        assertTrue(NavSquircleShape(rounded, squircleEnabled = true).createOutline(size, LayoutDirection.Ltr, density) is Outline.Generic)
        assertTrue(NavSquircleShape(rounded, squircleEnabled = false).createOutline(size, LayoutDirection.Ltr, density) is Outline.Rounded)
        assertTrue(NavSquircleShape(CircleShape, squircleEnabled = true).createOutline(size, LayoutDirection.Ltr, density) is Outline.Rounded)
        assertTrue(NavSquircleShape(RectangleShape, squircleEnabled = true).createOutline(size, LayoutDirection.Ltr, density) is Outline.Rectangle)
    }
}
