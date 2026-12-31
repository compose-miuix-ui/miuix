// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(InternalAutofillHighlightApi::class)

package top.yukonga.miuix.kmp.preference

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.internal.InternalAutofillHighlightApi
import top.yukonga.miuix.kmp.internal.ProvideAutofillHighlight
import top.yukonga.miuix.kmp.internal.autofillHighlightRoot

/**
 * A single-line text field with a title for passwords and other secrets.
 *
 * It looks like [TextFieldPreference], obscures its text, does not allow the text to be cut or
 * copied, and is announced to autofill services as a password. Keep the [TextFieldState] in memory
 * with `remember { TextFieldState() }`: `rememberTextFieldState` writes the text to the saved state.
 *
 * To let the user reveal the text, switch [textObfuscationMode] from a button in [trailingIcon].
 *
 * @param state The [TextFieldState] of the [SecureTextFieldPreference].
 * @param title The title of the [SecureTextFieldPreference].
 * @param modifier The modifier to be applied to the [SecureTextFieldPreference].
 * @param titleColor The color of the title.
 * @param placeholder The placeholder to be displayed when the text is empty.
 * @param colors The [TextFieldPreferenceColors] of the [SecureTextFieldPreference].
 * @param insideMargin The margin inside the [SecureTextFieldPreference]. A [trailingIcon] takes the
 *   place of the end margin.
 * @param enabled Whether the [SecureTextFieldPreference] is enabled.
 * @param readOnly Whether the [SecureTextFieldPreference] is read-only.
 * @param inputTransformation The input transformation to be applied to the [SecureTextFieldPreference].
 * @param keyboardOptions The keyboard options to be applied to the [SecureTextFieldPreference]. The
 *   keyboard type is [KeyboardType.Password] and auto-correction is off unless specified here.
 * @param onKeyboardAction The keyboard action handler for the [SecureTextFieldPreference].
 * @param trailingIcon The icon to be displayed after the text.
 * @param interactionSource The interaction source to be applied to the [SecureTextFieldPreference].
 * @param textObfuscationMode How the text is obscured. By default the platform decides whether the
 *   last typed character is shown for a moment.
 * @param textObfuscationCharacter The character that is drawn in place of the text.
 */
@Composable
fun SecureTextFieldPreference(
    state: TextFieldState,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    placeholder: String = "",
    colors: TextFieldPreferenceColors = TextFieldPreferenceDefaults.textFieldPreferenceColors(),
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    textObfuscationMode: TextObfuscationMode = TextObfuscationMode.System,
    textObfuscationCharacter: Char = TextFieldDefaults.ObfuscationCharacter,
) {
    val textStyle = textFieldPreferenceTextStyle(colors, enabled)
    val layoutDirection = LocalLayoutDirection.current
    val hasTrailingIcon = trailingIcon != null
    val rowMargin = remember(insideMargin, layoutDirection, hasTrailingIcon) {
        if (hasTrailingIcon) {
            PaddingValues(
                start = insideMargin.calculateStartPadding(layoutDirection),
                top = insideMargin.calculateTopPadding(),
                bottom = insideMargin.calculateBottomPadding(),
            )
        } else {
            insideMargin
        }
    }

    val scrollState = rememberScrollState()

    ProvideAutofillHighlight(
        isBoxedField = false,
        accentColor = colors.cursorColor,
        scrollState = scrollState,
    ) { onTextLayout ->
        BasicSecureTextField(
            state = state,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = inputTransformation,
            textStyle = textStyle,
            keyboardOptions = remember(keyboardOptions) { SecureKeyboardOptions.merge(keyboardOptions) },
            onKeyboardAction = onKeyboardAction,
            onTextLayout = onTextLayout,
            interactionSource = interactionSource,
            cursorBrush = remember(colors.cursorColor) { SolidColor(colors.cursorColor) },
            scrollState = scrollState,
            decorator = { innerTextField ->
                Row(
                    modifier = Modifier.autofillHighlightRoot(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextFieldPreferenceRow(
                        isEmpty = state.text.isEmpty(),
                        title = title,
                        titleColor = titleColor,
                        placeholder = placeholder,
                        colors = colors,
                        textStyle = textStyle,
                        insideMargin = rowMargin,
                        enabled = enabled,
                        innerTextField = innerTextField,
                        modifier = Modifier.weight(1f),
                    )
                    trailingIcon?.invoke()
                }
            },
            textObfuscationMode = textObfuscationMode,
            textObfuscationCharacter = textObfuscationCharacter,
        )
    }
}

/** Without these, options that only set the IME action would bring up a keyboard that learns the password. */
private val SecureKeyboardOptions = KeyboardOptions(
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Password,
)
