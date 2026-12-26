// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.BreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbBarDefaults
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CheckboxDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.HorizontalScrollBar
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ListPopupContent
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.NumberPickerDefaults
import top.yukonga.miuix.kmp.basic.PlainTooltip
import top.yukonga.miuix.kmp.basic.PopupLayoutPosition
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.RadioButtonDefaults
import top.yukonga.miuix.kmp.basic.RangeSlider
import top.yukonga.miuix.kmp.basic.RichTooltip
import top.yukonga.miuix.kmp.basic.RichTooltipBox
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBarDefaults
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Snackbar
import top.yukonga.miuix.kmp.basic.SnackbarData
import top.yukonga.miuix.kmp.basic.SnackbarDefaults
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarVisuals
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.TooltipDefaults
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.VerticalSlider
import top.yukonga.miuix.kmp.basic.horizontalScrollBar
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import top.yukonga.miuix.kmp.window.WindowCascadingListPopup
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.window.WindowListPopup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame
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
                    styles = MiuixStyles { button = themeButtonStyle },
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
                    // Batch 2 primary & deprecated compatibility overloads.
                    val tfState = rememberTextFieldState()
                    IconButton(onClick = {}) {}
                    IconButton(onClick = {}, backgroundColor = Color.Gray) {}
                    IconButton(onClick = {}, cornerRadius = 8.dp) {}
                    FloatingActionButton(onClick = {}) {}
                    FloatingActionButton(onClick = {}, shape = RoundedCornerShape(12.dp)) {}
                    FloatingActionButton(onClick = {}, containerColor = Color.Blue) {}
                    Surface {}
                    Surface(onClick = {}) {}
                    Surface(shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color.Gray)) {}
                    Surface(color = Color.White) {}
                    Surface(onClick = {}, color = Color.White) {}
                    TabRow(tabs = listOf("A", "B"), selectedTabIndex = 0, onTabSelected = {})
                    TabRow(tabs = listOf("A", "B"), selectedTabIndex = 0, onTabSelected = {}, colors = TabRowDefaults.tabRowColors())
                    TabRowWithContour(tabs = listOf("A", "B"), selectedTabIndex = 0, onTabSelected = {})
                    TabRowWithContour(tabs = listOf("A", "B"), selectedTabIndex = 0, onTabSelected = {}, cornerRadius = 6.dp)
                    TextField(state = tfState)
                    TextField(state = tfState, colors = TextFieldDefaults.textFieldColors())
                    TextField(state = tfState, cornerRadius = 8.dp)
                    TextField(state = tfState, insideMargin = DpSize(12.dp, 10.dp))
                    // Batch 3 primary & deprecated compatibility overloads.
                    val fakeSnackbar = object : SnackbarData {
                        override val visuals = SnackbarVisuals("Msg", "Ok", true, SnackbarDuration.Short)
                        override suspend fun dismiss() = Unit
                        override suspend fun performAction() = Unit
                    }
                    Badge()
                    Badge { Text("8") }
                    Badge(containerColor = Color.Red)
                    Badge(contentColor = Color.White) { Text("8") }
                    HorizontalDivider()
                    HorizontalDivider(thickness = Dp.Hairline)
                    HorizontalDivider(color = Color.Gray)
                    VerticalDivider(Modifier.size(4.dp, 20.dp))
                    VerticalDivider(Modifier.size(4.dp, 20.dp), thickness = 2.dp)
                    VerticalDivider(Modifier.size(4.dp, 20.dp), color = Color.Gray)
                    SmallTitle("Title")
                    SmallTitle("Title", textColor = Color.Gray)
                    SmallTitle("Title", insideMargin = PaddingValues(8.dp))
                    LinearProgressIndicator(progress = { 0.5f })
                    LinearProgressIndicator(progress = { 0.5f }, colors = ProgressIndicatorDefaults.progressIndicatorColors())
                    LinearProgressIndicator(progress = { 0.5f }, height = 8.dp)
                    LinearProgressIndicator(progress = 0.5f)
                    LinearProgressIndicator(progress = null, height = 8.dp)
                    CircularProgressIndicator(progress = { 0.5f })
                    CircularProgressIndicator(progress = { 0.5f }, strokeWidth = 3.dp)
                    CircularProgressIndicator(progress = 0.5f, size = 24.dp)
                    InfiniteProgressIndicator()
                    InfiniteProgressIndicator(color = Color.Blue)
                    InfiniteProgressIndicator(size = 24.dp)
                    Snackbar(data = fakeSnackbar)
                    Snackbar(data = fakeSnackbar, colors = SnackbarDefaults.snackbarColors())
                    Snackbar(data = fakeSnackbar, cornerRadius = 12.dp)
                    Slider(value = 0.5f, onValueChange = {})
                    Slider(value = 0.5f, onValueChange = {}, colors = SliderDefaults.sliderColors())
                    Slider(value = 0.5f, onValueChange = {}, height = 24.dp)
                    VerticalSlider(value = 0.5f, onValueChange = {}, modifier = Modifier.size(28.dp, 80.dp))
                    VerticalSlider(value = 0.5f, onValueChange = {}, modifier = Modifier.size(28.dp, 80.dp), width = 24.dp)
                    RangeSlider(value = 0.2f..0.8f, onValueChange = {})
                    RangeSlider(value = 0.2f..0.8f, onValueChange = {}, colors = SliderDefaults.sliderColors())
                    // Batch 4 primary & deprecated compatibility overloads.
                    val testVector = SolidSquareVector
                    val railState = rememberNavigationRailState()
                    BasicComponent(title = "T", summary = "S")
                    BasicComponent(title = "T", titleColor = BasicComponentDefaults.titleColor())
                    BasicComponent(title = "T", summaryColor = BasicComponentDefaults.summaryColor())
                    BasicComponent(title = "T", insideMargin = PaddingValues(8.dp))
                    BasicComponent(insideMargin = PaddingValues(8.dp)) { Text("Custom") }
                    BreadcrumbBar(items = listOf(BreadcrumbItem("a")), onItemClick = {})
                    BreadcrumbBar(
                        items = listOf(BreadcrumbItem("a")),
                        onItemClick = {},
                        colors = BreadcrumbBarDefaults.breadcrumbBarColors(),
                    )
                    BreadcrumbBar(items = listOf(BreadcrumbItem("a")), onItemClick = {}, insideMargin = PaddingValues(4.dp))
                    FloatingToolbar { Text("Tool") }
                    FloatingToolbar(color = Color.Blue, cornerRadius = 12.dp) { Text("Tool") }
                    FloatingToolbar(shadowElevation = 0.dp) { Text("Tool") }
                    SearchBar(
                        inputField = {
                            InputField(
                                query = "",
                                onQueryChange = {},
                                onSearch = {},
                                expanded = false,
                                onExpandedChange = {},
                            )
                        },
                        onExpandedChange = {},
                    ) {}
                    SearchBar(
                        inputField = {
                            InputField(
                                query = "",
                                onQueryChange = {},
                                onSearch = {},
                                expanded = false,
                                onExpandedChange = {},
                                color = Color.LightGray,
                            )
                        },
                        onExpandedChange = {},
                        insideMargin = DpSize(8.dp, 4.dp),
                    ) {}
                    SearchClearButton(onClick = {})
                    TopAppBar(title = "Top", defaultWindowInsetsPadding = false)
                    TopAppBar(title = "Top", color = Color.Transparent, titleColor = Color.Black, defaultWindowInsetsPadding = false)
                    TopAppBar(title = "Top", subtitleColor = Color.Gray, defaultWindowInsetsPadding = false)
                    SmallTopAppBar(title = "Small", defaultWindowInsetsPadding = false)
                    SmallTopAppBar(title = "Small", color = Color.White, defaultWindowInsetsPadding = false)
                    NavigationBar(defaultWindowInsetsPadding = false) {
                        NavigationBarItem(selected = true, onClick = {}, icon = testVector, label = "A")
                        NavigationBarItem(
                            selected = false,
                            onClick = {},
                            icon = testVector,
                            label = "B",
                            colors = NavigationBarDefaults.navigationBarItemColors(),
                        )
                    }
                    NavigationBar(color = Color.White, defaultWindowInsetsPadding = false) {}
                    FloatingNavigationBar(defaultWindowInsetsPadding = false) {
                        FloatingNavigationBarItem(selected = true, onClick = {}, icon = testVector, label = "A")
                        FloatingNavigationBarItem(
                            selected = false,
                            onClick = {},
                            icon = testVector,
                            label = "B",
                            colors = NavigationBarDefaults.navigationBarItemColors(),
                        )
                    }
                    FloatingNavigationBar(color = Color.White, shadowElevation = 0.dp, defaultWindowInsetsPadding = false) {}
                    NavigationRail(defaultWindowInsetsPadding = false) {
                        NavigationRailItem(selected = true, onClick = {}, icon = testVector, label = "A")
                    }
                    NavigationRail(color = Color.White, defaultWindowInsetsPadding = false) {}
                    NavigationRail(state = railState, defaultWindowInsetsPadding = false) {}
                    NavigationRail(state = railState, color = Color.White, defaultWindowInsetsPadding = false) {}
                }
            }
        }
        onRoot().captureToImage()
    }

    @Test
    fun iconButtonHoldDownAndSurfaceRectangularClipWorkInDrawPhase() = runComposeUiTest {
        val solidPainter = object : Painter() {
            override val intrinsicSize: Size = Size(20f, 20f)
            override fun DrawScope.onDraw() {
                drawRect(Color.White)
            }
        }
        val holdDown = mutableStateOf(false)
        var iconCompositions = 0
        val iconStyle = MiuixStyle {
            size(40.dp)
            cornerRadius(0.dp)
            background(Color.DarkGray)
            contentColor(Color.Green)
            holdDown {
                background(Color.Blue)
                contentColor(Color.Yellow)
            }
        }

        val iconContent = @Composable {
            iconCompositions++
            Icon(
                painter = solidPainter,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Row(Modifier.size(120.dp, 40.dp).background(Color.White)) {
                        IconButton(
                            onClick = {},
                            holdDownState = holdDown.value,
                            style = iconStyle,
                            indication = null,
                            modifier = Modifier.testTag("styled_icon_btn"),
                        ) {
                            iconContent()
                        }
                        Surface(
                            style = MiuixStyle {
                                size(40.dp)
                                cornerRadius(0.dp)
                                background(Color.Black)
                                clip(true)
                            },
                            modifier = Modifier.testTag("clipped_surface"),
                        ) {
                            // Overflowing red box to the right must be clipped at Surface's 40px edge.
                            Box(Modifier.offset(x = 30.dp).size(30.dp).background(Color.Red))
                        }
                    }
                }
            }
        }

        val initialCompositions = iconCompositions
        val before = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.DarkGray, before[4, 4], "Idle IconButton background should be DarkGray")
        assertEquals(Color.Green, before[20, 20], "Idle IconButton Icon should inherit Green")
        assertEquals(Color.Red, before[75, 20], "Inside clipped Surface should show Red child")
        assertEquals(Color.White, before[90, 20], "Overflow outside clipped 0.dp Surface must be clipped")

        runOnIdle { holdDown.value = true }
        waitForIdle()

        val after = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, after[4, 4], "Held IconButton background should switch to Blue")
        assertEquals(Color.Yellow, after[20, 20], "Held IconButton Icon should inherit Yellow")
        assertEquals(initialCompositions, iconCompositions, "Toggling holdDownState should not recompose IconButton content")
    }

    @Test
    fun tabRowAndContourUseSeparateThemeSlots() = runComposeUiTest {
        val selected = mutableIntStateOf(0)
        val tabThemeStyles = MiuixStyles {
            tabRow = MiuixStyle {
                background(Color.Magenta)
                part(TabRowDefaults.IndicatorPart) {
                    cornerRadius(0.dp)
                    background(Color.Green)
                }
                part(TabRowDefaults.TabPart) {
                    cornerRadius(0.dp)
                    borderWidth(0.dp)
                }
            }
            tabRowWithContour = MiuixStyle {
                background(Color.Black)
                part(TabRowDefaults.IndicatorPart) {
                    cornerRadius(0.dp)
                    background(Color.Blue)
                }
                part(TabRowDefaults.TabPart) {
                    cornerRadius(0.dp)
                    borderWidth(0.dp)
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = tabThemeStyles) {
                    Column(Modifier.size(200.dp, 100.dp).background(Color.White)) {
                        TabRow(
                            tabs = listOf("One", "Two"),
                            selectedTabIndex = selected.intValue,
                            onTabSelected = { selected.intValue = it },
                            modifier = Modifier.testTag("styled_tabrow_flat"),
                        )
                        TabRowWithContour(
                            tabs = listOf("One", "Two"),
                            selectedTabIndex = selected.intValue,
                            onTabSelected = { selected.intValue = it },
                            modifier = Modifier.testTag("styled_tabrow_contour"),
                        )
                    }
                }
            }
        }

        val flatInitial = onNodeWithTag("styled_tabrow_flat").captureToImage().toPixelMap()
        assertEquals(Color.Green, flatInitial[12, 10], "Flat TabRow should use tabRow slot IndicatorPart Green")
        assertEquals(Color.Magenta, flatInitial[170, 10], "Flat TabRow should use tabRow slot container Magenta")

        val contourInitial = onNodeWithTag("styled_tabrow_contour").captureToImage().toPixelMap()
        assertEquals(Color.Blue, contourInitial[12, 10], "TabRowWithContour should use tabRowWithContour slot Blue")
        assertEquals(Color.Black, contourInitial[170, 10], "TabRowWithContour should use tabRowWithContour slot Black")

        runOnIdle { selected.intValue = 1 }
        mainClock.advanceTimeBy(500L)
        waitForIdle()

        val contourSwitched = onNodeWithTag("styled_tabrow_contour").captureToImage().toPixelMap()
        assertEquals(Color.Black, contourSwitched[12, 10], "Former tab 0 should return to container Black")
        assertEquals(Color.Blue, contourSwitched[170, 10], "Newly selected tab 1 should show IndicatorPart Blue")
    }

    @Test
    fun textFieldFocusBorderUpdatesWithoutRecomposingLeadingIcon() = runComposeUiTest {
        val interactionSource = MutableInteractionSource()
        lateinit var scope: CoroutineScope
        var leadingCompositions = 0
        val tfStyle = MiuixStyle {
            cornerRadius(0.dp)
            background(Color.LightGray)
            border(0.dp, Color.LightGray)
            focused {
                border(3.dp, Color.Red)
            }
            part(TextFieldDefaults.LabelPart) {
                contentColor(Color.DarkGray)
                focused {
                    contentColor(Color.Blue)
                }
            }
        }

        setContent {
            scope = rememberCoroutineScope()
            val state = rememberTextFieldState()
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    TextField(
                        state = state,
                        label = "Username",
                        style = tfStyle,
                        interactionSource = interactionSource,
                        leadingIcon = {
                            leadingCompositions++
                            Box(Modifier.size(16.dp))
                        },
                        modifier = Modifier.size(160.dp, 48.dp).testTag("styled_textfield"),
                    )
                }
            }
        }

        val initialCompositions = leadingCompositions
        val unfocused = onNodeWithTag("styled_textfield").captureToImage().toPixelMap()
        assertEquals(Color.LightGray, unfocused[80, 1], "Unfocused TextField top border should match background")

        val focus = FocusInteraction.Focus()
        runOnIdle { scope.launch { interactionSource.emit(focus) } }
        mainClock.advanceTimeBy(500L)
        waitForIdle()

        val focused = onNodeWithTag("styled_textfield").captureToImage().toPixelMap()
        assertEquals(Color.Red, focused[80, 1], "Focused TextField top border should draw Red")
        assertEquals(initialCompositions, leadingCompositions, "Focusing TextField should not recompose leadingIcon")

        runOnIdle { scope.launch { interactionSource.emit(FocusInteraction.Unfocus(focus)) } }
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(initialCompositions, leadingCompositions)
    }

    @Test
    fun scaffoldRootPageBoundaryIsIsolatedFromThemeSurfaceStyle() = runComposeUiTest {
        val pageStyles = MiuixStyles {
            surface = MiuixStyle {
                cornerRadius(24.dp)
                border(6.dp, Color.Red)
                background(Color.Yellow)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = pageStyles) {
                    Scaffold(
                        modifier = Modifier.size(100.dp, 80.dp),
                        containerColor = Color.Blue,
                        popupHost = {},
                    ) {}
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, pixels[1, 1], "Scaffold top-left corner must stay full-bleed containerColor, not clipped by theme surface style")
        assertEquals(Color.Blue, pixels[50, 2], "Scaffold edge must not inherit theme surface border")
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

    @Test
    fun customSlotKeyAndMiuixStylesThenMergeCleanly() = runComposeUiTest {
        val customSlot = MiuixStyleSlotKey("Test.CustomWidget")
        val baseStyles = MiuixStyles {
            button = MiuixStyle {
                background(Color.Blue)
                border(4.dp, Color.Cyan)
                cornerRadius(0.dp)
                size(80.dp, 40.dp)
                contentPadding(0.dp)
            }
            this[customSlot] = MiuixStyle { background(Color.Green) }
        }
        val overlayStyles = MiuixStyles {
            button = MiuixStyle {
                background(Color.Red)
            }
        }
        val merged = baseStyles then overlayStyles

        assertSame(baseStyles[customSlot], merged[customSlot], "Unrelated custom slots must be preserved by then")
        assertSame(MiuixStyle, merged[MiuixStyleSlotKey("Test.Unset")], "Unset slot keys must resolve to MiuixStyle no-op")
        assertSame(baseStyles, baseStyles then MiuixStyles.Default)
        assertSame(overlayStyles, MiuixStyles.Default then overlayStyles)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = merged) {
                    Button(onClick = {}, indication = null) {}
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Cyan, pixels[40, 1], "Merged MiuixStyles must keep base border")
        assertEquals(Color.Red, pixels[40, 20], "Merged MiuixStyles must apply overlay background")
    }

    @Test
    fun rememberMiuixStylePreservesIdentityAcrossUnrelatedRecompositions() = runComposeUiTest {
        val unrelatedTick = mutableIntStateOf(0)
        val styleKey = mutableStateOf(Color.Blue)
        val observed = mutableListOf<MiuixStyle>()

        setContent {
            unrelatedTick.intValue
            val remembered = rememberMiuixStyle(styleKey.value) {
                background(styleKey.value)
            }
            observed += remembered
        }

        assertEquals(1, observed.size)
        runOnIdle { unrelatedTick.intValue++ }
        waitForIdle()
        assertEquals(2, observed.size)
        assertSame(observed[0], observed[1], "rememberMiuixStyle must keep identity when keys are unchanged")

        runOnIdle { styleKey.value = Color.Red }
        waitForIdle()
        assertEquals(3, observed.size)
        assertNotSame(observed[1], observed[2], "rememberMiuixStyle must recreate style when key changes")
    }

    @Test
    fun buttonAndCardExplicitlyClipOverflowWhileSurfaceCanOptOut() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    Row(Modifier.size(180.dp, 40.dp).background(Color.White)) {
                        Card(
                            style = MiuixStyle {
                                size(40.dp)
                                cornerRadius(0.dp)
                                background(Color.Black)
                            },
                        ) {
                            Box(Modifier.offset(x = 30.dp).size(30.dp).background(Color.Red))
                        }
                        Box(Modifier.size(20.dp))
                        Surface(
                            style = MiuixStyle {
                                size(40.dp)
                                cornerRadius(0.dp)
                                background(Color.Black)
                                clip(false)
                            },
                        ) {
                            Box(Modifier.offset(x = 30.dp).size(30.dp).background(Color.Green))
                        }
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[35, 20], "Card child inside bounds should be visible")
        assertEquals(Color.White, pixels[48, 20], "Card DefaultStyle must explicitly clip overflowing children")
        assertEquals(Color.Green, pixels[108, 20], "Surface with clip(false) must allow child overflow")
    }

    @Test
    fun floatingActionButtonProvidesOnPrimaryLocalContentColorAndAllowsStyleOverride() = runComposeUiTest {
        val solidPainter = object : Painter() {
            override val intrinsicSize: Size = Size(20f, 20f)
            override fun DrawScope.onDraw() {
                drawRect(Color.White)
            }
        }
        val scheme = lightColorScheme()
        var nonMiuixLocalColor = Color.Unspecified

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = scheme) {
                    FloatingActionButton(
                        onClick = {},
                        style = MiuixStyle {
                            cornerRadius(0.dp)
                            background(Color.Black)
                            contentColor(Color.Yellow)
                        },
                        indication = null,
                    ) {
                        nonMiuixLocalColor = LocalContentColor.current
                        Icon(
                            painter = solidPainter,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(
            scheme.onPrimary,
            nonMiuixLocalColor,
            "Non-Miuix children inside FloatingActionButton should still receive baseline onPrimary LocalContentColor",
        )
        assertEquals(
            Color.Yellow,
            pixels[30, 30],
            "Miuix Icon inside FloatingActionButton must resolve style contentColor in draw phase",
        )
    }

    @Test
    fun switchClipsPressIndicationToTrackCorners() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme()) {
                    CompositionLocalProvider(LocalIndication provides AlwaysRedIndication) {
                        Box(Modifier.size(49.dp, 28.dp).background(Color.White)) {
                            Switch(
                                checked = false,
                                onCheckedChange = {},
                                modifier = Modifier.testTag("clipped_indication_switch"),
                            )
                        }
                    }
                }
            }
        }

        onNodeWithTag("clipped_indication_switch").performTouchInput { down(center) }
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, pixels[1, 1], "Top-left corner outside Switch capsule must clip indication overlay")
        assertEquals(Color.White, pixels[47, 1], "Top-right corner outside Switch capsule must clip indication overlay")
        assertEquals(Color.White, pixels[1, 26], "Bottom-left corner outside Switch capsule must clip indication overlay")
        assertEquals(Color.White, pixels[47, 26], "Bottom-right corner outside Switch capsule must clip indication overlay")
        assertEquals(Color.Red, pixels[38, 14], "Track interior must still render press indication overlay")
    }

    @Test
    fun badgeDividerAndSmallTitleApplyThemeStyles() = runComposeUiTest {
        val solidPainter = object : Painter() {
            override val intrinsicSize: Size = Size(12f, 12f)
            override fun DrawScope.onDraw() {
                drawRect(Color.White)
            }
        }
        val styles = MiuixStyles {
            badge = MiuixStyle {
                background(Color.Blue)
                contentColor(Color.Yellow)
                cornerRadius(0.dp)
            }
            divider = MiuixStyle {
                background(Color.Magenta)
            }
            smallTitle = MiuixStyle {
                background(Color.Black)
                contentColor(Color.Green)
                contentPadding(4.dp)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(120.dp, 100.dp).background(Color.White)) {
                        Badge(modifier = Modifier.testTag("styled_badge")) {
                            Icon(
                                painter = solidPainter,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        HorizontalDivider(
                            style = MiuixStyle { height(6.dp) },
                            modifier = Modifier.testTag("styled_hdivider"),
                        )
                        Row(Modifier.size(40.dp, 20.dp)) {
                            VerticalDivider(
                                style = MiuixStyle { width(6.dp) },
                                modifier = Modifier.testTag("styled_vdivider"),
                            )
                        }
                        SmallTitle(
                            text = "Heading",
                            modifier = Modifier.testTag("styled_small_title"),
                        )
                    }
                }
            }
        }

        val badgePixels = onNodeWithTag("styled_badge").captureToImage().toPixelMap()
        assertEquals(Color.Blue, badgePixels[1, 8], "Badge container should render theme Blue")
        assertEquals(Color.Yellow, badgePixels[10, 8], "Badge Icon should inherit Yellow contentColor in draw phase")

        val hDivPixels = onNodeWithTag("styled_hdivider").captureToImage().toPixelMap()
        assertEquals(6, hDivPixels.height, "HorizontalDivider height override must apply")
        assertEquals(Color.Magenta, hDivPixels[20, 3], "HorizontalDivider must render theme Magenta")

        val vDivPixels = onNodeWithTag("styled_vdivider").captureToImage().toPixelMap()
        assertEquals(6, vDivPixels.width, "VerticalDivider width override must apply")
        assertEquals(Color.Magenta, vDivPixels[3, 10], "VerticalDivider must render theme Magenta")

        val titlePixels = onNodeWithTag("styled_small_title").captureToImage().toPixelMap()
        assertEquals(Color.Black, titlePixels[1, 1], "SmallTitle must render styled background")
    }

    @Test
    fun progressIndicatorsUseSeparateThemeSlotsAndDrawStyles() = runComposeUiTest {
        val styles = MiuixStyles {
            linearProgressIndicator = MiuixStyle {
                height(12.dp)
                cornerRadius(0.dp)
                background(Color.DarkGray)
                contentColor(Color.Green)
                border(2.dp, Color.Red)
            }
            circularProgressIndicator = MiuixStyle {
                size(40.dp)
                borderWidth(6.dp)
                background(Color.Yellow)
                contentColor(Color.Blue)
            }
            infiniteProgressIndicator = MiuixStyle {
                size(30.dp)
                borderWidth(4.dp)
                contentColor(Color.Magenta)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(120.dp, 120.dp).background(Color.White)) {
                        LinearProgressIndicator(
                            progress = { 0.5f },
                            modifier = Modifier.testTag("styled_linear_pi"),
                        )
                        CircularProgressIndicator(
                            progress = { 0.5f },
                            modifier = Modifier.testTag("styled_circular_pi"),
                        )
                        InfiniteProgressIndicator(
                            modifier = Modifier.testTag("styled_infinite_pi"),
                        )
                    }
                }
            }
        }

        val linear = onNodeWithTag("styled_linear_pi").captureToImage().toPixelMap()
        assertEquals(12, linear.height, "LinearProgressIndicator must use styled height 12")
        assertEquals(Color.Red, linear[60, 0], "LinearProgressIndicator must draw Red border")
        assertEquals(Color.Green, linear[30, 6], "LinearProgressIndicator active half must be Green")
        assertEquals(Color.DarkGray, linear[90, 6], "LinearProgressIndicator inactive half must be DarkGray")

        val circular = onNodeWithTag("styled_circular_pi").captureToImage().toPixelMap()
        assertEquals(40, circular.width, "CircularProgressIndicator must use styled size 40")
        assertEquals(Color.Blue, circular[37, 20], "CircularProgressIndicator right half (50% arc) must be Blue")
        assertEquals(Color.Yellow, circular[3, 20], "CircularProgressIndicator left half track must be Yellow")

        val infinite = onNodeWithTag("styled_infinite_pi").captureToImage().toPixelMap()
        assertEquals(30, infinite.width, "InfiniteProgressIndicator must use styled size 30")
        assertEquals(Color.Magenta, infinite[15, 2], "InfiniteProgressIndicator ring must be Magenta")
    }

    @Test
    fun sliderVerticalSliderAndRangeSliderApplyPartStylesAcrossDisabledState() = runComposeUiTest {
        val enabled = mutableStateOf(true)
        val styles = MiuixStyles {
            slider = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.DarkGray)
                contentColor(Color.Blue)
                disabled {
                    background(Color.LightGray)
                    contentColor(Color.Gray)
                }
                part(SliderDefaults.ThumbPart) {
                    background(Color.Yellow)
                    disabled {
                        background(Color.Red)
                    }
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(160.dp, 180.dp).background(Color.White)) {
                        Slider(
                            value = 0.5f,
                            onValueChange = {},
                            enabled = enabled.value,
                            modifier = Modifier.size(140.dp, 28.dp).testTag("styled_slider"),
                        )
                        RangeSlider(
                            value = 0.25f..0.75f,
                            onValueChange = {},
                            enabled = enabled.value,
                            modifier = Modifier.size(140.dp, 28.dp).testTag("styled_range_slider"),
                        )
                        VerticalSlider(
                            value = 0.5f,
                            onValueChange = {},
                            enabled = enabled.value,
                            modifier = Modifier.size(28.dp, 100.dp).testTag("styled_vertical_slider"),
                        )
                    }
                }
            }
        }

        val sliderOn = onNodeWithTag("styled_slider").captureToImage().toPixelMap()
        assertEquals(Color.Blue, sliderOn[20, 14], "Enabled Slider active track should be Blue")
        assertEquals(Color.Yellow, sliderOn[70, 14], "Enabled Slider thumb should use ThumbPart Yellow")
        assertEquals(Color.DarkGray, sliderOn[125, 14], "Enabled Slider inactive track should be DarkGray")

        val rangeOn = onNodeWithTag("styled_range_slider").captureToImage().toPixelMap()
        assertEquals(Color.DarkGray, rangeOn[4, 14], "RangeSlider leading inactive track should be DarkGray")
        assertEquals(Color.Blue, rangeOn[70, 14], "RangeSlider selected interior should be Blue")

        val vertOn = onNodeWithTag("styled_vertical_slider").captureToImage().toPixelMap()
        assertEquals(100, vertOn.height, "VerticalSlider must preserve vertical height rather than horizontal height")
        assertEquals(Color.Blue, vertOn[14, 85], "VerticalSlider active bottom track should be Blue")
        assertEquals(Color.Yellow, vertOn[14, 50], "VerticalSlider thumb should be Yellow")
        assertEquals(Color.DarkGray, vertOn[14, 10], "VerticalSlider inactive top track should be DarkGray")

        runOnIdle { enabled.value = false }
        waitForIdle()

        val sliderOff = onNodeWithTag("styled_slider").captureToImage().toPixelMap()
        assertEquals(Color.Gray, sliderOff[20, 14], "Disabled Slider active track should switch to Gray")
        assertEquals(Color.Red, sliderOff[70, 14], "Disabled Slider thumb should switch to ThumbPart disabled Red")
        assertEquals(Color.LightGray, sliderOff[125, 14], "Disabled Slider inactive track should switch to LightGray")
    }

    @Test
    fun snackbarAppliesRootActionAndDismissPartStyles() = runComposeUiTest {
        var actionClicks = 0
        var dismissClicks = 0
        val data = object : SnackbarData {
            override val visuals = SnackbarVisuals("Saved", "Undo", true, SnackbarDuration.Short)
            override suspend fun dismiss() {
                dismissClicks++
            }

            override suspend fun performAction() {
                actionClicks++
            }
        }
        val styles = MiuixStyles {
            snackbar = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.Black)
                contentColor(Color.White)
                border(3.dp, Color.Cyan)
                part(SnackbarDefaults.ActionPart) {
                    cornerRadius(0.dp)
                    background(Color.Green)
                    contentColor(Color.Black)
                }
                part(SnackbarDefaults.DismissActionPart) {
                    contentColor(Color.Yellow)
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Box(Modifier.size(320.dp, 90.dp).background(Color.White)) {
                        Snackbar(
                            data = data,
                            modifier = Modifier.testTag("styled_snackbar"),
                        )
                    }
                }
            }
        }

        // Snackbar has OuterPadding(start = 12, end = 12, top = 8), so top border starts at y = 8..10.
        val pixels = onNodeWithTag("styled_snackbar").captureToImage().toPixelMap()
        assertEquals(Color.Cyan, pixels[160, 9], "Snackbar must render themed Cyan border")
        assertEquals(Color.Black, pixels[20, 14], "Snackbar container must render themed Black background")

        // Verify ActionPart background and DismissActionPart tint are applied, and both remain interactive.
        val actionPixels = onNodeWithText("Undo").captureToImage().toPixelMap()
        assertEquals(Color.Green, actionPixels[0, 0], "Snackbar ActionPart must render themed Green background")
        onNodeWithText("Undo").performClick()
        waitForIdle()
        assertEquals(1, actionClicks, "Snackbar action click must invoke performAction()")

        val dismissPixels = onNodeWithContentDescription("Dismiss").captureToImage().toPixelMap()
        var foundYellow = false
        for (y in 0 until dismissPixels.height) {
            for (x in 0 until dismissPixels.width) {
                if (dismissPixels[x, y].red > 0.7f && dismissPixels[x, y].green > 0.7f && dismissPixels[x, y].blue < 0.3f) {
                    foundYellow = true
                    break
                }
            }
            if (foundYellow) break
        }
        assertTrue(foundYellow, "Snackbar DismissActionPart must tint dismiss icon Yellow")
        onNodeWithContentDescription("Dismiss").performClick()
        waitForIdle()
        assertEquals(1, dismissClicks, "Snackbar dismiss click must invoke dismiss()")
    }

    @Test
    fun basicComponentAndBreadcrumbBarApplyThemePartAndStateStyles() = runComposeUiTest {
        val held = mutableStateOf(false)
        val breadcrumbSelected = mutableIntStateOf(0)
        val styles = MiuixStyles {
            basicComponent = MiuixStyle {
                background(Color.LightGray)
                holdDown {
                    background(Color.Yellow)
                }
            }
            breadcrumbBar = MiuixStyle {
                part(BreadcrumbBarDefaults.ItemPart) {
                    cornerRadius(0.dp)
                    background(Color.DarkGray)
                    contentColor(Color.White)
                    selected {
                        background(Color.Blue)
                        contentColor(Color.Yellow)
                    }
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(220.dp, 130.dp).background(Color.White)) {
                        CompositionLocalProvider(LocalIndication provides NoOpIndication) {
                            BasicComponent(
                                title = "Title",
                                summary = "Summary",
                                startAction = { Box(Modifier.size(12.dp).background(Color.Green)) },
                                endActions = { Box(Modifier.size(12.dp).background(Color.Red)) },
                                holdDownState = held.value,
                                modifier = Modifier.testTag("styled_basic"),
                            )
                        }
                        BreadcrumbBar(
                            items = listOf(BreadcrumbItem("a", "Root"), BreadcrumbItem("b", "Leaf")),
                            highlightIndex = breadcrumbSelected.intValue,
                            onItemClick = { breadcrumbSelected.intValue = it },
                            indication = null,
                            modifier = Modifier.testTag("styled_breadcrumb"),
                        )
                    }
                }
            }
        }

        val basicIdle = onNodeWithTag("styled_basic").captureToImage().toPixelMap()
        assertEquals(Color.LightGray, basicIdle[2, 2], "BasicComponent must render theme background")
        runOnIdle { held.value = true }
        waitForIdle()
        val basicHeld = onNodeWithTag("styled_basic").captureToImage().toPixelMap()
        assertEquals(Color.Yellow, basicHeld[2, 2], "BasicComponent holdDown state must update background")

        val rootPill = onNodeWithText("Root").captureToImage().toPixelMap()
        val leafPill = onNodeWithText("Leaf").captureToImage().toPixelMap()
        assertEquals(Color.Blue, rootPill[0, 0], "Highlighted BreadcrumbBar segment must use selected Blue background")
        assertEquals(Color.DarkGray, leafPill[0, 0], "Unselected BreadcrumbBar segment must use DarkGray background")

        onNodeWithText("Leaf").performClick()
        waitForIdle()
        assertEquals(1, breadcrumbSelected.intValue)
        val leafSelected = onNodeWithText("Leaf").captureToImage().toPixelMap()
        assertEquals(Color.Blue, leafSelected[0, 0], "Clicking BreadcrumbBar segment must move selected Blue style")
    }

    @Test
    fun floatingToolbarAndSearchBarInputFieldApplyThemeAndFocusStyles() = runComposeUiTest {
        val interactionSource = MutableInteractionSource()
        lateinit var scope: CoroutineScope
        var cleared = false
        val styles = MiuixStyles {
            floatingToolbar = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.Magenta)
                border(3.dp, Color.Cyan)
                dropShadow()
            }
            searchBar = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.DarkGray)
                border(2.dp, Color.LightGray)
                focused {
                    border(3.dp, Color.Red)
                }
            }
        }

        setContent {
            scope = rememberCoroutineScope()
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(220.dp, 140.dp).background(Color.White)) {
                        FloatingToolbar(
                            outSidePadding = PaddingValues(0.dp),
                            modifier = Modifier.size(120.dp, 40.dp).testTag("styled_toolbar"),
                        ) {
                            Box(Modifier.size(10.dp))
                        }
                        InputField(
                            query = "abc",
                            onQueryChange = { if (it.isEmpty()) cleared = true },
                            onSearch = {},
                            expanded = false,
                            onExpandedChange = {},
                            interactionSource = interactionSource,
                            modifier = Modifier.size(200.dp, 48.dp).testTag("styled_search_input"),
                        )
                    }
                }
            }
        }

        val toolbar = onNodeWithTag("styled_toolbar").captureToImage().toPixelMap()
        assertEquals(Color.Cyan, toolbar[60, 1], "FloatingToolbar must draw Cyan border")
        assertEquals(Color.Magenta, toolbar[60, 20], "FloatingToolbar must draw Magenta background")

        val searchUnfocused = onNodeWithTag("styled_search_input").captureToImage().toPixelMap()
        assertEquals(Color.LightGray, searchUnfocused[100, 1], "Unfocused InputField must draw LightGray border")
        assertEquals(Color.DarkGray, searchUnfocused[100, 10], "InputField must draw DarkGray background")

        val focus = FocusInteraction.Focus()
        runOnIdle { scope.launch { interactionSource.emit(focus) } }
        waitForIdle()
        val searchFocused = onNodeWithTag("styled_search_input").captureToImage().toPixelMap()
        assertEquals(Color.Red, searchFocused[100, 1], "Focused InputField must switch border to Red")

        onNodeWithContentDescription("Search Cleanup").performClick()
        waitForIdle()
        assertTrue(cleared, "SearchClearButton inside InputField must clear query")
    }

    @Test
    fun topAppBarAndNavigationComponentsApplyThemePartAndStateStyles() = runComposeUiTest {
        val navSelected = mutableIntStateOf(0)
        val railSelected = mutableIntStateOf(0)
        val styles = MiuixStyles {
            topAppBar = MiuixStyle {
                background(Color.Black)
                contentColor(Color.Cyan)
                border(2.dp, Color.Red)
                part(TopAppBarDefaults.SubtitlePart) {
                    contentColor(Color.Yellow)
                }
            }
            navigationBar = MiuixStyle {
                background(Color.DarkGray)
            }
            floatingNavigationBar = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.Black)
                border(3.dp, Color.Green)
                dropShadow()
            }
            navigationBarItem = MiuixStyle {
                contentColor(Color.Red)
                selected {
                    contentColor(Color.Blue)
                }
            }
            navigationRail = MiuixStyle {
                background(Color.DarkGray)
            }
            navigationRailItem = MiuixStyle {
                contentColor(Color.White)
                selected {
                    contentColor(Color.Yellow)
                }
                part(NavigationRailDefaults.IndicatorPart) {
                    cornerRadius(0.dp)
                    selected {
                        background(Color.Blue)
                    }
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(260.dp, 320.dp).background(Color.White)) {
                        SmallTopAppBar(
                            title = "Bar",
                            subtitle = "Sub",
                            defaultWindowInsetsPadding = false,
                            modifier = Modifier.size(260.dp, 56.dp).testTag("styled_top_bar"),
                        )
                        NavigationBar(
                            showDivider = false,
                            defaultWindowInsetsPadding = false,
                            modifier = Modifier.size(260.dp, 56.dp).testTag("styled_nav_bar"),
                        ) {
                            NavigationBarItem(
                                selected = navSelected.intValue == 0,
                                onClick = { navSelected.intValue = 0 },
                                icon = SolidSquareVector,
                                label = "Tab0",
                                modifier = Modifier.testTag("styled_nav_item_0"),
                            )
                            NavigationBarItem(
                                selected = navSelected.intValue == 1,
                                onClick = { navSelected.intValue = 1 },
                                icon = SolidSquareVector,
                                label = "Tab1",
                                modifier = Modifier.testTag("styled_nav_item_1"),
                            )
                        }
                        FloatingNavigationBar(
                            defaultWindowInsetsPadding = false,
                            modifier = Modifier.testTag("styled_floating_nav"),
                        ) {
                            FloatingNavigationBarItem(
                                selected = true,
                                onClick = {},
                                icon = SolidSquareVector,
                                label = "Float0",
                            )
                        }
                        Row(Modifier.size(260.dp, 130.dp)) {
                            NavigationRail(
                                showDivider = false,
                                defaultWindowInsetsPadding = false,
                                modifier = Modifier.testTag("styled_rail"),
                            ) {
                                NavigationRailItem(
                                    selected = railSelected.intValue == 0,
                                    onClick = { railSelected.intValue = 0 },
                                    icon = SolidSquareVector,
                                    label = "R0",
                                    modifier = Modifier.testTag("styled_rail_item_0"),
                                )
                            }
                        }
                    }
                }
            }
        }

        val topBar = onNodeWithTag("styled_top_bar").captureToImage().toPixelMap()
        assertEquals(Color.Red, topBar[130, 0], "SmallTopAppBar must render themed Red border")
        assertEquals(Color.Black, topBar[10, 10], "SmallTopAppBar must render themed Black background")

        val navBar = onNodeWithTag("styled_nav_bar").captureToImage().toPixelMap()
        assertEquals(Color.DarkGray, navBar[2, 2], "NavigationBar must render themed DarkGray background")

        val nav0 = onNodeWithTag("styled_nav_item_0").captureToImage().toPixelMap()
        val nav1 = onNodeWithTag("styled_nav_item_1").captureToImage().toPixelMap()
        assertEquals(Color.Blue, nav0[nav0.width / 2, 16], "Selected NavigationBarItem icon must be Blue")
        assertEquals(Color.Red, nav1[nav1.width / 2, 16], "Unselected NavigationBarItem icon must be Red")

        onNodeWithTag("styled_nav_item_1").performClick()
        waitForIdle()
        assertEquals(1, navSelected.intValue)
        val nav1Selected = onNodeWithTag("styled_nav_item_1").captureToImage().toPixelMap()
        assertEquals(Color.Blue, nav1Selected[nav1Selected.width / 2, 16], "Clicked NavigationBarItem must switch to Blue")

        val floatNav = onNodeWithTag("styled_floating_nav").captureToImage().toPixelMap()
        assertEquals(Color.Green, floatNav[floatNav.width / 2, 1], "FloatingNavigationBar must render Green border")

        val rail = onNodeWithTag("styled_rail").captureToImage().toPixelMap()
        assertEquals(Color.DarkGray, rail[2, 2], "NavigationRail must render themed DarkGray background")
        val railItem0 = onNodeWithTag("styled_rail_item_0").captureToImage().toPixelMap()
        assertEquals(Color.Blue, railItem0[railItem0.width / 2 - 20, 26], "Selected NavigationRailItem IndicatorPart must render Blue")
        assertEquals(Color.Yellow, railItem0[railItem0.width / 2, 26], "Selected NavigationRailItem icon must render Yellow")
    }

    @OptIn(ExperimentalScrollBarApi::class)
    @Suppress("DEPRECATION")
    @Test
    fun batch5PrimaryAndDeprecatedOverloadsCompileUnambiguously() = runComposeUiTest {
        setContent {
            MiuixTheme(colors = lightColorScheme()) {
                val scrollState = rememberScrollState()
                val adapter = rememberScrollBarAdapter(scrollState)
                val entries = listOf(DropdownEntry(listOf(DropdownItem("One"))))
                Scaffold {
                    Column(
                        Modifier
                            .verticalScrollBar(scrollState)
                            .verticalScrollBar(scrollState, thumbWidth = 4.dp)
                            .verticalScrollBar(adapter, colors = ScrollBarDefaults.scrollBarColors(thumbColor = Color.Blue))
                            .horizontalScrollBar(scrollState)
                            .horizontalScrollBar(adapter, cornerRadius = 2.dp),
                    ) {
                        TooltipBox(text = "Plain") { Text("A") }
                        TooltipBox(text = "Legacy", containerColor = Color.Black) { Text("B") }
                        RichTooltipBox(text = "Body", title = "Title") { Text("C") }
                        RichTooltipBox(
                            text = "Body",
                            colors = TooltipDefaults.richTooltipColors(containerColor = Color.DarkGray),
                        ) { Text("D") }
                        DropdownImpl("Opt", 2, true, 0) {}
                        DropdownImpl("Opt", 2, false, 1, dropdownColors = DropdownDefaults.dropdownColors()) {}
                        NumberPicker(value = 1, onValueChange = {})
                        NumberPicker(value = 1, onValueChange = {}, colors = NumberPickerDefaults.colors())
                        PullToRefresh(isRefreshing = false, onRefresh = {}) { Text("Body") }
                        PullToRefresh(isRefreshing = false, onRefresh = {}, color = Color.Blue) { Text("Body") }
                        VerticalScrollBar(adapter = adapter)
                        HorizontalScrollBar(adapter = adapter, thumbWidth = 4.dp)
                        OverlayDialog(show = false) { Text("D") }
                        OverlayDialog(show = false, backgroundColor = Color.Black, cornerRadius = 12.dp) { Text("D2") }
                        WindowDialog(show = false) { Text("WD") }
                        WindowDialog(show = false, titleColor = Color.Red) { Text("WD2") }
                        OverlayBottomSheet(show = false) { Text("BS") }
                        OverlayBottomSheet(show = false, backgroundColor = Color.Black, dragHandleColor = Color.Red) { Text("BS2") }
                        WindowBottomSheet(show = false) { Text("WBS") }
                        WindowBottomSheet(show = false, cornerRadius = 12.dp) { Text("WBS2") }
                        OverlayListPopup(show = false) { Text("LP") }
                        WindowListPopup(show = false) { Text("WLP") }
                        OverlayCascadingListPopup(show = false, entries = entries, onDismissRequest = {})
                        OverlayCascadingListPopup(
                            show = false,
                            entries = entries,
                            onDismissRequest = {},
                            dropdownColors = DropdownDefaults.dropdownColors(),
                        )
                        WindowCascadingListPopup(show = false, entries = entries, onDismissRequest = {})
                        WindowCascadingListPopup(
                            show = false,
                            entries = entries,
                            onDismissRequest = {},
                            surface = null,
                            dropdownColors = DropdownDefaults.dropdownColors(),
                        )
                    }
                }
            }
        }
        waitForIdle()
    }

    @Test
    fun dropdownImplAndListPopupContentApplyThemePartAndStateStyles() = runComposeUiTest {
        val selectedIndex = mutableIntStateOf(0)
        val styles = MiuixStyles {
            listPopup = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.Magenta)
                border(3.dp, Color.Cyan)
            }
            dropdownItem = MiuixStyle {
                background(Color.DarkGray)
                contentColor(Color.White)
                selected {
                    background(Color.Blue)
                    contentColor(Color.Yellow)
                }
                part(DropdownDefaults.IndicatorPart) {
                    selected {
                        contentColor(Color.Green)
                    }
                }
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    Column(Modifier.size(260.dp, 200.dp).background(Color.White)) {
                        ListPopupContent(
                            popupContentSize = IntSize.Zero,
                            onPopupContentSizeChange = {},
                            fractionProgress = { 1f },
                            alphaProgress = { 1f },
                            popupLayoutPosition = PopupLayoutPosition(showBelow = true, showAbove = false, isRightAligned = false),
                            localTransformOrigin = TransformOrigin(0f, 0f),
                            modifier = Modifier.size(200.dp, 40.dp).testTag("styled_popup_content"),
                        ) {
                            Box(Modifier.size(10.dp))
                        }
                        Box(Modifier.testTag("styled_dropdown_selected")) {
                            CompositionLocalProvider(LocalIndication provides NoOpIndication) {
                                DropdownImpl(
                                    item = DropdownItem(text = "Alpha", summary = "First"),
                                    optionSize = 2,
                                    isSelected = selectedIndex.intValue == 0,
                                    index = 0,
                                    onSelectedIndexChange = { selectedIndex.intValue = it },
                                )
                            }
                        }
                        Box(Modifier.testTag("styled_dropdown_unselected")) {
                            CompositionLocalProvider(LocalIndication provides NoOpIndication) {
                                DropdownImpl(
                                    item = DropdownItem(text = "Beta"),
                                    optionSize = 2,
                                    isSelected = selectedIndex.intValue == 1,
                                    index = 1,
                                    onSelectedIndexChange = { selectedIndex.intValue = it },
                                )
                            }
                        }
                    }
                }
            }
        }

        val popup = onNodeWithTag("styled_popup_content").captureToImage().toPixelMap()
        assertEquals(Color.Cyan, popup[100, 1], "ListPopupContent must render themed Cyan border")
        assertEquals(Color.Magenta, popup[100, 20], "ListPopupContent must render themed Magenta background")

        val row0 = onNodeWithTag("styled_dropdown_selected").captureToImage().toPixelMap()
        val row1 = onNodeWithTag("styled_dropdown_unselected").captureToImage().toPixelMap()
        assertEquals(Color.Blue, row0[4, 4], "Selected DropdownImpl must render themed Blue background")
        assertEquals(Color.DarkGray, row1[4, 4], "Unselected DropdownImpl must render themed DarkGray background")

        onNodeWithTag("styled_dropdown_unselected").performClick()
        waitForIdle()
        assertEquals(1, selectedIndex.intValue)
        val row1Selected = onNodeWithTag("styled_dropdown_unselected").captureToImage().toPixelMap()
        assertEquals(Color.Blue, row1Selected[4, 4], "Clicked DropdownImpl must switch to selected Blue background")
    }

    @Test
    fun tooltipNumberPickerDialogBottomSheetAndScrollBarApplyThemeStyles() = runComposeUiTest {
        val showDialog = mutableStateOf(true)
        val showSheet = mutableStateOf(false)
        val styles = MiuixStyles {
            plainTooltip = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.Black)
                border(2.dp, Color.Yellow)
                contentColor(Color.Cyan)
            }
            richTooltip = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.DarkGray)
                border(2.dp, Color.Green)
                part(TooltipDefaults.TitlePart) {
                    contentColor(Color.Yellow)
                }
            }
            dialog = MiuixStyle {
                cornerRadius(0.dp)
                background(Color.Black)
                border(3.dp, Color.Magenta)
                part(DialogDefaults.TitlePart) {
                    contentColor(Color.Cyan)
                }
            }
            bottomSheet = MiuixStyle {
                cornerRadius(topStart = 0.dp, topEnd = 0.dp)
                background(Color.DarkGray)
                border(3.dp, Color.Green)
                part(BottomSheetDefaults.DragHandlePart) {
                    contentColor(Color.Yellow)
                }
            }
            numberPicker = MiuixStyle {
                contentColor(Color.Gray)
                selected {
                    contentColor(Color.Blue)
                }
            }
            scrollBar = MiuixStyle {
                contentColor(Color.Red)
                background(Color.Yellow)
                width(8.dp)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                MiuixTheme(colors = lightColorScheme(), styles = styles) {
                    val scrollState = rememberScrollState()
                    val plainState = rememberTooltipState(initialIsVisible = true, isPersistent = true)
                    Scaffold(modifier = Modifier.size(360.dp, 360.dp)) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .background(Color.White),
                        ) {
                            Row(Modifier.size(360.dp, 80.dp)) {
                                Box(
                                    Modifier
                                        .size(120.dp, 80.dp)
                                        .verticalScroll(scrollState),
                                ) {
                                    Box(Modifier.size(100.dp, 400.dp))
                                }
                                @OptIn(ExperimentalScrollBarApi::class)
                                VerticalScrollBar(
                                    adapter = rememberScrollBarAdapter(scrollState),
                                    isFadeEnabled = false,
                                    modifier = Modifier.size(20.dp, 80.dp).testTag("styled_scrollbar"),
                                )
                                TooltipBox(
                                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
                                    tooltip = {
                                        PlainTooltip(modifier = Modifier.testTag("styled_plain_tooltip")) {
                                            Text("Tip")
                                        }
                                    },
                                    state = plainState,
                                ) {
                                    Box(Modifier.size(20.dp))
                                }
                                NumberPicker(
                                    value = 2,
                                    onValueChange = {},
                                    range = 0..4,
                                    visibleItemCount = 3,
                                    modifier = Modifier.size(60.dp, 80.dp).testTag("styled_picker"),
                                )
                            }
                        }
                        OverlayDialog(
                            show = showDialog.value,
                            title = "DialogTitle",
                            summary = "DialogSummary",
                            enableWindowDim = false,
                            largeScreen = true,
                            onDismissRequest = { showDialog.value = false },
                            modifier = Modifier.testTag("styled_dialog"),
                        ) {
                            Box(Modifier.size(80.dp, 20.dp))
                        }
                        OverlayBottomSheet(
                            show = showSheet.value,
                            title = "SheetTitle",
                            enableWindowDim = false,
                            onDismissRequest = { showSheet.value = false },
                            modifier = Modifier.testTag("styled_sheet"),
                        ) {
                            Box(Modifier.fillMaxWidth().size(80.dp, 40.dp))
                        }
                    }
                }
            }
        }

        mainClock.advanceTimeBy(600)
        waitForIdle()

        val dialogPixels = onNodeWithTag("styled_dialog").captureToImage().toPixelMap()
        assertEquals(Color.Magenta, dialogPixels[dialogPixels.width / 2, 1], "OverlayDialog must draw Magenta border")
        assertEquals(Color.Black, dialogPixels[10, 10], "OverlayDialog must draw Black background")

        runOnIdle {
            showDialog.value = false
            showSheet.value = true
        }
        mainClock.advanceTimeBy(600)
        waitForIdle()

        val sheetPixels = onNodeWithTag("styled_sheet").captureToImage().toPixelMap()
        assertEquals(Color.Green, sheetPixels[sheetPixels.width / 2, 1], "OverlayBottomSheet must draw Green border")
        assertEquals(Color.DarkGray, sheetPixels[10, 10], "OverlayBottomSheet must draw DarkGray background")

        runOnIdle { showSheet.value = false }
        mainClock.advanceTimeBy(600)
        waitForIdle()

        val barPixels = onNodeWithTag("styled_scrollbar").captureToImage().toPixelMap()
        var foundRedThumb = false
        var foundYellowTrack = false
        for (y in 0 until barPixels.height) {
            for (x in 0 until barPixels.width) {
                val p = barPixels[x, y]
                if (p == Color.Red) foundRedThumb = true
                if (p == Color.Yellow) foundYellowTrack = true
            }
        }
        assertTrue(foundRedThumb, "VerticalScrollBar must draw themed Red thumb")
        assertTrue(foundYellowTrack, "VerticalScrollBar must draw themed Yellow track")
    }
}

private val SolidSquareVector: ImageVector = ImageVector.Builder(
    name = "SolidSquare",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.White)) {
        moveTo(0f, 0f)
        lineTo(24f, 0f)
        lineTo(24f, 24f)
        lineTo(0f, 24f)
        close()
    }
}.build()

private object AlwaysRedIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node(), DrawModifierNode {
        override fun ContentDrawScope.draw() {
            drawContent()
            drawRect(Color.Red)
        }
    }

    override fun hashCode(): Int = -2
    override fun equals(other: Any?): Boolean = other === this
}

private object NoOpIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}
    override fun hashCode(): Int = -1
    override fun equals(other: Any?): Boolean = other === this
}
