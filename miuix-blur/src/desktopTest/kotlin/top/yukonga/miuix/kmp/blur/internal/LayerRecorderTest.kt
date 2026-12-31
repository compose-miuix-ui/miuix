// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur.internal

import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LayerRecorderTest {

    @Test
    fun backdropTextureSizeAlwaysCoversNonMultipleExtents() {
        // 1220px width at scale=16 -> 76.25 -> must round up to 77 (77 * 16 = 1232 >= 1220),
        // not 76 (76 * 16 = 1216, which left a 4px unpainted right strip on Android HWUI).
        assertEquals(IntSize(77, 57), backdropTextureSize(1220f, 900f, 16f))
        assertEquals(IntSize(74, 27), backdropTextureSize(1175f, 420f, 16f))
        assertEquals(IntSize(76, 76), backdropTextureSize(1206f, 1206f, 16f))
        assertEquals(IntSize(129, 95), backdropTextureSize(1220f, 900f, 9.513657f))

        // Fractional full extents must not be truncated before division.
        assertEquals(IntSize(101, 201), backdropTextureSize(100.25f, 200.5f, 1f))
        assertEquals(IntSize(76, 76), backdropTextureSize(1200.25f, 1200.25f, 16f))

        // Exact multiples keep exact dimensions with zero extra texels.
        assertEquals(IntSize(75, 90), backdropTextureSize(1200f, 1440f, 16f))
        assertEquals(IntSize(80, 68), backdropTextureSize(1280f, 1080f, 16f))

        // Sub-texel extents clamp to at least 1px.
        assertEquals(IntSize(1, 1), backdropTextureSize(0f, 4f, 16f))
    }

    @Test
    fun backdropCoveredTexelsStaysInsideFullyCoveredRegion() {
        val tex1220 = backdropTextureSize(1220f, 900f, 16f)
        assertEquals(76, backdropCoveredTexels(1220f, 16f, tex1220.width))
        assertEquals(56, backdropCoveredTexels(900f, 16f, tex1220.height))

        val tex1080 = backdropTextureSize(1080f, 1200f, 16f)
        assertEquals(67, backdropCoveredTexels(1080f, 16f, tex1080.width))
        assertEquals(75, backdropCoveredTexels(1200f, 16f, tex1080.height))

        // Sub-texel extents still clamp to 1 so maxCoord >= 0.5f.
        assertEquals(1, backdropCoveredTexels(4f, 16f, 1))
        assertEquals(1, backdropCoveredTexels(0f, 16f, 1))

        val scales = listOf(1f, 1.6817929f, 4f, 8f, 9.513657f, 16f)
        val widths = listOf(1080f, 1170f, 1175f, 1200f, 1206f, 1220f, 1260f, 1280f, 1440f)
        for (scale in scales) {
            for (width in widths) {
                val tex = backdropTextureSize(width, width, scale)
                assertTrue(
                    tex.width * scale >= width,
                    "texWidth=${tex.width} * scale=$scale < width=$width",
                )
                val covered = backdropCoveredTexels(width, scale, tex.width)
                assertTrue(covered in 1..tex.width)
                assertTrue(
                    covered * scale <= width + 1e-3f,
                    "covered=$covered * scale=$scale exceeds width=$width",
                )
            }
        }
    }
}
