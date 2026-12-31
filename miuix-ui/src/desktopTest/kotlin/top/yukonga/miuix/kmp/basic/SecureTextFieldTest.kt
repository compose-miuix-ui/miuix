// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.awaitCancellation
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
class SecureTextFieldTest {

    @Test
    fun drawsTheTextOnlyWhenItIsVisible() = runComposeUiTest {
        val state = TextFieldState()
        val mode = mutableStateOf(TextObfuscationMode.Hidden)
        setContent {
            MiuixTheme {
                SecureTextField(state, Modifier.testTag("field"), label = "Password", textObfuscationMode = mode.value)
            }
        }
        val field = onNodeWithTag("field")
        fun drawn(): String {
            val results = mutableListOf<TextLayoutResult>()
            field.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
            return results.single().layoutInput.text.text
        }

        field.performTextInput("secret")
        assertEquals("secret", state.text.toString())
        assertEquals("\u2022".repeat(6), drawn())
        assertNotNull(field.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Password))

        runOnIdle { mode.value = TextObfuscationMode.Visible }
        waitForIdle()
        assertEquals("secret", drawn())
    }

    @Test
    fun optionsWithoutAKeyboardTypeKeepThePasswordKeyboard() = runComposeUiTest {
        var request: PlatformTextInputMethodRequest? = null
        setContent {
            MiuixTheme {
                InterceptPlatformTextInput({ started, _ ->
                    request = started
                    awaitCancellation()
                }) {
                    SecureTextField(
                        state = TextFieldState(),
                        modifier = Modifier.testTag("field"),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                }
            }
        }
        onNodeWithTag("field").performClick()
        waitForIdle()
        val options = assertNotNull(request).imeOptions
        assertEquals(KeyboardType.Password, options.keyboardType)
        assertEquals(ImeAction.Next, options.imeAction)
        assertEquals(false, options.autoCorrect)
    }
}
