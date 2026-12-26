// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.style

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CheckboxDefaults
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.RadioButtonDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.menu.OverlayDropdownMenu
import top.yukonga.miuix.kmp.menu.OverlayIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowIconDropdownMenu
import top.yukonga.miuix.kmp.popup.OverlayDropdownDialog
import top.yukonga.miuix.kmp.popup.OverlayDropdownPopup
import top.yukonga.miuix.kmp.popup.WindowDropdownDialog
import top.yukonga.miuix.kmp.popup.WindowDropdownPopup
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.OverlaySpinnerPreference
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.RadioButtonPreferenceDefaults
import top.yukonga.miuix.kmp.preference.RangeSliderPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.preference.WindowSpinnerPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PreferenceStyleTest {

    private fun assertColorClose(
        expected: Color,
        actual: Color,
        tolerance: Float = 0.05f,
        message: String = "",
    ) {
        assertTrue(
            abs(expected.red - actual.red) <= tolerance &&
                abs(expected.green - actual.green) <= tolerance &&
                abs(expected.blue - actual.blue) <= tolerance &&
                abs(expected.alpha - actual.alpha) <= tolerance,
            "$message Expected=$expected, Actual=$actual",
        )
    }

    @Test
    fun preferenceStyleSlots_registerAndMergeInMiuixStyles() {
        val s1 = MiuixStyle { background(Color.Red) }
        val s2 = MiuixStyle { background(Color.Green) }
        val s3 = MiuixStyle { background(Color.Blue) }
        val s4 = MiuixStyle { background(Color.Cyan) }
        val s5 = MiuixStyle { background(Color.Magenta) }
        val s6 = MiuixStyle { background(Color.Yellow) }
        val s7 = MiuixStyle { background(Color.Gray) }
        val s8 = MiuixStyle { background(Color.Black) }
        val s9 = MiuixStyle { background(Color.White) }

        val base = MiuixStyles {
            arrowPreference = s1
            switchPreference = s2
            checkboxPreference = s3
            radioButtonPreference = s4
            sliderPreference = s5
            dropdownPreference = s6
            spinnerPreference = s7
            dropdownMenu = s8
            iconDropdownMenu = s9
        }

        assertEquals(s1, base.arrowPreference)
        assertEquals(s2, base.switchPreference)
        assertEquals(s3, base.checkboxPreference)
        assertEquals(s4, base.radioButtonPreference)
        assertEquals(s5, base.sliderPreference)
        assertEquals(s6, base.dropdownPreference)
        assertEquals(s7, base.spinnerPreference)
        assertEquals(s8, base.dropdownMenu)
        assertEquals(s9, base.iconDropdownMenu)

        val overrideStyle = MiuixStyle { cornerRadius(12.dp) }
        val merged = base then MiuixStyles {
            arrowPreference = overrideStyle
        }
        assertEquals(s2, merged.switchPreference)
        assertTrue(merged.arrowPreference !== s1 && merged.arrowPreference !== overrideStyle)
    }

    @Test
    fun arrowPreference_mergesBasicComponentThemeSlotAndExplicitStyle() = runComposeUiTest {
        val basicBg = Color(0xFF112233)
        val arrowSlotBg = Color(0xFF44AA55)
        val explicitBg = Color(0xFFDD4422)

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    basicComponent = MiuixStyle { background(basicBg) }
                    arrowPreference = MiuixStyle { background(arrowSlotBg) }
                },
            ) {
                Box(modifier = Modifier.size(200.dp, 120.dp)) {
                    ArrowPreference(
                        title = "From Slot",
                        modifier = Modifier.testTag("arrow_slot"),
                    )
                }
            }
        }

        val slotPixels = onNodeWithTag("arrow_slot").captureToImage().toPixelMap()
        assertColorClose(arrowSlotBg, slotPixels[4, 4], message = "arrowPreference slot should win over basicComponent")

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    arrowPreference = MiuixStyle { background(arrowSlotBg) }
                },
            ) {
                Box(modifier = Modifier.size(200.dp, 120.dp)) {
                    ArrowPreference(
                        title = "Explicit",
                        modifier = Modifier.testTag("arrow_explicit"),
                        style = MiuixStyle { background(explicitBg) },
                    )
                }
            }
        }

        val explicitPixels = onNodeWithTag("arrow_explicit").captureToImage().toPixelMap()
        assertColorClose(explicitBg, explicitPixels[4, 4], message = "Explicit style should override arrowPreference slot")
    }

    @Test
    fun switchAndCheckboxPreferences_applyCrossModuleSlotsAndToggle() = runComposeUiTest {
        val switchRowBg = Color(0xFF224488)
        val checkboxRowBg = Color(0xFF883366)
        var switchChecked = false
        var checkboxChecked = false

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    switchPreference = MiuixStyle { background(switchRowBg) }
                    checkboxPreference = MiuixStyle { background(checkboxRowBg) }
                },
            ) {
                Box(modifier = Modifier.size(240.dp, 200.dp)) {
                    SwitchPreference(
                        checked = switchChecked,
                        onCheckedChange = { switchChecked = it },
                        title = "Notifications",
                        modifier = Modifier.testTag("switch_pref"),
                        switchStyle = MiuixStyle { cornerRadius(4.dp) },
                    )
                }
            }
        }

        val swPixels = onNodeWithTag("switch_pref").captureToImage().toPixelMap()
        assertColorClose(switchRowBg, swPixels[4, 4], message = "switchPreference slot should paint row background")
        onNodeWithTag("switch_pref").performClick()
        assertTrue(switchChecked, "Clicking SwitchPreference row should toggle checked")

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    checkboxPreference = MiuixStyle { background(checkboxRowBg) }
                },
            ) {
                Box(modifier = Modifier.size(240.dp, 200.dp)) {
                    CheckboxPreference(
                        title = "Auto Sync",
                        checked = checkboxChecked,
                        onCheckedChange = { checkboxChecked = it },
                        modifier = Modifier.testTag("checkbox_pref"),
                        checkboxStyle = MiuixStyle { cornerRadius(4.dp) },
                    )
                }
            }
        }

        val cbPixels = onNodeWithTag("checkbox_pref").captureToImage().toPixelMap()
        assertColorClose(checkboxRowBg, cbPixels[4, 4], message = "checkboxPreference slot should paint row background")
        onNodeWithTag("checkbox_pref").performClick()
        assertTrue(checkboxChecked, "Clicking CheckboxPreference row should toggle checked")
    }

    @Test
    fun radioSliderDropdownAndIconMenu_applyCrossModuleSlots() = runComposeUiTest {
        val radioBg = Color(0xFF335577)
        val sliderBg = Color(0xFF553377)
        val dropdownBg = Color(0xFF227755)
        val spinnerBg = Color(0xFF775522)
        val menuBg = Color(0xFF446688)
        val iconBtnBg = Color(0xFFAA3344)

        val sampleEntry = DropdownEntry(
            items = listOf(
                DropdownItem(text = "Alpha", selected = true),
                DropdownItem(text = "Beta", selected = false),
            ),
        )

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    radioButtonPreference = MiuixStyle { background(radioBg) }
                    sliderPreference = MiuixStyle { background(sliderBg) }
                    dropdownPreference = MiuixStyle { background(dropdownBg) }
                    spinnerPreference = MiuixStyle { background(spinnerBg) }
                    dropdownMenu = MiuixStyle { background(menuBg) }
                    iconDropdownMenu = MiuixStyle { background(iconBtnBg) }
                },
            ) {
                Scaffold {
                    Box(modifier = Modifier.size(260.dp, 80.dp)) {
                        RadioButtonPreference(
                            title = "Option A",
                            selected = true,
                            onClick = {},
                            modifier = Modifier.testTag("radio_pref"),
                        )
                    }
                }
            }
        }
        assertColorClose(radioBg, onNodeWithTag("radio_pref").captureToImage().toPixelMap()[4, 4])

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    sliderPreference = MiuixStyle { background(sliderBg) }
                },
            ) {
                Box(modifier = Modifier.size(260.dp, 120.dp)) {
                    SliderPreference(
                        value = 0.5f,
                        onValueChange = {},
                        title = "Brightness",
                        modifier = Modifier.testTag("slider_pref"),
                    )
                }
            }
        }
        assertColorClose(sliderBg, onNodeWithTag("slider_pref").captureToImage().toPixelMap()[4, 4])

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    dropdownPreference = MiuixStyle { background(dropdownBg) }
                },
            ) {
                Scaffold {
                    Box(modifier = Modifier.size(260.dp, 80.dp)) {
                        OverlayDropdownPreference(
                            items = listOf("One", "Two"),
                            selectedIndex = 0,
                            title = "Mode",
                            modifier = Modifier.testTag("dropdown_pref"),
                        )
                    }
                }
            }
        }
        assertColorClose(dropdownBg, onNodeWithTag("dropdown_pref").captureToImage().toPixelMap()[4, 4])

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    spinnerPreference = MiuixStyle { background(spinnerBg) }
                },
            ) {
                Scaffold {
                    Box(modifier = Modifier.size(260.dp, 80.dp)) {
                        OverlaySpinnerPreference(
                            entry = sampleEntry,
                            title = "Spinner",
                            modifier = Modifier.testTag("spinner_pref"),
                        )
                    }
                }
            }
        }
        assertColorClose(spinnerBg, onNodeWithTag("spinner_pref").captureToImage().toPixelMap()[4, 4])

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    dropdownMenu = MiuixStyle { background(menuBg) }
                },
            ) {
                Scaffold {
                    Box(modifier = Modifier.size(260.dp, 80.dp)) {
                        OverlayDropdownMenu(
                            entry = sampleEntry,
                            title = "Menu",
                            modifier = Modifier.testTag("dropdown_menu"),
                        )
                    }
                }
            }
        }
        assertColorClose(menuBg, onNodeWithTag("dropdown_menu").captureToImage().toPixelMap()[4, 4])

        setContent {
            MiuixTheme(
                styles = MiuixStyles {
                    iconDropdownMenu = MiuixStyle { background(iconBtnBg) }
                },
            ) {
                Scaffold {
                    OverlayIconDropdownMenu(
                        entry = sampleEntry,
                        modifier = Modifier.testTag("icon_menu"),
                    ) {
                        Text("I")
                    }
                }
            }
        }
        val iconPixels = onNodeWithTag("icon_menu").captureToImage().toPixelMap()
        assertColorClose(iconBtnBg, iconPixels[iconPixels.width / 2, 4])
    }

    @Test
    @Suppress("DEPRECATION")
    fun legacyDeprecatedOverloads_compileWithoutAmbiguityAndRender() = runComposeUiTest {
        val entry = DropdownEntry(
            items = listOf(DropdownItem(text = "Item 1", selected = true)),
        )
        val entries = listOf(entry)
        val iconBg = Color(0xFF3388BB)

        setContent {
            MiuixTheme {
                Scaffold {
                    OverlayIconDropdownMenu(
                        entry = entry,
                        modifier = Modifier.testTag("legacy_icon_menu"),
                        backgroundColor = iconBg,
                        cornerRadius = 8.dp,
                    ) {
                        Text("M")
                    }
                }
            }
        }

        val pixels = onNodeWithTag("legacy_icon_menu").captureToImage().toPixelMap()
        assertColorClose(iconBg, pixels[pixels.width / 2, 4], message = "Legacy backgroundColor should render")

        // Compile-time unambiguity verification for primary and legacy preference/menu/popup overloads
        @Suppress("UNUSED_VARIABLE")
        val compileCheck: @Composable () -> Unit = {
            ArrowPreference(title = "Primary")
            ArrowPreference(title = "Legacy1", titleColor = BasicComponentDefaults.titleColor())
            ArrowPreference(title = "Legacy2", summaryColor = BasicComponentDefaults.summaryColor())
            ArrowPreference(title = "Legacy3", insideMargin = PaddingValues(12.dp))

            SwitchPreference(checked = true, onCheckedChange = {}, title = "Primary")
            SwitchPreference(
                checked = true,
                onCheckedChange = {},
                title = "Legacy",
                switchColors = SwitchDefaults.switchColors(),
                insideMargin = PaddingValues(12.dp),
            )

            CheckboxPreference(title = "Primary", checked = true, onCheckedChange = {})
            CheckboxPreference(
                title = "Legacy",
                checked = true,
                onCheckedChange = {},
                checkboxColors = CheckboxDefaults.checkboxColors(),
            )

            RadioButtonPreference(title = "Primary", selected = true, onClick = {})
            RadioButtonPreference(
                title = "Legacy1",
                selected = true,
                onClick = {},
                colors = RadioButtonPreferenceDefaults.radioButtonPreferenceColors(),
                radioButtonColors = RadioButtonDefaults.radioButtonColors(),
            )
            RadioButtonPreference(
                title = "Legacy2",
                selected = false,
                onClick = {},
                insideMargin = PaddingValues(12.dp),
            )

            SliderPreference(value = 0.5f, onValueChange = {}, title = "Primary")
            SliderPreference(
                value = 0.5f,
                onValueChange = {},
                title = "Legacy",
                sliderHeight = 28.dp,
                sliderColors = SliderDefaults.sliderColors(),
            )
            RangeSliderPreference(value = 0.2f..0.8f, onValueChange = {}, title = "Primary")
            RangeSliderPreference(
                value = 0.2f..0.8f,
                onValueChange = {},
                title = "Legacy",
                sliderColors = SliderDefaults.sliderColors(),
            )

            OverlayDropdownPreference(items = listOf("A"), selectedIndex = 0, title = "Primary")
            OverlayDropdownPreference(
                items = listOf("A"),
                selectedIndex = 0,
                title = "Legacy",
                dropdownColors = DropdownDefaults.dropdownColors(),
            )
            WindowDropdownPreference(entry = entry, title = "Primary")
            WindowDropdownPreference(
                entries = entries,
                title = "Legacy",
                insideMargin = PaddingValues(12.dp),
            )

            OverlaySpinnerPreference(items = entry.items, selectedIndex = 0, title = "Primary")
            OverlaySpinnerPreference(
                items = entry.items,
                selectedIndex = 0,
                title = "Legacy",
                spinnerColors = DropdownDefaults.dropdownColors(),
            )
            OverlaySpinnerPreference(
                entry = entry,
                title = "Dialog",
                dialogButtonString = "Close",
                spinnerColors = DropdownDefaults.dialogDropdownColors(),
            )
            WindowSpinnerPreference(
                entries = entries,
                title = "WindowDialog",
                dialogButtonString = "Close",
                insideMargin = PaddingValues(12.dp),
            )

            OverlayDropdownMenu(entry = entry, title = "Primary")
            OverlayDropdownMenu(
                entries = entries,
                title = "Legacy",
                dropdownColors = DropdownDefaults.dropdownColors(),
            )
            WindowDropdownMenu(
                entry = entry,
                title = "Legacy",
                titleColor = BasicComponentDefaults.titleColor(),
            )

            WindowIconDropdownMenu(
                entries = entries,
                minWidth = 44.dp,
            ) { Text("W") }
            OverlayIconCascadingDropdownMenu(
                entry = entry,
                dropdownColors = DropdownDefaults.dropdownColors(),
            ) { Text("C") }
            OverlayIconCascadingDropdownMenu(
                entries = entries,
                surface = null,
                cornerRadius = 10.dp,
            ) { Text("CS") }
            WindowIconCascadingDropdownMenu(
                entry = entry,
                surface = null,
                minHeight = 40.dp,
            ) { Text("WS") }

            OverlayDropdownPopup(
                entry = entry,
                show = false,
                onDismiss = {},
                maxHeight = null,
                dropdownColors = DropdownDefaults.dropdownColors(),
                renderInRootScaffold = true,
            )
            WindowDropdownPopup(
                entries = entries,
                show = false,
                onDismiss = {},
                maxHeight = null,
                dropdownColors = DropdownDefaults.dropdownColors(),
            )
            OverlayDropdownDialog(
                entry = entry,
                title = "D",
                dialogButtonString = "OK",
                show = false,
                onDismiss = {},
                dropdownColors = DropdownDefaults.dialogDropdownColors(),
            )
            WindowDropdownDialog(
                entries = entries,
                title = "D",
                dialogButtonString = "OK",
                show = false,
                onDismiss = {},
                dropdownColors = DropdownDefaults.dialogDropdownColors(),
            )
        }
    }
}
