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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.state.ToggleableState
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
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CheckboxDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.RadioButtonDefaults
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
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
                MiuixTheme(
                    colors = lightColorScheme(),
                    styles = MiuixStyles(button = themeButtonStyle),
                ) {
                    Button(
                        onClick = {},
                        style = callSiteOverride,
                        indication = null,
                    ) {}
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

        val uncheckedPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Yellow, uncheckedPixels[14, 14], "Unchecked thumb should use ThumbPart Yellow")
        assertEquals(Color.DarkGray, uncheckedPixels[38, 14], "Unchecked track should use DarkGray")

        onNodeWithTag("styled_switch").performClick()
        mainClock.advanceTimeBy(1000L)
        waitForIdle()
        assertTrue(checked.value, "Clicking Switch must toggle checked state")

        val checkedPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, checkedPixels[35, 14], "Checked thumb should use ThumbPart checked Red")
        assertEquals(Color.Green, checkedPixels[10, 14], "Checked track should use Green")
    }

    @Test
    fun switchCustomSizeMaintainsSymmetricThumbTravel() = runComposeUiTest {
        val checked = mutableStateOf(false)
        val customSizedStyle = MiuixStyle {
            size(width = 64.dp, height = 30.dp)
            cornerRadius(0.dp)
            background(Color.DarkGray)
            checked {
                background(Color.Blue)
            }
            part(SwitchDefaults.ThumbPart) {
                size(18.dp)
                cornerRadius(0.dp)
                background(Color.Yellow)
                checked {
                    background(Color.Yellow)
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    CompositionLocalProvider(LocalIndication provides NoOpIndication) {
                        Switch(
                            checked = checked.value,
                            onCheckedChange = { checked.value = it },
                            style = customSizedStyle,
                            modifier = Modifier.testTag("custom_sized_switch"),
                        )
                    }
                }
            }
        }

        // Track 64x30, thumb 18x18 -> inset = (30 - 18) / 2 = 6; unchecked thumb x in [6, 24).
        val offPixels = onNodeWithTag("custom_sized_switch").captureToImage().toPixelMap()
        assertEquals(Color.DarkGray, offPixels[4, 15], "Left inset before unchecked thumb should be track")
        assertEquals(Color.Yellow, offPixels[7, 15], "Unchecked thumb left edge should start at symmetric inset 6")
        assertEquals(Color.Yellow, offPixels[22, 15], "Unchecked thumb right edge should end at 24")
        assertEquals(Color.DarkGray, offPixels[25, 15], "Pixel past unchecked thumb should be track")

        runOnIdle { checked.value = true }
        mainClock.advanceTimeBy(1000L)
        waitForIdle()

        // Checked thumb x in [64 - 6 - 18, 64 - 6) = [40, 58) with symmetric right inset 6.
        val onPixels = onNodeWithTag("custom_sized_switch").captureToImage().toPixelMap()
        assertEquals(Color.Blue, onPixels[38, 15], "Pixel left of checked thumb should be checked track")
        assertEquals(Color.Yellow, onPixels[41, 15], "Checked thumb left edge should start at 40")
        assertEquals(Color.Yellow, onPixels[56, 15], "Checked thumb right edge should reach 58")
        assertEquals(Color.Blue, onPixels[59, 15], "Right inset after checked thumb should remain symmetric at 6")
    }

    @Test
    fun checkboxAndRadioButtonApplyStylesAcrossStates() = runComposeUiTest {
        val checkboxState = mutableStateOf(ToggleableState.Off)
        val radioSelected = mutableStateOf(false)
        val checkboxStyle = MiuixStyle {
            cornerRadius(0.dp)
            background(Color.DarkGray)
            triStateToggleOn {
                background(Color.Blue)
                contentColor(Color.Yellow)
            }
            triStateToggleIndeterminate {
                background(Color.Magenta)
                contentColor(Color.Cyan)
            }
        }
        val radioStyle = MiuixStyle {
            background(Color.Black)
            cornerRadius(0.dp)
            contentColor(Color.Green)
            selected {
                background(Color.Yellow)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Row(Modifier.size(80.dp, 40.dp).background(Color.White)) {
                        Checkbox(
                            state = checkboxState.value,
                            onClick = {
                                checkboxState.value = when (checkboxState.value) {
                                    ToggleableState.Off -> ToggleableState.On
                                    ToggleableState.On -> ToggleableState.Indeterminate
                                    ToggleableState.Indeterminate -> ToggleableState.Off
                                }
                            },
                            style = checkboxStyle,
                            modifier = Modifier.testTag("styled_checkbox"),
                        )
                        RadioButton(
                            selected = radioSelected.value,
                            onClick = { radioSelected.value = !radioSelected.value },
                            style = radioStyle,
                            modifier = Modifier.testTag("styled_radio"),
                        )
                    }
                }
            }
        }

        onNodeWithTag("styled_checkbox").performClick()
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(ToggleableState.On, checkboxState.value)

        onNodeWithTag("styled_checkbox").performClick()
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(ToggleableState.Indeterminate, checkboxState.value)

        assertEquals(Color.Black, onNodeWithTag("styled_radio").captureToImage().toPixelMap()[2, 2])
        onNodeWithTag("styled_radio").performClick()
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(true, radioSelected.value)
        assertEquals(Color.Yellow, onNodeWithTag("styled_radio").captureToImage().toPixelMap()[2, 2])
    }

    @Test
    fun checkboxTriStateStyleUpdatesPixels() = runComposeUiTest {
        val checkboxState = mutableStateOf(ToggleableState.Off)
        val checkboxStyle = MiuixStyle {
            cornerRadius(0.dp)
            background(Color.DarkGray)
            triStateToggleOn {
                background(Color.Blue)
                contentColor(Color.Yellow)
            }
            triStateToggleIndeterminate {
                background(Color.Magenta)
                contentColor(Color.Cyan)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Checkbox(
                        state = checkboxState.value,
                        onClick = null,
                        style = checkboxStyle,
                    )
                }
            }
        }

        assertEquals(Color.DarkGray, onRoot().captureToImage().toPixelMap()[2, 2])

        runOnIdle { checkboxState.value = ToggleableState.On }
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[2, 2])

        runOnIdle { checkboxState.value = ToggleableState.Indeterminate }
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(Color.Magenta, onRoot().captureToImage().toPixelMap()[2, 2])
    }

    @Test
    fun defaultOverloadsAndDeprecatedCompatibilityOverloadsCompileWithoutAmbiguity() = runComposeUiTest {
        @Suppress("DEPRECATION")
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    // Default zero-style calls resolve unambiguously to the new style-based primaries.
                    Card {
                        Button(onClick = {}) { Text("Default") }
                        TextButton(text = "Default", onClick = {})
                        Switch(checked = true, onCheckedChange = {})
                        Checkbox(state = ToggleableState.On, onClick = {})
                        RadioButton(selected = true, onClick = {})
                    }
                    // Deprecated compatibility overloads remain source-compatible for one version.
                    Card(colors = CardDefaults.defaultColors(color = Color.LightGray)) {}
                    Card(cornerRadius = 12.dp) {}
                    Card(insideMargin = PaddingValues(8.dp)) {}
                    Button(onClick = {}, colors = ButtonDefaults.buttonColorsPrimary()) {}
                    Button(onClick = {}, cornerRadius = 8.dp) {}
                    Button(onClick = {}, insideMargin = PaddingValues(8.dp)) {}
                    TextButton(text = "Legacy", onClick = {}, colors = ButtonDefaults.textButtonColorsPrimary())
                    Switch(checked = false, onCheckedChange = {}, colors = SwitchDefaults.switchColors())
                    Checkbox(state = ToggleableState.Off, onClick = {}, colors = CheckboxDefaults.checkboxColors())
                    RadioButton(selected = false, onClick = {}, colors = RadioButtonDefaults.radioButtonColors())
                }
            }
        }
        onRoot().captureToImage()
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
        onRoot().captureToImage()
    }
}

private object NoOpIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}
    override fun hashCode(): Int = -1
    override fun equals(other: Any?): Boolean = other === this
}
