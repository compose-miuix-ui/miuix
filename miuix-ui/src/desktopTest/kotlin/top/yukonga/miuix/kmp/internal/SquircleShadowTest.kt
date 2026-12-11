// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SquircleShadowTest {
    @Test
    fun shadowRemainsVisibleWhenSurfaceExceedsSmoothShadowLimit() = runComposeUiTest {
        val surfaceHeight = mutableStateOf(96.dp)
        val smoothCorners = mutableStateOf(true)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f), LocalSquircleEnabled provides smoothCorners.value) {
                Column(
                    Modifier
                        .size(128.dp, 128.dp)
                        .testTag("viewport")
                        .background(Color.White)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    Box(
                        Modifier
                            .size(96.dp, surfaceHeight.value)
                            .squircleDropShadow(16.dp, Shadow(radius = 8.dp, color = Color.Black))
                            .background(Color.White),
                    )
                }
            }
        }

        val viewport = onNodeWithTag("viewport")
        fun assertShadowVisible(message: String) {
            val image = viewport.captureToImage().toPixelMap()
            assertTrue(image[14, 64].red < 0.9f, message)
        }

        assertShadowVisible("The smooth shadow should be visible before growth")
        runOnIdle { surfaceHeight.value = 4200.dp }
        assertShadowVisible("An oversized surface should retain a rounded shadow")
        runOnIdle { surfaceHeight.value = 96.dp }
        assertShadowVisible("Shrinking the surface should restore the smooth shadow")
        runOnIdle { smoothCorners.value = false }
        assertShadowVisible("Disabling smooth corners should retain the original rounded shadow")
    }

    @Test
    fun smoothShadowOffsetKeepsItsPhysicalDirectionInRtl() = runComposeUiTest {
        val layoutDirection = mutableStateOf(LayoutDirection.Ltr)
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides layoutDirection.value,
                LocalSquircleEnabled provides true,
            ) {
                Box(Modifier.size(96.dp).testTag("viewport").background(Color.White).padding(24.dp)) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .squircleDropShadow(
                                16.dp,
                                Shadow(radius = 8.dp, color = Color.Black, spread = 3.dp, offset = DpOffset(8.dp, 0.dp)),
                            )
                            .background(Color.White),
                    )
                }
            }
        }

        val viewport = onNodeWithTag("viewport")
        val ltr = viewport.captureToImage().toPixelMap()
        assertTrue(ltr[76, 48].red < ltr[19, 48].red, "A positive offset should cast the darker shadow to the right")

        runOnIdle { layoutDirection.value = LayoutDirection.Rtl }
        val rtl = viewport.captureToImage().toPixelMap()
        assertEquals(ltr[19, 48], rtl[19, 48])
        assertEquals(ltr[76, 48], rtl[76, 48])
    }
}
