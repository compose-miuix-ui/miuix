// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassTextFieldFocusTest {
    private val colours = lightColorScheme().copy(primary = Color(0xFF00AA00))

    @Test
    fun focusedFieldDrawsThePrimaryBorder() = runComposeUiTest {
        setField { GlassTextField(state = rememberTextFieldState(), modifier = it) }
        assertFocusBorder(colours.primary)
    }

    @Test
    @Suppress("DEPRECATION")
    fun legacyBorderColourDrawsTheFocusBorder() = runComposeUiTest {
        setField {
            GlassTextField(
                state = rememberTextFieldState(),
                modifier = it,
                colors = GlassTextFieldDefaults.textFieldColors(borderColor = Color.Red),
            )
        }
        assertFocusBorder(Color.Red)
    }

    private fun ComposeUiTest.setField(content: @Composable (Modifier) -> Unit) {
        setContent {
            MiuixTheme(colors = colours) {
                Box(Modifier.size(320.dp, 120.dp)) {
                    content(Modifier.size(300.dp, 56.dp).testTag(TAG))
                }
            }
        }
        waitForIdle()
    }

    private fun ComposeUiTest.assertFocusBorder(expected: Color) {
        onNodeWithTag(TAG).requestFocus()
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        val pixels = onNodeWithTag(TAG).captureToImage().toPixelMap()
        // Midway along the top edge, inside the 2dp border.
        val actual = pixels[pixels.width / 2, 1]
        val close = abs(expected.red - actual.red) < 0.05f &&
            abs(expected.green - actual.green) < 0.05f &&
            abs(expected.blue - actual.blue) < 0.05f
        assertTrue(close, "focus border: expected $expected, got $actual")
    }

    private companion object {
        const val TAG = "field"
    }
}
