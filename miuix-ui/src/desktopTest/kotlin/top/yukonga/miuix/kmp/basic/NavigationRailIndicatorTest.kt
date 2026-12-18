// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Sidebar
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigationRailIndicatorTest {
    @Test
    fun selectionFillSurvivesDisabledStateAndClipFallback() = runComposeUiTest {
        val selected = mutableStateOf("first")
        val firstEnabled = mutableStateOf(true)
        val smooth = mutableStateOf(true)
        val icon = MiuixIcons.Symbol.Sidebar.toImageVector()
        val state = NavigationRailState(NavigationRailValue.Expanded)
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalSquircleEnabled provides smooth.value,
            ) {
                MiuixTheme(colors = lightColorScheme(surfaceContainerHigh = Color.Red)) {
                    NavigationRail(state = state, color = Color.White, defaultWindowInsetsPadding = false, showDivider = false) {
                        NavigationRailItem(
                            selected = selected.value == "first",
                            onClick = { selected.value = "first" },
                            icon = icon,
                            label = "First",
                            modifier = Modifier.testTag("first"),
                            enabled = firstEnabled.value,
                        )
                        NavigationRailItem(
                            selected = selected.value == "second",
                            onClick = { selected.value = "second" },
                            icon = icon,
                            label = "Second",
                            modifier = Modifier.testTag("second"),
                        )
                    }
                }
            }
        }

        fun fill(tag: String): Color {
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            return pixels[pixels.width - 30, pixels.height / 2]
        }
        assertEquals(Color.Red, fill("first"))
        assertEquals(Color.White, fill("second"))
        runOnIdle { firstEnabled.value = false }
        onNodeWithTag("first").assertIsNotEnabled().assertIsSelected()
        assertEquals(Color.Red, fill("first"))
        runOnIdle { smooth.value = false }
        onNodeWithTag("second").performClick().assertIsSelected()
        assertEquals(Color.White, fill("first"))
        val selectedFill = fill("second")
        assertTrue(selectedFill.red > 0.8f && selectedFill.green < 0.1f && selectedFill.blue < 0.1f)
    }
}
