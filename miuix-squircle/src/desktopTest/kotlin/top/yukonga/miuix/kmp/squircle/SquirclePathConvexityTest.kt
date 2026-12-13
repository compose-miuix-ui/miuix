// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathIterator
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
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
