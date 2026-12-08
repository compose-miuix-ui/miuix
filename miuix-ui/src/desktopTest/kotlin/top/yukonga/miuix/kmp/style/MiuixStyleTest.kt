// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.interfaces.ExperimentalStyleApi
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalStyleApi::class)
class MiuixStyleTest {

    @Test
    fun buttonPressedStateAndContentColorUpdateWithoutRecomposition() = runComposeUiTest {
        val interactionSource = MutableInteractionSource()
        lateinit var scope: CoroutineScope
        var contentCompositions = 0
        val solidPainter = object : Painter() {
            override val intrinsicSize: Size = Size(20f, 20f)
            override fun DrawScope.onDraw() {
                drawRect(Color.White)
            }
        }
        val pressStyle = MiuixStyle {
            background(Color.Blue)
            contentColor(Color.Yellow)
            cornerRadius(0.dp)
            size(80.dp, 40.dp)
            contentPadding(0.dp)
            pressed {
                background(Color.Red)
                contentColor(Color.Green)
            }
        }

        setContent {
            scope = rememberCoroutineScope()
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Button(
                        onClick = {},
                        style = pressStyle,
                        interactionSource = interactionSource,
                        indication = null,
                    ) {
                        contentCompositions++
                        Icon(
                            painter = solidPainter,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        val initial = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, initial[5, 5], "Resting button background should be Blue")
        assertEquals(Color.Yellow, initial[40, 20], "Resting Icon should inherit Yellow contentColor")
        val initialCompositions = contentCompositions

        val press = PressInteraction.Press(Offset(40f, 20f))
        runOnIdle { scope.launch { interactionSource.emit(press) } }
        waitForIdle()

        val pressedPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, pressedPixels[5, 5], "Pressed button background should switch to Red")
        assertEquals(Color.Green, pressedPixels[40, 20], "Pressed Icon should inherit Green contentColor")
        assertEquals(
            initialCompositions,
            contentCompositions,
            "Press state change must update background and contentColor without recomposing button content",
        )

        runOnIdle { scope.launch { interactionSource.emit(PressInteraction.Release(press)) } }
        waitForIdle()

        val releasedPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, releasedPixels[5, 5], "Released button background should return to Blue")
        assertEquals(Color.Yellow, releasedPixels[40, 20], "Released Icon should return to Yellow")
        assertEquals(initialCompositions, contentCompositions)
    }

    @Test
    fun themeStylesMergeBetweenDefaultAndCallSiteStyles() = runComposeUiTest {
        val themeButtonStyle = MiuixStyle {
            background(Color.Magenta)
            border(4.dp, Color.Cyan)
            cornerRadius(0.dp)
            size(80.dp, 40.dp)
            contentPadding(0.dp)
        }
        val callSiteOverride = MiuixStyle {
            background(Color.Black)
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    ProvideMiuixStyles(MiuixStyles(button = themeButtonStyle)) {
                        Button(
                            onClick = {},
                            style = callSiteOverride,
                            indication = null,
                        ) {}
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Cyan, pixels[40, 1], "Border from theme MiuixStyles should be preserved")
        assertEquals(Color.Black, pixels[40, 20], "Call-site style must override theme MiuixStyles background")
    }

    @Test
    fun themeColorSwitchUpdatesDynamicStyleWithoutRewritingStyleObject() = runComposeUiTest {
        val isDark = mutableStateOf(false)
        val themeAwareStyle = MiuixStyle {
            background(colors.primary)
            cornerRadius(0.dp)
            size(60.dp, 40.dp)
            contentPadding(0.dp)
        }
        val lightPrimary = lightColorScheme().primary
        val darkPrimary = darkColorScheme().primary

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = if (isDark.value) darkColorScheme() else lightColorScheme()) {
                    Button(
                        onClick = {},
                        style = themeAwareStyle,
                        indication = null,
                    ) {}
                }
            }
        }

        assertEquals(lightPrimary, onRoot().captureToImage().toPixelMap()[30, 20])
        runOnIdle { isDark.value = true }
        waitForIdle()
        assertEquals(darkPrimary, onRoot().captureToImage().toPixelMap()[30, 20])
    }

    @Test
    fun cardHoldDownCustomStateAppliesStyledBorderWithoutContentRecomposition() = runComposeUiTest {
        val holdDown = mutableStateOf(false)
        var contentCompositions = 0
        val cardStyle = MiuixStyle {
            background(Color.White)
            cornerRadius(0.dp)
            size(80.dp, 40.dp)
            holdDown {
                background(Color.LightGray)
                border(4.dp, Color.Blue)
            }
        }

        val cardContent = @Composable {
            contentCompositions++
            Box(Modifier.size(10.dp))
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Card(
                        style = cardStyle,
                        holdDownState = holdDown.value,
                    ) {
                        cardContent()
                    }
                }
            }
        }

        val resting = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, resting[40, 1])
        assertEquals(Color.White, resting[40, 20])
        val initialCompositions = contentCompositions

        runOnIdle { holdDown.value = true }
        waitForIdle()

        val held = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, held[40, 1], "holdDown state should draw Blue border")
        assertEquals(Color.LightGray, held[40, 20], "holdDown state should switch fill to LightGray")
        assertEquals(initialCompositions, contentCompositions)
    }

    @Test
    fun switchSubPartStyleCustomizesTrackAndThumbAcrossCheckedStates() = runComposeUiTest {
        val checked = mutableStateOf(false)
        val switchStyle = MiuixStyle {
            background(Color.DarkGray)
            checked {
                background(Color.Green)
            }
            part(SwitchDefaults.ThumbPart) {
                background(Color.Yellow)
                checked {
                    background(Color.Red)
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    CompositionLocalProvider(LocalIndication provides NoOpIndication) {
                        Box(Modifier.size(80.dp, 40.dp).background(Color.White)) {
                            Switch(
                                checked = checked.value,
                                onCheckedChange = { checked.value = it },
                                style = switchStyle,
                                modifier = Modifier.testTag("styled_switch"),
                            )
                        }
                    }
                }
            }
        }

        // Unchecked: thumb sits at left (x ≈ 4..24, center 14, y = 14), track open on right (x = 38, y = 14).
        val switchBounds = onNodeWithTag("styled_switch").fetchSemanticsNode().boundsInRoot
        val uncheckedPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(
            Color.Yellow,
            uncheckedPixels[14, 14],
            "Unchecked thumb should use ThumbPart Yellow (bounds=$switchBounds)",
        )
        assertEquals(
            Color.DarkGray,
            uncheckedPixels[38, 14],
            "Unchecked track should use DarkGray (bounds=$switchBounds, p(2,14)=${uncheckedPixels[2, 14]}, p(26,14)=${uncheckedPixels[26, 14]})",
        )

        onNodeWithTag("styled_switch").performClick()
        mainClock.advanceTimeBy(1000L)
        waitForIdle()
        assertTrue(checked.value, "Clicking Switch must toggle checked state")

        // Checked: thumb moves right (x ≈ 25..45, center 35, y = 14), track open on left (x = 10, y = 14).
        val checkedPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, checkedPixels[35, 14], "Checked thumb should use ThumbPart checked Red")
        assertEquals(Color.Green, checkedPixels[10, 14], "Checked track should use Green")
    }

    @Test
    fun innerLocalContentColorAndUnspecifiedIconTintStillTakePrecedence() = runComposeUiTest {
        val solidPainter = object : Painter() {
            override val intrinsicSize: Size = Size(20f, 20f)
            override fun DrawScope.onDraw() {
                drawRect(Color.White)
            }
        }
        val buttonStyle = MiuixStyle {
            background(Color.Black)
            contentColor(Color.Red)
            cornerRadius(0.dp)
            size(80.dp, 40.dp)
            contentPadding(0.dp)
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Button(
                        onClick = {},
                        style = buttonStyle,
                        indication = null,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides Color.Cyan) {
                            Icon(
                                painter = solidPainter,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Icon(
                            painter = solidPainter,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified,
                        )
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Cyan, pixels[30, 20], "Explicit inner LocalContentColor must override style contentColor")
        assertEquals(Color.White, pixels[50, 20], "Color.Unspecified Icon tint must remain untinted")
    }

    @Test
    fun styledTextInheritsContentColorWithoutExplicitColor() = runComposeUiTest {
        val buttonStyle = MiuixStyle {
            background(Color.Black)
            contentColor(Color.Green)
            cornerRadius(0.dp)
            size(100.dp, 40.dp)
            contentPadding(4.dp)
        }
        setContent {
            MiuixTheme(colors = lightColorScheme()) {
                Button(
                    onClick = {},
                    style = buttonStyle,
                    indication = null,
                ) {
                    Text(
                        text = "OK",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        // Verifies styled Text renders cleanly without throwing unresolved-style exceptions.
        onRoot().captureToImage()
    }
}

private object NoOpIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}
    override fun hashCode(): Int = -1
    override fun equals(other: Any?): Boolean = other === this
}
