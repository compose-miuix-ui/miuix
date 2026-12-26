// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassCardOpaqueTest {
    // A black page makes the translucent fill clearly darker than the opaque one.
    private val colours = lightColorScheme().copy(surfaceContainer = Color(0xFF00AA00))

    @Test
    fun cardFollowsTheSheetSwitchingToOpaqueCards() = runComposeUiTest {
        val opaque = mutableStateOf(false)
        setContent {
            MiuixTheme(colors = colours) {
                Box(Modifier.size(200.dp, 120.dp)) {
                    CompositionLocalProvider(LocalGlassSheetOpaqueCards provides opaque.value) {
                        GlassCard(modifier = Modifier.size(160.dp, 80.dp).testTag(TAG)) {}
                    }
                }
            }
        }

        assertFill(translucent = true)
        runOnIdle { opaque.value = true }
        assertFill(translucent = false)
        runOnIdle { opaque.value = false }
        assertFill(translucent = true)
    }

    private fun ComposeUiTest.assertFill(translucent: Boolean) {
        waitForIdle()
        val pixels = onNodeWithTag(TAG).captureToImage().toPixelMap()
        val actual = pixels[pixels.width / 2, pixels.height / 2]
        // The capture has no page behind the card, so the translucent fill keeps its alpha < 1.
        val isOpaque = abs(actual.alpha - 1f) < 0.02f && abs(actual.green - colours.surfaceContainer.green) < 0.03f
        assertTrue(isOpaque != translucent, "translucent=$translucent, got $actual")
    }

    private companion object {
        const val TAG = "card"
    }
}
