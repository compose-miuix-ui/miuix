// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathIterator
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SquirclePathConvexityTest {

    @Test
    fun squirclePathIsConvexAcrossSizesRadiiAndExtensions() = runComposeUiTest {
        val sizes = listOf(
            80f to 80f,
            160f to 160f,
            240f to 120f,
            120f to 240f,
            375f to 210f,
            1080f to 2400f,
            40f to 40f,
        )
        val radii = listOf(0f, 4f, 12f, 16f, 20f, 24f, 40f, 80f, 200f)
        val extensions = listOf(1.0f, 1.05f, 1.1f, 1.25f, 1.5f, 1.8f, 2.0f)

        for ([w, h] in sizes) {
            for (r in radii) {
                for (ext in extensions) {
                    val path = Path().apply {
                        addSquircleRect(w, h, r, extension = ext, squircleEnabled = true)
                    }
                    assertTrue(
                        path.isConvex,
                        "Expected convex path for w=$w h=$h r=$r ext=$ext; diagnostics=${diagnoseConvexity(path)}",
                    )
                }
            }
        }
    }

    @Test
    fun squirclePathIsConvexForAsymmetricCorners() = runComposeUiTest {
        val cases = listOf(
            floatArrayOf(16f, 16f, 0f, 0f),
            floatArrayOf(0f, 0f, 16f, 16f),
            floatArrayOf(24f, 8f, 32f, 4f),
            floatArrayOf(40f, 0f, 40f, 0f),
        )
        for (corners in cases) {
            for (ext in listOf(1.1f, 1.5f, 2.0f)) {
                val path = Path().apply {
                    addSquircleRect(
                        width = 200f,
                        height = 140f,
                        topLeft = corners[0],
                        topRight = corners[1],
                        bottomRight = corners[2],
                        bottomLeft = corners[3],
                        extension = ext,
                        squircleEnabled = true,
                    )
                }
                assertTrue(
                    path.isConvex,
                    "Expected convex asymmetric path for corners=${corners.toList()} ext=$ext; diagnostics=${diagnoseConvexity(path)}",
                )
            }
        }
    }

    @Test
    fun squirclePathIsConvexForSubPixelRadiiLargeSurfacesAndNearCapsules() = runComposeUiTest {
        val largeSizes = listOf(
            1080f to 2400f,
            4096f to 8192f,
            16384f to 32768f,
        )
        val tinyRadii = listOf(1e-4f, 0.01f, 0.05f, 0.1f, 0.25f, 0.5f, 1f, 2f)
        val extensions = listOf(1.001f, 1.01f, 1.05f, 1.1f, 1.5f, 2.0f)

        for ([w, h] in largeSizes) {
            for (r in tinyRadii) {
                for (ext in extensions) {
                    val path = Path().apply {
                        addSquircleRect(w, h, r, extension = ext, squircleEnabled = true)
                    }
                    assertTrue(
                        path.isConvex,
                        "Expected convex path for large surface w=$w h=$h r=$r ext=$ext; diagnostics=${diagnoseConvexity(path)}",
                    )
                }
            }
        }

        val nearCapsules = listOf(
            Triple(300f, 40.001f, 20f),
            Triple(300f, 40.02f, 20f),
            Triple(300f, 40.5f, 20f),
            Triple(40.005f, 2400f, 20f),
            Triple(80.01f, 80.02f, 40f),
        )
        for ([w, h, r] in nearCapsules) {
            for (ext in extensions) {
                val path = Path().apply {
                    addSquircleRect(w, h, r, extension = ext, squircleEnabled = true)
                }
                assertTrue(
                    path.isConvex,
                    "Expected convex near-capsule path for w=$w h=$h r=$r ext=$ext; diagnostics=${diagnoseConvexity(path)}",
                )
            }
        }
    }

    @Test
    fun squirclePathPreservesCornerAnchorsForFractionalInputs() = runComposeUiTest {
        // Explicit fractional regressions including the large-surface and daily-size failure cases.
        val explicitCases = listOf(
            floatArrayOf(4690.6035f, 11904.464f, 1581.369f, 1.6920893f),
            floatArrayOf(1131.54f, 1101.25f, 363.82f, 1.4020f),
            floatArrayOf(363.05f, 410.50f, 91.63f, 1.7489f),
        )
        for (c in explicitCases) {
            assertConvexAndSymmetricAnchors(c[0], c[1], c[2], c[3])
        }

        // Deterministic fractional sweep across typical sizes and the full extension range.
        val rng = Random(42)
        repeat(500) {
            val w = 40f + rng.nextFloat() * 2000f
            val h = 40f + rng.nextFloat() * 2000f
            val r = 4f + rng.nextFloat() * (minOf(w, h) * 0.5f - 4f)
            val ext = 1.01f + rng.nextFloat() * 0.99f
            assertConvexAndSymmetricAnchors(w, h, r, ext)
        }
    }

    @Test
    fun squirclePathPreservesNeighborSegmentsWhenQuantizedAnchorsCoincide() = runComposeUiTest {
        val extremeQuantized = listOf(
            65536f to 65536f,
            65536f to 4096f,
            4096f to 65536f,
            32768f to 128f,
            128f to 32768f,
        )
        val ulpBoundaryRadii = listOf(0.003f, 0.005f, 0.0065f, 0.007f, 0.01f, 0.015f, 0.025f, 0.05f)
        val extensions = listOf(1.1f, 1.5f, 2.0f)

        for ([w, h] in extremeQuantized) {
            for (r in ulpBoundaryRadii) {
                for (ext in extensions) {
                    val path = Path().apply {
                        addSquircleRect(w, h, r, extension = ext, squircleEnabled = true)
                    }
                    assertTrue(
                        path.isConvex,
                        "Expected convex quantized path for w=$w h=$h r=$r ext=$ext; diagnostics=${diagnoseConvexity(path)}",
                    )
                    val cubicEnds = collectCubicEnds(path)
                    assertEquals(24, cubicEnds.size)
                }
            }
        }

        // At w=h=65536, r=0.0065, ext=1.5, BR's anchor 15 and anchor 18 quantize to the same Float32
        // point while anchor 12 remains distinct and strictly convex; anchor 15 must not snap back to 12.
        val coincidingTerminalPath = Path().apply {
            addSquircleRect(65536f, 65536f, 0.0065f, extension = 1.5f, squircleEnabled = true)
        }
        assertTrue(coincidingTerminalPath.isConvex)
        val ends = collectCubicEnds(coincidingTerminalPath)
        assertEquals(ends[11], ends[10], "Coinciding terminal anchor 15 should stay at anchor 18 instead of snapping back to anchor 12")
        for (k in 0 until 5) {
            val a = ends[6 + k]
            val mirror = ends[6 + (4 - k)]
            assertEquals(65536f - a.first, 65536f - mirror.second)
            assertEquals(65536f - a.second, 65536f - mirror.first)
        }
    }

    @Test
    fun canonicalUnitCornerCacheMatchesAlternatingCardsAndCapsules() = runComposeUiTest {
        val specs = listOf(
            floatArrayOf(360f, 200f, 24f, SquircleDefaults.Extension),
            floatArrayOf(300f, 64f, 32f, SquircleDefaults.Extension),
            floatArrayOf(64f, 300f, 32f, SquircleDefaults.Extension),
            floatArrayOf(360f, 200f, 24f, 1.5f),
            floatArrayOf(300f, 64f, 32f, 1.5f),
        )
        val baseline = specs.map { spec ->
            val path = Path().apply { addSquircleRect(spec[0], spec[1], spec[2], extension = spec[3]) }
            assertTrue(path.isConvex, "Baseline path must be convex for ${spec.toList()}")
            collectCubicEnds(path)
        }
        repeat(4) {
            for ((index, spec) in specs.withIndex()) {
                val path = Path().apply { addSquircleRect(spec[0], spec[1], spec[2], extension = spec[3]) }
                assertTrue(path.isConvex, "Alternating path must be convex for ${spec.toList()}")
                assertEquals(baseline[index], collectCubicEnds(path), "Cached unit corner drifted for ${spec.toList()}")
            }
        }
    }

    /** Verifies convexity, 45° diagonal anchor accuracy, and 4-corner anchor symmetry without snapping distortion. */
    private fun assertConvexAndSymmetricAnchors(
        width: Float,
        height: Float,
        radius: Float,
        extension: Float,
    ) {
        val path = Path().apply {
            addSquircleRect(width, height, radius, extension = extension, squircleEnabled = true)
        }
        assertTrue(
            path.isConvex,
            "Expected convex path for w=$width h=$height r=$radius ext=$extension; diagnostics=${diagnoseConvexity(path)}",
        )

        val cubicEnds = collectCubicEnds(path)
        assertEquals(24, cubicEnds.size, "Expected 6 cubics per corner for w=$width h=$height r=$radius ext=$extension")

        // The 45° diagonal anchor is the 3rd cubic endpoint of each corner, inset by r * (1 - sqrt(2)/2).
        val clampedR = radius.coerceAtMost(minOf(width, height) * 0.5f)
        val expectedInset = clampedR * 0.29289323f
        val expectedDiagonals = listOf(
            (width - expectedInset) to expectedInset,
            (width - expectedInset) to (height - expectedInset),
            expectedInset to (height - expectedInset),
            expectedInset to expectedInset,
        )
        val anchorTol = maxOf(0.05f, maxOf(width, height) * 1e-4f)
        for (corner in 0 until 4) {
            val actual = cubicEnds[corner * 6 + 2]
            val expected = expectedDiagonals[corner]
            val err = hypot((actual.first - expected.first).toDouble(), (actual.second - expected.second).toDouble())
            assertTrue(
                err <= anchorTol,
                "Corner $corner diagonal anchor shifted by $err px (actual=$actual expected=$expected) " +
                    "for w=$width h=$height r=$radius ext=$extension",
            )
        }

        // Verify all 5 interior cubic anchors stay mirror-symmetric across all four corners.
        for (k in 0 until 5) {
            val tr = cubicEnds[k]
            val br = cubicEnds[6 + (4 - k)]
            val bl = cubicEnds[12 + k]
            val tl = cubicEnds[18 + (4 - k)]
            val trLocalX = width - tr.first
            val trLocalY = tr.second
            val brLocalX = width - br.first
            val brLocalY = height - br.second
            val blLocalX = bl.first
            val blLocalY = height - bl.second
            val tlLocalX = tl.first
            val tlLocalY = tl.second
            assertTrue(
                abs(trLocalX - brLocalX) <= anchorTol &&
                    abs(trLocalY - brLocalY) <= anchorTol &&
                    abs(trLocalX - blLocalX) <= anchorTol &&
                    abs(trLocalY - blLocalY) <= anchorTol &&
                    abs(trLocalX - tlLocalX) <= anchorTol &&
                    abs(trLocalY - tlLocalY) <= anchorTol,
                "Asymmetric corner anchor k=$k for w=$width h=$height r=$radius ext=$extension: " +
                    "TR=($trLocalX,$trLocalY) BR=($brLocalX,$brLocalY) BL=($blLocalX,$blLocalY) TL=($tlLocalX,$tlLocalY)",
            )
        }
    }

    private fun collectCubicEnds(path: Path): List<Pair<Float, Float>> {
        val cubicEnds = mutableListOf<Pair<Float, Float>>()
        val it = PathIterator(path)
        val buf = FloatArray(8)
        while (it.hasNext()) {
            if (it.next(buf, 0) == PathSegment.Type.Cubic) {
                cubicEnds.add(buf[6] to buf[7])
            }
        }
        return cubicEnds
    }

    private fun diagnoseConvexity(path: Path): String {
        val pts = mutableListOf<Pair<Float, Float>>()
        val it = PathIterator(path)
        val buf = FloatArray(8)
        while (it.hasNext()) {
            when (it.next(buf, 0)) {
                PathSegment.Type.Move -> pts.add(buf[0] to buf[1])

                PathSegment.Type.Line -> pts.add(buf[2] to buf[3])

                PathSegment.Type.Cubic -> {
                    pts.add(buf[2] to buf[3])
                    pts.add(buf[4] to buf[5])
                    pts.add(buf[6] to buf[7])
                }

                else -> Unit
            }
        }
        val bad = mutableListOf<String>()
        for (i in pts.indices) {
            val a = pts[i]
            val b = pts[(i + 1) % pts.size]
            val c = pts[(i + 2) % pts.size]
            val dx1 = b.first - a.first
            val dy1 = b.second - a.second
            val dx2 = c.first - b.first
            val dy2 = c.second - b.second
            val cross = dx1 * dy2 - dy1 * dx2
            if (cross < 0f) {
                bad.add("idx=$i cross=$cross a=$a b=$b c=$c")
            }
        }
        return "pts=${pts.size} negCross=${bad.take(6)}"
    }
}
