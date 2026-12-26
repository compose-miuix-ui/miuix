// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class CheckboxTest {
    @Test
    fun booleanCheckedMapsToToggleableState() = runComposeUiTest {
        val checked = mutableStateOf(false)
        setContent {
            Checkbox(
                checked = checked.value,
                onCheckedChange = { checked.value = it },
                modifier = Modifier.testTag("checkbox"),
            )
        }

        val checkbox = onNodeWithTag("checkbox")
        checkbox
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertIsOff()

        runOnIdle { checked.value = true }
        checkbox.assertIsOn()

        runOnIdle { checked.value = false }
        checkbox.assertIsOff()
    }

    @Test
    fun booleanClickPassesToggledValue() = runComposeUiTest {
        val checked = mutableStateOf(false)
        val changes = mutableListOf<Boolean>()
        setContent {
            Checkbox(
                checked = checked.value,
                onCheckedChange = {
                    changes += it
                    checked.value = it
                },
                modifier = Modifier.testTag("checkbox"),
            )
        }

        val checkbox = onNodeWithTag("checkbox")
        checkbox.assertIsOff()

        checkbox.performClick()
        runOnIdle { assertEquals(listOf(true), changes) }
        checkbox.assertIsOn()

        checkbox.performClick()
        runOnIdle { assertEquals(listOf(true, false), changes) }
        checkbox.assertIsOff()
    }

    @Test
    fun nullOnCheckedChangeHasNoClickAction() = runComposeUiTest {
        val callback = mutableStateOf<((Boolean) -> Unit)?>(null)
        setContent {
            Row {
                Checkbox(
                    checked = false,
                    onCheckedChange = callback.value,
                    modifier = Modifier.testTag("enabled_null"),
                )
                Checkbox(
                    checked = true,
                    onCheckedChange = null,
                    enabled = false,
                    modifier = Modifier.testTag("disabled_null"),
                )
            }
        }

        val enabledNull = onNodeWithTag("enabled_null")
        enabledNull
            .assertIsEnabled()
            .assertIsOff()
            .assertHasNoClickAction()

        onNodeWithTag("disabled_null")
            .assertIsNotEnabled()
            .assertIsOn()
            .assertHasNoClickAction()

        val called = mutableListOf<Boolean>()
        runOnIdle { callback.value = { called += it } }
        enabledNull
            .assertHasClickAction()
            .performClick()
        runOnIdle { assertEquals(listOf(true), called) }

        runOnIdle { callback.value = null }
        enabledNull.assertHasNoClickAction()
    }

    @Test
    fun disabledBooleanCheckboxIsNotInteractive() = runComposeUiTest {
        var called = false
        setContent {
            Checkbox(
                checked = false,
                onCheckedChange = { called = true },
                enabled = false,
                modifier = Modifier.testTag("checkbox"),
            )
        }

        val checkbox = onNodeWithTag("checkbox")
        checkbox
            .assertIsNotEnabled()
            .assertIsOff()
            .performClick()

        runOnIdle { assertFalse(called) }
    }

    @Test
    fun recompositionUsesLatestStateAndCallback() = runComposeUiTest {
        val checked = mutableStateOf(false)
        val calls = mutableListOf<Pair<String, Boolean>>()
        val callback = mutableStateOf<(Boolean) -> Unit>({ calls += "cb1" to it })

        setContent {
            Checkbox(
                checked = checked.value,
                onCheckedChange = callback.value,
                modifier = Modifier.testTag("checkbox"),
            )
        }

        val checkbox = onNodeWithTag("checkbox")

        // Update callback only (checked remains false)
        runOnIdle { callback.value = { calls += "cb2" to it } }
        checkbox.performClick()
        runOnIdle { assertEquals(listOf("cb2" to true), calls) }

        // Update checked externally and switch callback again
        runOnIdle {
            checked.value = true
            callback.value = { calls += "cb3" to it }
        }
        checkbox.assertIsOn()
        checkbox.performClick()
        runOnIdle { assertEquals(listOf("cb2" to true, "cb3" to false), calls) }
    }

    @Test
    fun triStateCheckboxBehaviorRemainsUnchanged() = runComposeUiTest {
        val state = mutableStateOf(ToggleableState.Off)
        var disabledClicked = false
        setContent {
            Row {
                Checkbox(
                    state = state.value,
                    onClick = {
                        state.value = when (state.value) {
                            ToggleableState.Off -> ToggleableState.Indeterminate
                            ToggleableState.Indeterminate -> ToggleableState.On
                            ToggleableState.On -> ToggleableState.Off
                        }
                    },
                    modifier = Modifier.testTag("tristate"),
                )
                Checkbox(
                    state = ToggleableState.Indeterminate,
                    onClick = null,
                    modifier = Modifier.testTag("tristate_null"),
                )
                Checkbox(
                    state = ToggleableState.Off,
                    onClick = { disabledClicked = true },
                    enabled = false,
                    modifier = Modifier.testTag("tristate_disabled"),
                )
            }
        }

        val triState = onNodeWithTag("tristate")
        triState.assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off),
        )

        triState.performClick()
        triState.assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate),
        )

        triState.performClick()
        triState.assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On),
        )

        triState.performClick()
        triState.assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off),
        )

        onNodeWithTag("tristate_null")
            .assertHasNoClickAction()
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ToggleableState,
                    ToggleableState.Indeterminate,
                ),
            )

        onNodeWithTag("tristate_disabled")
            .assertIsNotEnabled()
            .performClick()
        runOnIdle { assertFalse(disabledClicked) }
    }
}
