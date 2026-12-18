// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GlassPopupItemStyleTest {
    private val surface = Color.White
    private val onSurface = Color(0xFF203040)
    private val primary = Color(0xFF3467AB)

    @Test
    fun unselectedIconUsesTheDefaultContentColor() = assertIconColor(selected = false, enabled = true, expected = onSurface)

    @Test
    fun selectedIconUsesThePrimaryColor() = assertIconColor(selected = true, enabled = true, expected = primary)

    @Test
    fun disabledIconFadesTheContentColor() = assertIconColor(
        selected = false,
        enabled = false,
        expected = onSurface.copy(alpha = 0.4f),
    )

    @Test
    fun styleOverridesTheSelectedColor() = assertIconColor(
        selected = true,
        enabled = true,
        expected = Color.Red,
        style = MiuixStyle { selected { contentColor(Color.Red) } },
    )

    private fun assertIconColor(
        selected: Boolean,
        enabled: Boolean,
        expected: Color,
        style: MiuixStyle = MiuixStyle,
    ) = runComposeUiTest {
        setContent {
            MiuixTheme(colors = lightColorScheme(primary = primary, onSurfaceContainer = onSurface)) {
                Box(Modifier.width(240.dp).background(surface)) {
                    GlassPopupItem(
                        text = "Item",
                        onClick = {},
                        modifier = Modifier.testTag("item"),
                        icon = Swatch,
                        enabled = enabled,
                        selected = selected,
                        style = style,
                    )
                }
            }
        }
        waitForIdle()
        val pixels = onNodeWithTag("item").captureToImage().toPixelMap()
        // The leading icon starts after the press inset and the row's start padding.
        val x = (GlassPopupDefaults.ItemPaddingHorizontal + 10.dp).value.toInt()
        val actual = pixels[x, pixels.height / 2]
        val want = expected.compositeOver(surface)
        assertEquals(want.red, actual.red, 2f / 255f, "red")
        assertEquals(want.green, actual.green, 2f / 255f, "green")
        assertEquals(want.blue, actual.blue, 2f / 255f, "blue")
    }
}

private val Swatch: ImageVector = ImageVector.Builder(
    name = "Swatch",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString("M0,0H24V24H0Z").toNodes(),
    fill = SolidColor(Color.Black),
).build()
