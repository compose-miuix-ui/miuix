// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MiuixStyleColorSchemeModeTest {
    @Test
    fun styleFollowsDynamicColorWhenOnlyTheModeChanges() = runComposeUiTest {
        val dynamic = mutableStateOf(false)
        // An explicit palette keeps the colours equal while the enclosing mode flips.
        val colors = lightColorScheme()
        val style = MiuixStyle {
            background(if (isDynamicColor) Color.Red else Color.Blue)
            cornerRadius(0.dp)
        }
        setContent {
            val mode = if (dynamic.value) ColorSchemeMode.MonetLight else ColorSchemeMode.Light
            val controller = remember(mode) { ThemeController(colorSchemeMode = mode, keyColor = Color.Red) }
            MiuixTheme(controller = controller) {
                MiuixTheme(colors = colors) {
                    Button(onClick = {}, modifier = Modifier.size(80.dp, 48.dp).testTag("button"), style = style) {
                        Box(Modifier.size(1.dp))
                    }
                }
            }
        }

        assertFill(Color.Blue)
        runOnIdle { dynamic.value = true }
        assertFill(Color.Red)
        runOnIdle { dynamic.value = false }
        assertFill(Color.Blue)
    }

    private fun androidx.compose.ui.test.ComposeUiTest.assertFill(expected: Color) {
        waitForIdle()
        val pixels = onNodeWithTag("button").captureToImage().toPixelMap()
        val actual = pixels[4, pixels.height / 2]
        assertEquals(expected.red, actual.red, 0.02f, "red")
        assertEquals(expected.green, actual.green, 0.02f, "green")
        assertEquals(expected.blue, actual.blue, 0.02f, "blue")
    }
}
