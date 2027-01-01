// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.color.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OkHsvTransformsTest {
    private fun assertRoundTrips(color: Color) {
        val (h, s, v) = Transforms.colorToOkhsv(color)
        assertTrue(h.isFinite() && s.isFinite() && v.isFinite(), "$color -> h=$h s=$s v=$v")
        assertEquals(color.toArgb(), Transforms.okhsvToColor(h, s, v).toArgb(), "$color -> h=$h s=$s v=$v")
    }

    @Test
    fun blackAndEveryGrayRoundTrip() {
        for (level in 0..255) assertRoundTrips(Color(level, level, level))
    }

    @Test
    fun chromaticColorsStillRoundTrip() {
        assertRoundTrips(Color(0xFF3482FF))
        assertRoundTrips(Color(0xFFEBEAEA))
    }

    @Test
    fun zeroValueIsBlackWithFiniteChannels() {
        for (saturation in listOf(0f, 0.5f, 1f)) {
            val rgb = Transforms.okhsvToSrgb(0.3f, saturation, 0f)
            assertTrue(rgb.all { it == 0f }, "s=$saturation -> ${rgb.toList()}")
        }
    }
}
