// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathHitTester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedCustomToRoundedMorph
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SharedShapeMorphTest {

    private fun starShape(rounded: Boolean = false): Shape = GenericShape { size, _ ->
        val pts = List(10) { i ->
            val a = -PI / 2.0 + i * PI / 5.0
            val r = if (i % 2 == 0) 0.5f else 0.25f
            Offset(size.width * (0.5f + r * cos(a).toFloat()), size.height * (0.5f + r * sin(a).toFloat()))
        }
        if (!rounded) {
            pts.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        } else {
            for (i in pts.indices) {
                val pIn = pts[i] + (pts[(i + 9) % 10] - pts[i]) * 0.2f
                val pOut = pts[i] + (pts[(i + 1) % 10] - pts[i]) * 0.2f
                if (i == 0) moveTo(pIn.x, pIn.y) else lineTo(pIn.x, pIn.y)
                quadraticTo(pts[i].x, pts[i].y, pOut.x, pOut.y)
            }
        }
        close()
    }

    @Test
    fun morphsConvexAndStarShapesToRoundedRectAndRejectsHoles() = runComposeUiTest {
        val density = Density(1f)
        val size = Size(160f, 160f)
        val morph = SharedCustomToRoundedMorph()
        val out = Path()
        val asymmetricCorners = floatArrayOf(24f, 0f, 32f, 8f)
        for (src in listOf(starShape(), starShape(rounded = true), CutCornerShape(24.dp))) {
            assertTrue(morph.morphToRoundedRect(src, size, size, asymmetricCorners, true, 0.5f, LayoutDirection.Ltr, density, out))
            val tester = PathHitTester().apply { updatePath(out) }
            assertTrue(Offset(80f, 80f) in tester && Offset(2f, 2f) !in tester)
        }
        val donut = GenericShape { s, _ ->
            addRect(Rect(0f, 0f, s.width, s.height))
            addRect(Rect(s.width * 0.25f, s.height * 0.25f, s.width * 0.75f, s.height * 0.75f))
        }
        assertFalse(morph.morphToRoundedRect(donut, size, size, asymmetricCorners, false, 0.5f, LayoutDirection.Ltr, density, out))
    }

    @Test
    fun sharedBoundsHostMorphsStarIntoSquareContinuously() = runComposeUiTest {
        var progress by mutableFloatStateOf(0.05f)
        val star = starShape()
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedTransitionHost(modifier = Modifier.size(200.dp), state = rememberSharedTransitionHostState()) {
                    BindSharedTransition(true, "star-morph", "star", "card", { progress })
                    SharedTransitionScopeBox("star", Modifier.fillMaxSize()) {
                        Box(Modifier.align(Alignment.Center).size(160.dp).sharedBounds("s", Color.Red, shape = star).clip(star).background(Color.Red))
                    }
                    SharedTransitionScopeBox("card", Modifier.fillMaxSize()) {
                        Box(Modifier.align(Alignment.Center).size(160.dp).sharedBounds("s", Color.Red).background(Color.Red))
                    }
                }
            }
        }
        waitForIdle()
        val early = onRoot().captureToImage().toPixelMap()
        assertTrue(early[100, 100].red > 0.8f && early[145, 55].red < 0.2f)

        progress = 0.45f
        waitForIdle()
        val mid = onRoot().captureToImage().toPixelMap()
        var earlyRed = 0
        var midRed = 0
        for (y in 20 until 180 step 2) {
            for (x in 20 until 180 step 2) {
                if (early[x, y].red > 0.8f) earlyRed++
                if (mid[x, y].red > 0.8f) midRed++
            }
        }
        assertTrue(midRed > earlyRed + 200, "Expected continuous morph before t=0.5 (early=$earlyRed, mid=$midRed)")
    }

    @OptIn(InternalSharedTransitionApi::class)
    @Test
    fun customCornerBasedShapeExtractsAsymmetricRadiiAndSkipsGenericOutlineAllocations() {
        val density = Density(1f)
        val out = FloatArray(4)

        // Asymmetric Outline.Rounded allocates a platform Path internally on Android, so this
        // custom CornerBasedShape extraction check lives in desktopTest rather than commonTest.
        val customCornerBased = object : CornerBasedShape(CornerSize(18.dp), CornerSize(6.dp), CornerSize(6.dp), CornerSize(18.dp)) {
            override fun createOutline(size: Size, topStart: Float, topEnd: Float, bottomEnd: Float, bottomStart: Float, layoutDirection: LayoutDirection): Outline {
                val isLtr = layoutDirection == LayoutDirection.Ltr
                return Outline.Rounded(
                    RoundRect(
                        rect = Rect(0f, 0f, size.width, size.height),
                        topLeft = CornerRadius(if (isLtr) topStart else topEnd),
                        topRight = CornerRadius(if (isLtr) topEnd else topStart),
                        bottomRight = CornerRadius(if (isLtr) bottomEnd else bottomStart),
                        bottomLeft = CornerRadius(if (isLtr) bottomStart else bottomEnd),
                    ),
                )
            }

            override fun copy(topStart: CornerSize, topEnd: CornerSize, bottomEnd: CornerSize, bottomStart: CornerSize): CornerBasedShape = this
        }
        assertTrue(extractInterpolatableCornerRadiiPx(customCornerBased, Size(120f, 80f), LayoutDirection.Rtl, density, out))
        assertTrue(abs(out[0] - 6f) <= 0.01f)
        assertTrue(abs(out[1] - 18f) <= 0.01f)
        assertEquals(SquircleDefaults.Extension, resolveCornerExtension(customCornerBased, squircleEnabled = true))

        var genericOutlineAllocations = 0
        val countingGenericShape = object : Shape {
            override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
                genericOutlineAllocations++
                return Outline.Generic(Path())
            }
        }
        assertFalse(extractInterpolatableCornerRadiiPx(countingGenericShape, Size(120f, 80f), LayoutDirection.Ltr, density, out))
        assertEquals(0, genericOutlineAllocations, "Generic custom shapes must not allocate Path inside extractInterpolatableCornerRadiiPx")
    }
}
